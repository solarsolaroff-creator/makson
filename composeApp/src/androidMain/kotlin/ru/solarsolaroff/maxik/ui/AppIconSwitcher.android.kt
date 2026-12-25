package ru.solarsolaroff.maxik.ui

import android.content.ComponentName
import android.content.pm.PackageManager
import ru.solarsolaroff.maxik.Session

actual fun applyAppIcon(alias: String) {
    val context = runCatching { Session.appContext }.getOrNull() ?: return
    val pm = context.packageManager
    val pkg = context.packageName
    val wanted = "$pkg.$alias"
    APP_ICON_OPTIONS.forEach { option ->
        val component = ComponentName(pkg, "$pkg.${option.alias}")
        val state = if ("$pkg.${option.alias}" == wanted) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        runCatching {
            pm.setComponentEnabledSetting(
                component,
                state,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
