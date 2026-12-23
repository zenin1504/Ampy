package com.zenin.ampy

import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis
import kotlin.test.assertNull
import kotlin.test.assertTrue
import com.zenin.ampy.data.repository.RootRepository
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class RootRepositoryTest {
    @Test
    fun `groups uevent values by supply and strips the prefix`() {
        val out = """
            @@battery
            POWER_SUPPLY_NAME=battery
            POWER_SUPPLY_VOLTAGE_NOW=4123000
            POWER_SUPPLY_MODEL_NAME=N16_SWD_6000=x
            @@empty
            @@bms
            POWER_SUPPLY_SOH=98
            garbage line
        """.trimIndent()

        val supplies = RootRepository.parse(out)

        assertEquals(listOf("battery", "bms"), supplies.map { it.name })
        assertEquals("VOLTAGE_NOW" to "4123000", supplies[0].values[1])
        // A value may itself contain '='; only the first one splits.
        assertEquals("MODEL_NAME" to "N16_SWD_6000=x", supplies[0].values[2])
        assertEquals(listOf("SOH" to "98"), supplies[1].values)
    }

    @Test
    fun `a hanging command gives up at the timeout`() = runBlocking {
        val took = measureTimeMillis {
            assertNull(RootRepository.exec(listOf("sleep", "5"), timeoutMs = 200))
        }
        assertTrue(took < 2000, "took $took ms")
    }

    @Test
    fun `exec returns output only on success`() = runBlocking {
        assertEquals("hi\n", RootRepository.exec(listOf("echo", "hi"), timeoutMs = 5000))
        assertNull(RootRepository.exec(listOf("false"), timeoutMs = 5000))
        assertNull(RootRepository.exec(listOf("no-such-binary"), timeoutMs = 5000))
    }
}

class RootFormatTest {
    @Test
    fun `converts ABI units and leaves settings raw`() {
        assertEquals("4.123 V", com.zenin.ampy.data.repository.RootFormat.format("VOLTAGE_NOW", "4123000"))
        assertEquals("-1250 mA", com.zenin.ampy.data.repository.RootFormat.format("CURRENT_NOW", "-1250000"))
        assertEquals("5890 mAh", com.zenin.ampy.data.repository.RootFormat.format("CHARGE_FULL", "5890000"))
        assertEquals("31.2 °C", com.zenin.ampy.data.repository.RootFormat.format("TEMP", "312"))
        assertEquals("1h 05m", com.zenin.ampy.data.repository.RootFormat.format("TIME_TO_FULL_NOW", "3900"))
        assertEquals(null, com.zenin.ampy.data.repository.RootFormat.format("CHARGE_CONTROL_LIMIT", "3"))
        assertEquals(null, com.zenin.ampy.data.repository.RootFormat.format("STATUS", "Charging"))
        assertEquals(null, com.zenin.ampy.data.repository.RootFormat.format("CAPACITY", "78"))
    }

    @Test
    fun `health prefers battery supply and divides full by design`() {
        val supplies = listOf(
            com.zenin.ampy.data.repository.PowerSupply("bms", listOf("CHARGE_FULL" to "1", "SOH" to "97")),
            com.zenin.ampy.data.repository.PowerSupply(
                "battery",
                listOf("CHARGE_FULL" to "5400000", "CHARGE_FULL_DESIGN" to "6000000", "CYCLE_COUNT" to "212")
            )
        )
        val h = com.zenin.ampy.data.repository.RootFormat.health(supplies)
        assertEquals(90.0, h.healthPercent)
        assertEquals(5400L, h.fullMah)
        assertEquals(6000L, h.designMah)
        assertEquals("212", h.cycles)
        assertEquals("97", h.bmsSoh)
    }
}
