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
        val packageManager = context.packageManager
        return runCatching {
            fun setIfNeeded(suffix: String, enabled: Boolean) {
                val component = ComponentName(context.packageName, context.packageName + suffix)
                val state = packageManager.getComponentEnabledSetting(component)
                val effective = when (state) {
                    PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> suffix == aliases["original"]
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                    else -> false
                }
                if (effective != enabled) packageManager.setComponentEnabledSetting(
                    component,
                    if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
            // Enable destination first: never leave the package without a launcher entry.
            setIfNeeded(selectedSuffix, true)
            aliases.values.filterNot { it == selectedSuffix }.forEach { setIfNeeded(it, false) }
        }.isSuccess
    }
}
