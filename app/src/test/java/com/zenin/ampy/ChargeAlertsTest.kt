package com.zenin.ampy

import android.os.BatteryManager.BATTERY_STATUS_CHARGING
import android.os.BatteryManager.BATTERY_STATUS_DISCHARGING
import android.os.BatteryManager.BATTERY_STATUS_FULL
import android.os.BatteryManager.BATTERY_STATUS_NOT_CHARGING
import com.zenin.ampy.service.ChargeAlert
import com.zenin.ampy.service.ChargeAlerts
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ChargeAlertsTest {
    private fun run(vararg readings: Pair<Int, Int>): List<ChargeAlert?> {
        val alerts = ChargeAlerts()
        return readings.map { (status, level) -> alerts.next(status, level) }
    }

    @Test
    fun `alerts once per plug-in and once per full charge`() {
        assertEquals(
            listOf(null, ChargeAlert.CHARGING, null, ChargeAlert.FULL, null, null, ChargeAlert.CHARGING),
            run(
                BATTERY_STATUS_DISCHARGING to 90,
                BATTERY_STATUS_CHARGING to 90,
                BATTERY_STATUS_CHARGING to 91,
                BATTERY_STATUS_CHARGING to 100,
                BATTERY_STATUS_FULL to 100,
                BATTERY_STATUS_DISCHARGING to 99,
                BATTERY_STATUS_CHARGING to 99
            )
        )
    }

    @Test
    fun `starting while plugged in is not a new plug-in`() {
        assertEquals(listOf(null, null), run(BATTERY_STATUS_CHARGING to 50, BATTERY_STATUS_CHARGING to 51))
        assertEquals(listOf(null, null), run(BATTERY_STATUS_FULL to 100, BATTERY_STATUS_FULL to 100))
    }

    @Test
    fun `topping up at full or at a charge limit stays quiet`() {
        assertEquals(
            listOf(null, null, null, null, null),
            run(
                BATTERY_STATUS_FULL to 100,
                BATTERY_STATUS_CHARGING to 99,
                BATTERY_STATUS_FULL to 100,
                BATTERY_STATUS_NOT_CHARGING to 80,
                BATTERY_STATUS_CHARGING to 80
            )
        )
    }
}
