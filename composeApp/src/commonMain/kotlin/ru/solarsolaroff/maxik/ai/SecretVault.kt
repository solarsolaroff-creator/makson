package ru.solarsolaroff.maxik.ai

/**
 * Device-only storage for API keys. Implementations must never sync or upload
 * secrets: Android encrypts them with a non-exportable key in Android Keystore.
 */
interface SecretVault {
    fun put(
        name: String,
        value: String?,
    )

    fun get(name: String): String?

    fun has(name: String): Boolean = !get(name).isNullOrBlank()

    fun clearAll()
}

/** Non-persistent fallback used by tests and previews. */
class InMemorySecretVault : SecretVault {
    private val values = mutableMapOf<String, String>()

    override fun put(
        name: String,
        value: String?,
    ) {
        if (value.isNullOrBlank()) values.remove(name) else values[name] = value
    }

    override fun get(name: String): String? = values[name]

    override fun clearAll() = values.clear()
}
