package com.zenin.ampy.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.IOException

/** One power supply from /sys/class/power_supply, e.g. "battery" or "bms", with its uevent values. */
data class PowerSupply(val name: String, val values: List<Pair<String, String>>)

/** Reads kernel battery data through `su`. Works on any ROM, not only OPlus. */
object RootRepository {
    private const val GROUP = "@@"
    // uevent lists every property the driver exposes, so one cat per supply shows "everything".
    private const val DUMP_SCRIPT =
        "for d in /sys/class/power_supply/*; do echo \"$GROUP\${d##*/}\"; cat \"\$d/uevent\" 2>/dev/null; done"

    /** True when `su` grants uid 0. The first call may show the root manager's prompt. */
    suspend fun hasRoot(): Boolean = run("id", timeoutSec = 30)?.contains("uid=0") == true

    /** All power supplies with their values, or null when su fails or is denied. */
    suspend fun readPowerSupplies(): List<PowerSupply>? = run(DUMP_SCRIPT, timeoutSec = 10)?.let(::parse)

    /** Output lines of [cmd] run as root, or null when su fails or is denied. */
    suspend fun lines(cmd: String): List<String>? = run(cmd, timeoutSec = 10)?.lines()

    internal fun parse(output: String): List<PowerSupply> {
        val supplies = mutableListOf<PowerSupply>()
        var name: String? = null
        var values = mutableListOf<Pair<String, String>>()
        fun flush() {
            name?.let { if (values.isNotEmpty()) supplies += PowerSupply(it, values) }
        }
        output.lineSequence().forEach { line ->
            when {
                line.startsWith(GROUP) -> {
                    flush()
                    name = line.removePrefix(GROUP).trim()
                    values = mutableListOf()
                }
                '=' in line && name != null -> {
                    val key = line.substringBefore('=').trim().removePrefix("POWER_SUPPLY_")
                    if (key.isNotEmpty()) values += key to line.substringAfter('=').trim()
                }
            }
        }
        flush()
        return supplies
    }

    private suspend fun run(script: String, timeoutSec: Long): String? =
        exec(listOf("su", "-c", script), timeoutSec * 1000)

    // Outlives a timed-out call: a blocked read cannot be cancelled, only abandoned.
    private val readers = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Output of [command], or null when it cannot start, fails, or runs longer than [timeoutMs]. */
    internal suspend fun exec(command: List<String>, timeoutMs: Long): String? {
        val process = try {
            withContext(Dispatchers.IO) {
                ProcessBuilder(command).redirectError(File("/dev/null")).start()
            }
        } catch (e: IOException) {
            return null // no su binary
        }
        val output = readers.async {
            try {
                val text = process.inputStream.bufferedReader().use { it.readText() }
                text.takeIf { process.waitFor() == 0 }
            } catch (e: IOException) {
                null // killed below
            }
        }
        return try {
            withTimeoutOrNull(timeoutMs) { output.await() }
        } finally {
            process.destroy()
        }
    }
}

/** Battery health worked out from kernel values; any field may be missing on a given ROM. */
data class RootHealth(
    val healthPercent: Double?,
    val fullMah: Long?,
    val designMah: Long?,
    val cycles: String?,
    val bmsSoh: String?
)

/** Turns power_supply ABI units into readable ones. */
object RootFormat {
    // Keys holding settings, thresholds or enums rather than measurements in ABI units.
    private val NOT_A_MEASUREMENT = listOf("CONTROL", "THRESHOLD", "TYPE", "COUNT", "LIMIT", "STEP")

    /** Readable value for an ABI key, or null when it should be shown raw. */
    fun format(key: String, raw: String): String? {
        val n = raw.toLongOrNull() ?: return null
        if (NOT_A_MEASUREMENT.any { it in key }) return null
        return when {
            key.startsWith("TIME_TO") -> if (n < 0) null else "%dh %02dm".format(n / 3600, n % 3600 / 60)
            "TEMP" in key -> "%.1f °C".format(n / 10.0)
            "VOLTAGE" in key -> "%.3f V".format(n / 1_000_000.0)
            "CURRENT" in key -> "%.0f mA".format(n / 1000.0)
            "CHARGE" in key -> "%.0f mAh".format(n / 1000.0)
            "ENERGY" in key -> "%.2f Wh".format(n / 1_000_000.0)
            "POWER" in key -> "%.2f W".format(n / 1_000_000.0)
            else -> null
        }
    }

    /** Health from CHARGE_FULL / CHARGE_FULL_DESIGN, preferring the battery supply, then bms. */
    fun health(supplies: List<PowerSupply>): RootHealth {
        val ordered = supplies.sortedBy { listOf("battery", "bms").indexOf(it.name).let { i -> if (i < 0) 9 else i } }
        fun first(key: String) = ordered.firstNotNullOfOrNull { s -> s.values.firstOrNull { it.first == key }?.second }
        val full = first("CHARGE_FULL")?.toLongOrNull()?.takeIf { it > 0 }
        val design = first("CHARGE_FULL_DESIGN")?.toLongOrNull()?.takeIf { it > 0 }
        return RootHealth(
            healthPercent = if (full != null && design != null) full * 100.0 / design else null,
            fullMah = full?.div(1000),
            designMah = design?.div(1000),
            cycles = first("CYCLE_COUNT"),
            bmsSoh = first("SOH") ?: first("STATE_OF_HEALTH")
        )
    }

    /** Plain-text dump for sharing. */
    fun dump(supplies: List<PowerSupply>): String = supplies.joinToString("\n\n") { s ->
        "[${s.name}]\n" + s.values.joinToString("\n") { (k, v) -> "$k=$v" }
    }
}
