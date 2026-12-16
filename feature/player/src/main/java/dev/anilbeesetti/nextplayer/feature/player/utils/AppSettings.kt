package dev.anilbeesetti.nextplayer.feature.player.utils

import android.content.Context
import android.content.Intent

/** Tells MainActivity to open the settings screen straight away and to close on Back. */
const val EXTRA_OPEN_SETTINGS = "dev.anilbeesetti.nextplayer.extra.OPEN_SETTINGS"

private const val MAIN_ACTIVITY = "dev.anilbeesetti.nextplayer.MainActivity"

fun Context.openAppSettings() {
    startActivity(
        Intent()
            .setClassName(packageName, MAIN_ACTIVITY)
            .putExtra(EXTRA_OPEN_SETTINGS, true),
    )
}
