package ru.solarsolaroff.maxik.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import ru.solarsolaroff.maxik.ui.components.openUriSafely

@Composable
actual fun rememberAppReviewLauncher(): () -> Unit {
    val uriHandler = LocalUriHandler.current
    return { uriHandler.openUriSafely(AppLinks.GITHUB) }
}
