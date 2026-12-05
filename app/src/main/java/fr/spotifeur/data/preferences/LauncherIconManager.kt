package fr.spotifeur.data.preferences

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** Switches launcher shortcuts without restarting or changing the app's playback process. */
object LauncherIconManager {
    private val aliases = linkedMapOf(
        "original" to ".launcher.IconOriginal",
        "anime_purple" to ".launcher.IconAnimePurple",
        "liquid_glass" to ".launcher.IconLiquidGlass",
        "aurora" to ".launcher.IconAurora",
    )

    fun apply(context: Context, iconKey: String): Boolean {
        val selectedSuffix = aliases[iconKey] ?: return false
        val selected = context.packageName + selectedSuffix
        val packageManager = context.packageManager
        return runCatching {
            // Turn on the destination first so launcher refreshes never leave the app without an icon.
            packageManager.setComponentEnabledSetting(
                ComponentName(context.packageName, selected),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            aliases.values.filterNot { it == selectedSuffix }.forEach { suffix ->
                packageManager.setComponentEnabledSetting(
                    ComponentName(context.packageName, context.packageName + suffix),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }.isSuccess
    }
}
