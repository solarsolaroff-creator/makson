package ru.solarsolaroff.maxik.ai

import ru.solarsolaroff.maxik.data.AppStorage
import ru.solarsolaroff.maxik.data.Prefs
import ru.solarsolaroff.maxik.model.Message
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

class AiAssistantTest {
    @Test
    fun redactorMasksPhonesCardsAndEmails() {
        val raw = "Позвони +7 (999) 123-45-67, карта 4111 1111 1111 1111, почта user@example.com"
        val clean = AiRedactor.redact(raw)
        assertFalse(clean.contains("999"))
        assertFalse(clean.contains("4111"))
        assertFalse(clean.contains("user@example.com"))
        assertTrue(clean.contains("[телефон]"))
        assertTrue(clean.contains("[номер]"))
        assertTrue(clean.contains("[email]"))
    }

    @Test
    fun repliesAreParsedIntoThreeVariants() {
        val parsed =
            AiPrompts
                .parseReplies("1. Привет!\n2) Спасибо, всё хорошо.\n- До встречи.\nЛишнее")
                .let { it }
        assertEquals(listOf("Привет!", "Спасибо, всё хорошо.", "До встречи."), parsed.take(3))
        assertEquals(3, AiPrompts.parseReplies("1. a\n2. b\n3. c\n4. d").size)
        assertTrue(AiPrompts.parseReplies("   \n ").isEmpty())
    }

    @Test
    fun messageFormattingSkipsBlankAndUsesNames() {
        val messages =
            listOf(
                Message(id = "1", cid = null, chatId = 1, senderId = 10, text = "Привет", time = 1),
                Message(id = "2", cid = null, chatId = 1, senderId = 10, text = "  ", time = 2),
                Message(id = "3", cid = null, chatId = 1, senderId = 20, text = "Как дела?", time = 3),
            )
        val formatted =
            AiPrompts.formatMessages(messages, nameOf = { m -> if (m.senderId == 10L) "Аня" else "Борис" })
        assertEquals("Аня: Привет\nБорис: Как дела?", formatted)
    }

    @Test
    fun urlValidationAllowsLocalHttpAndRemoteHttpsOnly() {
        assertTrue(AiUrlUtils.isLocal("http://127.0.0.1:11434/v1"))
        assertTrue(AiUrlUtils.isLocal("http://localhost:8080/v1"))
        assertTrue(AiUrlUtils.isLocal("http://10.0.2.2:11434/v1"))
        assertFalse(AiUrlUtils.isLocal("https://api.example.com/v1"))
        assertEquals("http://127.0.0.1:11434/v1", AiUrlUtils.normalizeBaseUrl(" http://127.0.0.1:11434/v1/ "))
        try {
            AiUrlUtils.normalizeBaseUrl("http://api.example.com/v1")
            fail("remote http should be rejected")
        } catch (e: AiException) {
            assertTrue(e.message.orEmpty().contains("HTTPS"))
        }
        assertEquals(
            "https://api.example.com/v1",
            AiUrlUtils.normalizeBaseUrl("https://api.example.com/v1/"),
        )
    }

    @Test
    fun aiSettingsRoundTripThroughStorage() {
        val storage = MapStorage()
        val prefs = Prefs(storage)
        val defaults = prefs.aiSettings
        assertEquals(AiProviderType.LOCAL_OPENAI, defaults.provider)
        assertTrue(defaults.redactSensitive)
        assertFalse(defaults.isRemote)

        val custom =
            AiSettings(
                provider = AiProviderType.ANTHROPIC,
                baseUrl = "https://example.com/v1",
                model = "my-model",
                anthropicModel = "claude-test",
                redactSensitive = false,
                remoteConsent = true,
            )
        prefs.aiSettings = custom
        assertEquals(custom, Prefs(storage).aiSettings)
        assertTrue(custom.isRemote)
    }

    @Test
    fun inMemoryVaultStoresAndClearsSecrets() {
        val vault = InMemorySecretVault()
        assertFalse(vault.has(AiSecrets.OPENAI_KEY))
        vault.put(AiSecrets.OPENAI_KEY, "secret-123")
        assertTrue(vault.has(AiSecrets.OPENAI_KEY))
        assertEquals("secret-123", vault.get(AiSecrets.OPENAI_KEY))
        vault.put(AiSecrets.OPENAI_KEY, "  ")
        assertFalse(vault.has(AiSecrets.OPENAI_KEY))
        assertNull(vault.get(AiSecrets.OPENAI_KEY))
        vault.put(AiSecrets.ANTHROPIC_KEY, "x")
        vault.clearAll()
        assertNull(vault.get(AiSecrets.ANTHROPIC_KEY))
        assertNull(vault.get("missing"))
    }

    private class MapStorage : AppStorage {
        private val map = mutableMapOf<String, String>()

        override fun getString(key: String): String? = map[key]

        override fun putString(
            key: String,
            value: String?,
        ) {
            if (value == null) map.remove(key) else map[key] = value
        }

        override fun readBlob(name: String): String? = null

        override fun writeBlob(
            name: String,
            value: String,
        ) = Unit

        override fun deleteBlob(name: String) = Unit

        override fun deleteAllBlobs() = Unit

        override fun blobsSizeBytes(): Long = 0
    }
}
