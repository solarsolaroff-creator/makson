package ru.solarsolaroff.maxik.ai

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import ru.solarsolaroff.maxik.net.createHttpClient

interface AiProvider {
    suspend fun complete(
        system: String,
        user: String,
        maxTokens: Int = 512,
    ): String
}

/** Works with any OpenAI-compatible `/chat/completions` endpoint. */
class OpenAiCompatProvider(
    baseUrl: String,
    private val apiKey: String?,
    private val model: String,
) : AiProvider {
    private val endpoint: String

    init {
        val base = AiUrlUtils.normalizeBaseUrl(baseUrl)
        endpoint = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
    }

    override suspend fun complete(
        system: String,
        user: String,
        maxTokens: Int,
    ): String {
        val body =
            buildJsonObject {
                put("model", model.trim().ifEmpty { AiSettings().model })
                putJsonArray("messages") {
                    addJsonObject {
                        put("role", "system")
                        put("content", system)
                    }
                    addJsonObject {
                        put("role", "user")
                        put("content", user)
                    }
                }
                put("max_tokens", maxTokens)
                put("temperature", 0.4)
            }.toString()
        val headers = mutableMapOf<String, String>()
        if (!apiKey.isNullOrBlank()) headers["Authorization"] = "Bearer ${apiKey.trim()}"
        val raw = AiHttp.postJson(endpoint, headers, body)
        val text =
            runCatching {
                AiJson
                    .parseToJsonElement(raw)
                    .jsonObject["choices"]
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("message")
                    ?.jsonObject
                    ?.get("content")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.trim()
                    .orEmpty()
            }.getOrDefault("")
        if (text.isEmpty()) throw AiException("Эндпоинт вернул пустой ответ")
        return text
    }
}

/** Anthropic Messages API provider. */
class AnthropicProvider(
    private val apiKey: String,
    private val model: String,
    private val endpoint: String = "https://api.anthropic.com/v1/messages",
) : AiProvider {
    init {
        if (apiKey.isBlank()) throw AiException("Укажите API-ключ Anthropic в настройках ИИ")
    }

    override suspend fun complete(
        system: String,
        user: String,
        maxTokens: Int,
    ): String {
        val body =
            buildJsonObject {
                put("model", model.trim().ifEmpty { AiSettings().anthropicModel })
                put("max_tokens", maxTokens)
                put("system", system)
                putJsonArray("messages") {
                    addJsonObject {
                        put("role", "user")
                        put("content", user)
                    }
                }
            }.toString()
        val raw =
            AiHttp.postJson(
                url = endpoint,
                headers =
                    mapOf(
                        "x-api-key" to apiKey.trim(),
                        "anthropic-version" to "2023-06-01",
                    ),
                body = body,
            )
        val text =
            runCatching {
                val content = AiJson.parseToJsonElement(raw).jsonObject["content"]?.jsonArray
                buildString {
                    content?.forEach { element ->
                        val block = element.jsonObject
                        if (block["type"]?.jsonPrimitive?.contentOrNull == "text") {
                            append(block["text"]?.jsonPrimitive?.contentOrNull.orEmpty())
                        }
                    }
                }.trim()
            }.getOrDefault("")
        if (text.isEmpty()) throw AiException("Anthropic вернул пустой ответ")
        return text
    }
}

private val AiJson = Json { ignoreUnknownKeys = true }

/** Shared, lazily created Ktor client for AI requests (same engine as the rest of the app). */
internal object AiHttp {
    private val http: HttpClient by lazy { createHttpClient() }

    suspend fun postJson(
        url: String,
        headers: Map<String, String>,
        body: String,
    ): String =
        try {
            val response =
                http.post(url) {
                    header("Accept", "application/json")
                    headers.forEach { (name, value) -> header(name, value) }
                    setBody(TextContent(body, ContentType.Application.Json))
                }
            val raw = response.bodyAsText()
            if (!response.status.isSuccess()) {
                val detail =
                    runCatching {
                        val obj = AiJson.parseToJsonElement(raw).jsonObject
                        val error = obj["error"]
                        if (error is JsonObject) {
                            error["message"]?.jsonPrimitive?.contentOrNull
                        } else {
                            error?.jsonPrimitive?.contentOrNull
                        }
                    }.getOrNull()?.takeIf { it.isNotBlank() } ?: raw
                throw AiException("Сервер ИИ вернул HTTP ${response.status.value}: ${detail.take(300)}")
            }
            raw
        } catch (e: CancellationException) {
            throw e
        } catch (e: AiException) {
            throw e
        } catch (e: Exception) {
            throw AiException("Сетевая ошибка: ${e.message ?: e::class.simpleName ?: "неизвестно"}")
        }
}
