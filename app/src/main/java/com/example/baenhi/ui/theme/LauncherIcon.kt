package com.example.baenhi.ui.theme

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Dynamic launcher icon: one activity-alias per accent colour in the
 * manifest (`.MainActivityBlue`, `.MainActivityTeal`, …), each pointing at
 * an adaptive icon whose logo circle is that colour. Selecting a colour in
 * Settings enables its alias and disables the rest, so the home-screen
 * icon becomes the selected colour. The red accent keeps the original
 * white/black logo aliases, so the existing logo-background choice still
 * works there; for other colours the icon sits on white.
 *
 * The launcher may take a few seconds to refresh the icon after a switch.
 */
private fun aliasName(accentId: String, logoVariant: String): String = when {
    accentId == "red" && logoVariant == "black" -> ".MainActivityBlack"
    accentId == "red" -> ".MainActivityWhite"
    // "black" accent would clash with the black-logo alias above.
    accentId == "black" -> ".MainActivityBlackAccent"
    else -> ".MainActivity" + accentId.replaceFirstChar { it.uppercase() }
}

/** Every launcher alias, with whether the manifest enables it by default. */
private val allAliases: List<Pair<String, Boolean>> =
    listOf(".MainActivityWhite" to true, ".MainActivityBlack" to false) +
        ThemeAccents.filter { it.id != "red" }
            .map { aliasName(it.id, "white") to false }

fun applyLauncherIcon(context: Context, accentId: String, logoVariant: String) {
    val pm = context.packageManager
    val target = aliasName(accentId, logoVariant)

    fun effectivelyEnabled(alias: String, manifestDefault: Boolean): Boolean =
        when (pm.getComponentEnabledSetting(ComponentName(context, context.packageName + alias))) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED -> false
            else -> manifestDefault // COMPONENT_ENABLED_STATE_DEFAULT
        }

    // Already showing the right icon: do nothing, so opening the app does
    // not make the launcher redraw the icon every time.
    val alreadyCorrect = allAliases.all { (alias, manifestDefault) ->
        effectivelyEnabled(alias, manifestDefault) == (alias == target)
    }
    if (alreadyCorrect) return

    // Enable the new alias first, then disable the others, so the app
    // never momentarily has no launcher entry.
    runCatching {
        pm.setComponentEnabledSetting(
            ComponentName(context, context.packageName + target),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
    }
    allAliases.forEach { (alias, _) ->
        if (alias != target) {
            runCatching {
                pm.setComponentEnabledSetting(
                    ComponentName(context, context.packageName + alias),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}
