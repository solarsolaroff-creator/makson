package ru.solarsolaroff.maxik.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ru.solarsolaroff.maxik.ui.AiChatMessage
import ru.solarsolaroff.maxik.ui.AppIcons
import ru.solarsolaroff.maxik.ui.theme.Radius
import ru.solarsolaroff.maxik.ui.theme.Spacing

@Composable
internal fun AiChatScreen(
    messages: List<AiChatMessage>,
    busy: Boolean,
    error: String?,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(messages.size, busy) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex + if (busy) 1 else 0)
    }

    Scaffold(
        topBar = {
            SubPageBar(title = "OpenCode", onBack = onBack) {
                TextButton(onClick = onOpenSettings) { Text("API") }
                TextButton(onClick = onClear) { Text("Очистить") }
            }
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                item {
                    Spacer(Modifier.height(Spacing.s))
                    Text(
                        "Отдельный AI-чат OpenCode. Использует API из настроек ИИ (OpenAI-совместимый / Anthropic).",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.xs),
                    )
                }
                items(messages) { msg ->
                    val mine = msg.role == "user"
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                    ) {
                        Box(
                            Modifier
                                .widthIn(max = 320.dp)
                                .clip(RoundedCornerShape(Radius.medium))
                                .background(if (mine) cs.primaryContainer else cs.surfaceContainerHigh)
                                .padding(Spacing.m),
                        ) {
                            Text(
                                msg.text,
                                color = if (mine) cs.onPrimaryContainer else cs.onSurface,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                if (busy) {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Box(
                                Modifier.clip(RoundedCornerShape(Radius.medium))
                                    .background(cs.surfaceContainerHigh)
                                    .padding(Spacing.m),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.height(18.dp).widthIn(min = 18.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }

            if (!error.isNullOrBlank()) {
                Text(
                    error,
                    color = cs.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = Spacing.l, vertical = Spacing.xs),
                )
            }

            Row(
                Modifier.fillMaxWidth().padding(Spacing.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Сообщение для OpenCode...") },
                    maxLines = 4,
                )
                IconButton(
                    onClick = {
                        val t = text.trim()
                        if (t.isNotBlank()) {
                            text = ""
                            onSend(t)
                        }
                    },
                    enabled = !busy && text.isNotBlank(),
                ) {
                    Icon(AppIcons.Send, contentDescription = "Отправить")
                }
            }
        }
    }
}
