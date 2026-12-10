package com.zenin.ampy.data.model

import androidx.annotation.StringRes
import com.zenin.ampy.R

enum class BatteryInfoType(
    val key: String,
    @StringRes val titleRes: Int,
    // Compact label for tiles and chips; titleRes stays for the notification.
    @StringRes val shortRes: Int
) {
    LEVEL                    ("Level",                     R.string.battery_level, R.string.short_level),
    TEMP                     ("Temperature",               R.string.battery_temperature, R.string.short_temp),
    STATUS                   ("Status",                    R.string.battery_status, R.string.short_status),
    HEALTH                   ("Health",                    R.string.battery_health, R.string.short_health),
    CYCLE_COUNT              ("Cycle Count",               R.string.battery_cycle_count, R.string.short_cycles),
    VOLTAGE                  ("Voltage",                   R.string.battery_voltage, R.string.short_voltage),
    CURRENT                  ("Current",                   R.string.battery_current, R.string.short_current),
    POWER                    ("Power",                     R.string.battery_power, R.string.short_power)
}
