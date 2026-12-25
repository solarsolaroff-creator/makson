package ru.solarsolaroff.maxik.ai

/** Which backend the built-in AI assistant talks to. */
enum class AiProviderType {
    /** Any OpenAI-compatible `/chat/completions` endpoint (Ollama, llama.cpp, LM Studio…). */
    LOCAL_OPENAI,

    /** Anthropic Messages API (remote, always requires explicit consent). */
    ANTHROPIC,
}

/** User-configurable AI assistant settings. API keys are kept separately in [SecretVault]. */
data class AiSettings(
    val provider: AiProviderType = AiProviderType.LOCAL_OPENAI,
    /** Default is a local Ollama instance on the same device; nothing leaves the phone. */
    val baseUrl: String = "http://127.0.0.1:11434/v1",
    val model: String = "qwen2.5:3b",
    val anthropicModel: String = "claude-sonnet-4-5",
    /** Mask phones, bank cards and e-mails before sending text to the model. */
    val redactSensitive: Boolean = true,
    /** Confirmed that the configured remote endpoint may receive chat excerpts. */
    val remoteConsent: Boolean = false,
) {
    /** True when the configured endpoint is not on the local device / emulator loopback. */
    val isRemote: Boolean
        get() =
            when (provider) {
                AiProviderType.ANTHROPIC -> true
                AiProviderType.LOCAL_OPENAI -> !AiUrlUtils.isLocal(baseUrl)
            }
}

/** Names of secrets stored in [SecretVault]. */
object AiSecrets {
    const val OPENAI_KEY = "openai_compat_api_key"
    const val ANTHROPIC_KEY = "anthropic_api_key"
}

class AiException(
    message: String,
) : Exception(message)

/** Small URL helpers that work in common code (no java.net.URI). */
object AiUrlUtils {
    private val schemeRegex = Regex("""^([A-Za-z][A-Za-z0-9+.-]*)://([^/?#]+)""")
    private val localHosts = setOf("127.0.0.1", "localhost", "10.0.2.2", "::1", "[::1]")

    fun schemeOf(url: String): String? = schemeRegex.find(url.trim())?.groupValues?.getOrNull(1)?.lowercase()

    fun hostOf(url: String): String? {
        val authority = schemeRegex.find(url.trim())?.groupValues?.getOrNull(2) ?: return null
        val hostPort = authority.substringAfterLast('@')
        val host =
            if (hostPort.startsWith("[")) {
                hostPort.substringBefore(']') + "]"
            } else {
                hostPort.substringBefore(':')
            }
        return host.lowercase().takeIf { it.isNotBlank() }
    }

    fun isLocal(url: String): Boolean = hostOf(url) in localHosts

    fun isHttps(url: String): Boolean = schemeOf(url) == "https"

    /** Returns the normalized base URL or throws [AiException] with a human-readable reason. */
    fun normalizeBaseUrl(url: String): String {
        val trimmed = url.trim().trimEnd('/')
        if (trimmed.isEmpty()) throw AiException("Укажите Base URL эндпоинта")
        val host = hostOf(trimmed) ?: throw AiException("Некорректный URL эндпоинта")
        if (!isLocal(trimmed) && !isHttps(trimmed)) {
            throw AiException("Удалённый эндпоинт должен использовать HTTPS (сейчас: $host)")
        }
        return trimmed
    }
}
