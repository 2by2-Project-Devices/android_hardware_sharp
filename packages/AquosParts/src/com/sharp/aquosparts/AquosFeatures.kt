package com.sharp.aquosparts

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import java.io.File

/**
 * Finds out which of the features the device has.
 *
 * AQUOS devices share the touchscreen interface, but not the display color HAL
 * and the fingerprint sensor.
 */
object AquosFeatures {
    private const val TOUCH_DEVICE = "/dev/shtpsif"

    fun hasTouchControl(): Boolean = File(TOUCH_DEVICE).exists()

    fun hasHomeTouchWake(): Boolean = File(AquosNative.HOME_TOUCH_WAKE_PATH).exists()

    fun hasHomeGesture(): Boolean = FingerprintNavHal.isAvailable()

    fun hasVeilView(): Boolean = DisplayColorHal.isAvailable()

    /** Keep the tiles of missing features out of the quick settings editor. */
    fun updateTiles(context: Context) {
        val state = if (hasVeilView()) {
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        context.packageManager.setComponentEnabledSetting(
            ComponentName(context, VeilViewTileService::class.java),
            state,
            PackageManager.DONT_KILL_APP
        )
    }
}
