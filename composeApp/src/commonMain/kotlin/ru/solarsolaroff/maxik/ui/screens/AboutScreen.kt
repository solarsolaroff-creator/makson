package ru.solarsolaroff.maxik.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import ru.solarsolaroff.maxik.ui.AppLinks
import ru.solarsolaroff.maxik.ui.components.GroupCard
import ru.solarsolaroff.maxik.ui.components.groupRowDivider
import ru.solarsolaroff.maxik.ui.components.openUriSafely
import ru.solarsolaroff.maxik.ui.theme.Spacing

private const val APP_VERSION = "1.0.0"

/** "About" screen: what the app is, its version, and GPL-3.0 attribution. */
@Composable
internal fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = { SubPageBar("О программе", onBack) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.l, vertical = Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            Text("Maxik", style = MaterialTheme.typography.headlineMedium, maxLines = 1)
            Text(
                "Версия $APP_VERSION",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Неофициальный клиент MAX для Android с открытым исходным кодом. Без рекламы и трекеров. " +
                    "Встроенный ИИ-ассистент работает с вашим ключом и не отправляет его серверам мессенджера.",
                style = MaterialTheme.typography.bodyMedium.copy(lineBreak = LineBreak.Paragraph),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.s),
            )
            val uriHandler = LocalUriHandler.current
            GroupCard("Свободное ПО и лицензия", modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Maxik — производная работа от проекта Avenarius (© участники Avenarius). " +
                        "Maxik распространяется под лицензией GNU GPL v3.0; исходный код открыт. " +
                        "Изменения относительно Avenarius: новый пакет и оформление, отключение резервного " +
                        "копирования данных, добавлен ИИ-ассистент с хранилищем ключей в Android Keystore.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(Spacing.l),
                )
                SupportLink(
                    title = "Исходный код Avenarius (GPL-3.0)",
                    text = "Оригинальный проект, на котором основан Maxik.",
                    onClick = { uriHandler.openUriSafely(AppLinks.UPSTREAM) },
                )
                SupportLink(
                    title = "Текст лицензии GNU GPL v3.0",
                    text = "Условия распространения и изменения кода.",
                    onClick = { uriHandler.openUriSafely(AppLinks.GPL) },
                )
            }
            Text(
                "Maxik не связан с сервисом MAX; товарные знаки принадлежат их владельцам.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                AppLinks.UPSTREAM,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SupportLink(
    title: String,
    text: String,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .groupRowDivider(Spacing.l)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.l, vertical = Spacing.m),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
