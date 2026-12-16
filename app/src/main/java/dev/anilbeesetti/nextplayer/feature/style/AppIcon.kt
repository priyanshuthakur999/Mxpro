package dev.anilbeesetti.nextplayer.feature.style

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.anilbeesetti.nextplayer.R as AppR
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState

/**
 * Launcher icon choices. Each one is an `<activity-alias>` in the manifest; only the selected
 * alias is enabled. The foreground/background resources are used for the picker preview.
 */
enum class AppIcon(
    val key: String,
    val aliasName: String,
    @StringRes val labelRes: Int,
    @DrawableRes val foregroundRes: Int,
    @ColorRes val backgroundRes: Int,
) {
    DEFAULT(
        StyleState.DEFAULT_APP_ICON,
        "IconDefault",
        R.string.app_icon_default,
        AppR.drawable.ic_launcher_foreground,
        AppR.color.ic_launcher_background_tint,
    ),
    MIDNIGHT(
        "midnight",
        "IconMidnight",
        R.string.app_icon_midnight,
        AppR.drawable.ic_launcher_fg_midnight,
        AppR.color.ic_launcher_bg_midnight,
    ),
    OCEAN(
        "ocean",
        "IconOcean",
        R.string.app_icon_ocean,
        AppR.drawable.ic_launcher_fg_ocean,
        AppR.color.ic_launcher_bg_ocean,
    ),
    SUNSET(
        "sunset",
        "IconSunset",
        R.string.app_icon_sunset,
        AppR.drawable.ic_launcher_fg_sunset,
        AppR.color.ic_launcher_bg_sunset,
    ),
    FOREST(
        "forest",
        "IconForest",
        R.string.app_icon_forest,
        AppR.drawable.ic_launcher_fg_forest,
        AppR.color.ic_launcher_bg_forest,
    ),
    LIGHT(
        "light",
        "IconLight",
        R.string.app_icon_light,
        AppR.drawable.ic_launcher_fg_light,
        AppR.color.ic_launcher_bg_light,
    ),
    ;

    companion object {
        fun fromKey(key: String): AppIcon = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

object AppIconManager {
    private const val ALIAS_PACKAGE = "dev.anilbeesetti.nextplayer"

    private fun component(context: Context, icon: AppIcon) =
        ComponentName(context.packageName, "$ALIAS_PACKAGE.${icon.aliasName}")

    private fun isEnabled(context: Context, icon: AppIcon): Boolean =
        when (context.packageManager.getComponentEnabledSetting(component(context, icon))) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
            // Manifest default: only the default alias starts enabled.
            else -> icon == AppIcon.DEFAULT
        }

    /** Enables [icon]'s alias and disables the rest. Only touches aliases whose state differs. */
    fun apply(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        // Enable the new alias first so the app never has zero launcher entries.
        AppIcon.entries.sortedByDescending { it == icon }.forEach { entry ->
            val shouldEnable = entry == icon
            if (isEnabled(context, entry) == shouldEnable) return@forEach
            pm.setComponentEnabledSetting(
                component(context, entry),
                if (shouldEnable) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                },
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
