package ru.solarsolaroff.maxik.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ru.solarsolaroff.maxik.model.Sticker
import ru.solarsolaroff.maxik.model.StickerShelf
import ru.solarsolaroff.maxik.ui.AppIcons
import ru.solarsolaroff.maxik.ui.components.AppSheet
import ru.solarsolaroff.maxik.ui.components.initials
import ru.solarsolaroff.maxik.ui.theme.Radius
import ru.solarsolaroff.maxik.ui.theme.Spacing

/** Key of the «Недавние» tab in the set row (a real set has a numeric id). */
private const val RECENT = -1L
private const val CUSTOM = -2L

/**
 * The sticker panel: a row of the user's sets («Недавние» first), the selected one's stickers
 * in a grid; a tap sends. A set's stickers are asked for when it is selected, not before.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
internal fun StickerSheet(
    /** Null while it loads. */
    shelf: StickerShelf?,
    stickers: Map<Long, Sticker>,
    onLoad: (List<Long>) -> Unit,
    onSend: (Sticker) -> Unit,
    onDismiss: () -> Unit,
    customStickers: List<String> = emptyList(),
    onAddCustom: (String) -> Unit = {},
    onSendCustom: (String) -> Unit = {},
    onRemoveCustom: (String) -> Unit = {},
    stickerBot: String = "",
    onSetStickerBot: (String) -> Unit = {},
    onCreateStickerViaBot: (String) -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    var selected by remember { mutableStateOf<Long?>(null) }
    val hasServerStickers = shelf != null && (shelf.sets.isNotEmpty() || shelf.recent.isNotEmpty())
    val current = selected ?: when {
        customStickers.isNotEmpty() && !hasServerStickers -> CUSTOM
        shelf?.recent?.isNotEmpty() == true -> RECENT
        shelf?.sets?.firstOrNull() != null -> shelf.sets.first().id
        else -> CUSTOM
    }
    val ids =
        if (current == RECENT) {
            shelf?.recent.orEmpty()
        } else {
            shelf?.sets?.firstOrNull { it.id == current }?.stickerIds.orEmpty()
        }
    LaunchedEffect(current, ids) { if (current != CUSTOM && ids.isNotEmpty()) onLoad(ids) }
    val pickSticker = ru.solarsolaroff.maxik.ui.rememberStickerPickLauncher { onAddCustom(it) }
    var showBotDialog by remember { mutableStateOf(false) }
    var botDraft by remember(stickerBot) { mutableStateOf(stickerBot) }
    val pickStickerForBot = ru.solarsolaroff.maxik.ui.rememberStickerPickLauncher { path ->
        onSetStickerBot(botDraft)
        onCreateStickerViaBot(path)
        onDismiss()
    }
    if (showBotDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showBotDialog = false },
            title = { Text("Стикер через бота") },
            text = {
                Column {
                    Text("Укажи username/телефон бота, который делает стикеры в Max. Фото отправится боту в фоне, без открытия чата.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    androidx.compose.foundation.layout.Spacer(Modifier.height(Spacing.s))
                    androidx.compose.material3.OutlinedTextField(value = botDraft, onValueChange = { botDraft = it }, singleLine = true, label = { Text("Бот (@username или телефон)") })
                }
            },
            confirmButton = { TextButton(onClick = { onSetStickerBot(botDraft); showBotDialog = false; pickStickerForBot() }, enabled = botDraft.isNotBlank()) { Text("Выбрать фото") } },
            dismissButton = { TextButton(onClick = { showBotDialog = false }) { Text("Отмена") } },
        )
    }
    AppSheet(onDismiss) {
        Column(Modifier.padding(bottom = Spacing.m)) {
            if (shelf == null && customStickers.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.5.dp)
                }
            } else {
                LazyRow(
                    Modifier.fillMaxWidth().padding(horizontal = Spacing.m),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    item(key = "custom") {
                        SetTab(current == CUSTOM, "Мои", { selected = CUSTOM }) {
                            Icon(AppIcons.Add, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(24.dp))
                        }
                    }
                    if (shelf?.recent?.isNotEmpty() == true) {
                        item(key = "recent") {
                            SetTab(current == RECENT, "Недавние", { selected = RECENT }) {
                                Icon(AppIcons.Clock, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                    items(shelf?.sets.orEmpty(), key = { it.id }) { set ->
                        SetTab(current == set.id, set.name, { selected = set.id }) {
                            if (set.iconUrl != null) {
                                AsyncImage(model = set.iconUrl, contentDescription = null, modifier = Modifier.size(32.dp))
                            } else {
                                Text(initials(set.name), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (current == CUSTOM) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.s), verticalAlignment = Alignment.CenterVertically) {
                        Text("Свои стикеры", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showBotDialog = true }) { Text("Через бота") }
                        TextButton(onClick = pickSticker) { Text("Добавить") }
                    }
                    if (customStickers.isEmpty()) {
                        Text(
                            "Добавьте картинки из галереи — они будут отправляться как стикеры/картинки.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xxl, vertical = Spacing.xl),
                        )
                    } else {
                        LazyVerticalGrid(
                            GridCells.Fixed(4),
                            Modifier.fillMaxWidth().height(320.dp).padding(horizontal = Spacing.m).padding(top = Spacing.s),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                        ) {
                            items(customStickers, key = { it }) { path ->
                                Box(
                                    Modifier.aspectRatio(1f).clip(RoundedCornerShape(Radius.small))
                                        .combinedClickable(onClick = { onSendCustom(path) }, onLongClick = { onRemoveCustom(path) })
                                        .padding(Spacing.xs),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AsyncImage(model = path, contentDescription = "Свой стикер", modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                        Text(
                            "Долгое нажатие — удалить стикер.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = Spacing.l, vertical = Spacing.xs),
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        GridCells.Fixed(4),
                        Modifier.fillMaxWidth().height(320.dp).padding(horizontal = Spacing.m).padding(top = Spacing.s),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                    ) {
                        items(ids, key = { it }) { id ->
                            val sticker = stickers[id]
                            Box(
                                Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(Radius.small))
                                    .background(if (sticker == null) cs.surfaceContainerHigh else Color.Transparent)
                                    .clickable(enabled = sticker != null) { sticker?.let(onSend) }
                                    .padding(Spacing.xs),
                            ) {
                                if (sticker != null) {
                                    AsyncImage(model = sticker.url, contentDescription = "Стикер", modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetTab(
    active: Boolean,
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Box(
        Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(Radius.small))
            .background(if (active) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
            .clickable(onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { icon() }
}
