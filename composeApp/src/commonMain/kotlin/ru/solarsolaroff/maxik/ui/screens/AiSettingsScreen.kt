package ru.solarsolaroff.maxik.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import ru.solarsolaroff.maxik.ai.AiProviderType
import ru.solarsolaroff.maxik.ai.AiSettings
import ru.solarsolaroff.maxik.ui.components.GroupCard
import ru.solarsolaroff.maxik.ui.theme.Spacing

/**
 * Settings → "ИИ-ассистент": provider, endpoint, model, privacy redaction and
 * device-only API keys. Actual keys are write-only here: the screen only shows
 * whether one is stored, never the stored value.
 */
@Composable
internal fun AiSettingsScreen(
    settings: AiSettings,
    hasOpenAiKey: Boolean,
    hasAnthropicKey: Boolean,
    busy: Boolean,
    error: String?,
    onBack: () -> Unit,
    onSave: (AiSettings) -> Unit,
    onSaveKey: (AiProviderType, String) -> Unit,
    onClearKey: (AiProviderType) -> Unit,
    onClearError: () -> Unit,
) {
    var provider by remember(settings) { mutableStateOf(settings.provider) }
    var baseUrl by remember(settings) { mutableStateOf(settings.baseUrl) }
    var model by remember(settings) { mutableStateOf(settings.model) }
    var anthropicModel by remember(settings) { mutableStateOf(settings.anthropicModel) }
    var redact by remember(settings) { mutableStateOf(settings.redactSensitive) }
    var openAiKey by remember { mutableStateOf("") }
    var anthropicKey by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme

    Scaffold(
        topBar = { SubPageBar("ИИ-ассистент", onBack) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.l, vertical = Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            Text(
                "Нейросеть помогает в чатах: пересказывает непрочитанные сообщения и предлагает варианты ответа по команде /ai. " +
                    "Можно подключить любую OpenAI-совместимую модель (OpenAI, Groq, OpenRouter, Together и т.д.) или Anthropic. " +
                    "Ассистент только показывает текст и никогда не отправляет сообщения сам.",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
            )

            GroupCard("Провайдер") {
                Column(
                    Modifier.fillMaxWidth().padding(Spacing.l),
                    verticalArrangement = Arrangement.spacedBy(Spacing.s),
                ) {
                    if (provider == AiProviderType.LOCAL_OPENAI) {
                        Button(onClick = { provider = AiProviderType.LOCAL_OPENAI }, modifier = Modifier.fillMaxWidth()) {
                            Text("OpenAI-совместимый (любой сервер)")
                        }
                        OutlinedButton(onClick = { provider = AiProviderType.ANTHROPIC; saved = false }, modifier = Modifier.fillMaxWidth()) {
                            Text("Anthropic (облако)")
                        }
                    } else {
                        OutlinedButton(onClick = { provider = AiProviderType.LOCAL_OPENAI; saved = false }, modifier = Modifier.fillMaxWidth()) {
                            Text("OpenAI-совместимый (любой сервер)")
                        }
                        Button(onClick = { provider = AiProviderType.ANTHROPIC }, modifier = Modifier.fillMaxWidth()) {
                            Text("Anthropic (облако)")
                        }
                    }
                    if (provider == AiProviderType.LOCAL_OPENAI) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                            OutlinedButton(onClick = { baseUrl = "https://api.openai.com/v1"; model = "gpt-4o-mini"; saved = false }, modifier = Modifier.weight(1f)) { Text("OpenAI") }
                            OutlinedButton(onClick = { baseUrl = "https://api.groq.com/openai/v1"; model = "llama-3.1-8b-instant"; saved = false }, modifier = Modifier.weight(1f)) { Text("Groq") }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                            OutlinedButton(onClick = { baseUrl = "https://openrouter.ai/api/v1"; model = "google/gemma-3-27b-it:free"; saved = false }, modifier = Modifier.weight(1f)) { Text("OpenRouter") }
                            OutlinedButton(onClick = { baseUrl = "http://127.0.0.1:11434/v1"; model = "qwen2.5:3b"; saved = false }, modifier = Modifier.weight(1f)) { Text("Локально") }
                        }
                        OutlinedButton(
                            onClick = { baseUrl = "https://opencode.ai/zen/v1"; model = "gpt-5-nano"; saved = false },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("OpenCode API (opencode.ai/zen)") }
                    }
                }
            }

            if (provider == AiProviderType.LOCAL_OPENAI) {
                GroupCard("Эндпоинт") {
                    Column(
                        Modifier.fillMaxWidth().padding(Spacing.l),
                        verticalArrangement = Arrangement.spacedBy(Spacing.m),
                    ) {
                        OutlinedTextField(
                            value = baseUrl,
                            onValueChange = { baseUrl = it; saved = false },
                            label = { Text("Base URL") },
                            placeholder = { Text("http://127.0.0.1:11434/v1") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it; saved = false },
                            label = { Text("Модель") },
                            placeholder = { Text("qwen2.5:3b") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            "Подходят Ollama, llama.cpp server, LM Studio и другие OpenAI-совместимые API. " +
                                "Адреса http:// разрешены только для 127.0.0.1, localhost и 10.0.2.2; " +
                                "удалённый сервер должен работать по HTTPS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = openAiKey,
                            onValueChange = { openAiKey = it; saved = false },
                            label = { Text("API-ключ (необязательно)") },
                            placeholder = { Text(if (hasOpenAiKey) "Ключ сохранён" else "Для локального сервера не нужен") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                            Button(
                                onClick = {
                                    onSaveKey(AiProviderType.LOCAL_OPENAI, openAiKey)
                                    openAiKey = ""
                                    saved = true
                                },
                                enabled = openAiKey.isNotBlank(),
                                modifier = Modifier.weight(1f),
                            ) { Text("Сохранить ключ") }
                            OutlinedButton(
                                onClick = {
                                    onClearKey(AiProviderType.LOCAL_OPENAI)
                                    saved = true
                                },
                                enabled = hasOpenAiKey,
                                modifier = Modifier.weight(1f),
                            ) { Text("Удалить") }
                        }
                    }
                }
            } else {
                GroupCard("Anthropic") {
                    Column(
                        Modifier.fillMaxWidth().padding(Spacing.l),
                        verticalArrangement = Arrangement.spacedBy(Spacing.m),
                    ) {
                        OutlinedTextField(
                            value = anthropicModel,
                            onValueChange = { anthropicModel = it; saved = false },
                            label = { Text("Модель") },
                            placeholder = { Text("claude-sonnet-4-5") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = anthropicKey,
                            onValueChange = { anthropicKey = it; saved = false },
                            label = { Text("API-ключ Anthropic") },
                            placeholder = { Text(if (hasAnthropicKey) "Ключ сохранён" else "sk-ant-…") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                            Button(
                                onClick = {
                                    onSaveKey(AiProviderType.ANTHROPIC, anthropicKey)
                                    anthropicKey = ""
                                    saved = true
                                },
                                enabled = anthropicKey.isNotBlank(),
                                modifier = Modifier.weight(1f),
                            ) { Text("Сохранить ключ") }
                            OutlinedButton(
                                onClick = {
                                    onClearKey(AiProviderType.ANTHROPIC)
                                    saved = true
                                },
                                enabled = hasAnthropicKey,
                                modifier = Modifier.weight(1f),
                            ) { Text("Удалить") }
                        }
                        Text(
                            "Облачный запрос отправляет фрагмент переписки в Anthropic. " +
                                "Перед первым таким запросом приложение отдельно попросит подтверждение.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            GroupCard("Приватность") {
                Row(
                    Modifier.fillMaxWidth().padding(Spacing.l),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Скрывать личные данные", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Телефоны, номера карт и e-mail заменяются метками перед отправкой в ИИ.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    Switch(checked = redact, onCheckedChange = { redact = it; saved = false })
                }
            }

            Text(
                "API-ключи хранятся только на этом устройстве, в Android Keystore, и никогда не отправляются " +
                    "серверам мессенджера. Настройки ИИ не синхронизируются и исключены из резервных копий.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )

            error?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = cs.error)
            }
            if (saved && error == null) {
                Text("Сохранено", style = MaterialTheme.typography.bodyMedium, color = cs.primary)
            }

            Button(
                onClick = {
                    onClearError()
                    saved = true
                    onSave(
                        AiSettings(
                            provider = provider,
                            baseUrl = baseUrl,
                            model = model,
                            anthropicModel = anthropicModel,
                            redactSensitive = redact,
                            remoteConsent = settings.remoteConsent,
                        ),
                    )
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Сохранить настройки") }

            Text(
                "Как пользоваться: откройте чат с непрочитанными сообщениями и нажмите «Пересказать» в шапке " +
                    "или введите в поле ввода /ai либо /ai <задача> — например, «/ai вежливо откажись».",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(bottom = Spacing.l),
            )
        }
    }
}
