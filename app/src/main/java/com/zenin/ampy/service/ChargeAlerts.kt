package com.zenin.ampy.service

import android.os.BatteryManager

enum class ChargeAlert { CHARGING, FULL }

/** Decides when a battery reading deserves an alert: once per plug-in and once per full charge. */
class ChargeAlerts {
    private var plugged: Boolean? = null
    private var fullSent = false

    fun next(status: Int, level: Int): ChargeAlert? {
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING
        val full = status == BatteryManager.BATTERY_STATUS_FULL || (charging && level >= 100)
        val now = when {
            full || charging -> true
            status == BatteryManager.BATTERY_STATUS_DISCHARGING -> false
            // "Not charging" comes and goes while plugged in at a charge limit.
            else -> return null
        }
        val before = plugged
        plugged = now
        if (!now) fullSent = false
        return when {
            // The first reading is only the starting point, nothing changed yet.
            before == null -> {
                fullSent = full
                null
            }
            full && !fullSent -> {
                fullSent = true
                ChargeAlert.FULL
            }
            now && !before -> ChargeAlert.CHARGING
            else -> null
        }
    }
}
