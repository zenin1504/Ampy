package com.zenin.ampy.vm

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import com.zenin.ampy.data.model.DeviceInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DeviceInfoViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    /** Design capacity in mAh, or null when the ROM does not tell. */
    val batteryCapacityMah: String? = readDesignCapacityFromPowerProfile()
    val deviceInfo: DeviceInfo = readDeviceInfo()

    private fun readDeviceInfo(): DeviceInfo {
        val intent = getApplication<Application>()
            .registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val technology = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY).takeUnless { it.isNullOrBlank() }
            ?: "Unknown"
        return DeviceInfo(
            manufacturer = Build.MANUFACTURER ?: "Unknown",
            model = Build.MODEL ?: "Unknown",
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            apiLevel = Build.VERSION.SDK_INT,
            batteryTechnology = technology
        )
    }

    @SuppressLint("PrivateApi")
    private fun readDesignCapacityFromPowerProfile(): String? = try {
        val profileClass = Class.forName("com.android.internal.os.PowerProfile")
        val profile = profileClass
            .getConstructor(Context::class.java)
            .newInstance(getApplication<Application>().applicationContext)
        val capacity = profileClass.getMethod("getBatteryCapacity").invoke(profile) as? Double
        if (capacity != null && capacity > 0 && capacity < 100_000) {
            capacity.toLong().toString()
        } else {
            null
        }
    } catch (t: Throwable) {
        null
    }
}
