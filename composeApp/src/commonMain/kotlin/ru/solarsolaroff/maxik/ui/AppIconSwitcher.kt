package ru.solarsolaroff.maxik.ui

data class AppIconOption(val alias: String, val label: String)

val APP_ICON_OPTIONS = listOf(
    AppIconOption("LauncherDefault", "Maxik"),
    AppIconOption("LauncherCalc", "Калькулятор"),
    AppIconOption("LauncherNotes", "Заметки"),
    AppIconOption("LauncherMusic", "Музыка"),
    AppIconOption("LauncherWeather", "Погода"),
)

expect fun applyAppIcon(alias: String)
