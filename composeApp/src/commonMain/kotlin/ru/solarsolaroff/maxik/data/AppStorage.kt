package ru.solarsolaroff.maxik.data

import ru.solarsolaroff.maxik.ai.AiProviderType
import ru.solarsolaroff.maxik.ai.AiSettings
import kotlin.random.Random

/**
 * Tiny key/value persistence abstraction. Each platform provides a concrete
 * implementation (SharedPreferences on Android, a properties file on desktop)
 * and passes it into the app at startup.
 */
interface AppStorage {
    fun getString(key: String): String?

    fun putString(
        key: String,
        value: String?,
    )

    // --- blobs ---------------------------------------------------------------
    //
    // The key/value side above is one document that each platform loads whole, so
    // anything sizeable (cached message history) would be parsed at startup whether
    // it was needed or not. Blobs are stored one file per name instead, so a chat's
    // history costs a read only when that chat is opened.

    /** The named blob's contents, or null if it isn't there (or can't be read). */
    fun readBlob(name: String): String?

    fun writeBlob(
        name: String,
        value: String,
    )

    fun deleteBlob(name: String)

    /** Drops every blob. The key/value entries above are untouched. */
    fun deleteAllBlobs()

    /** Total size of all blobs, in bytes. */
    fun blobsSizeBytes(): Long
}

/** Convenience accessors layered on top of the raw key/value store. */
class Prefs(
    // Internal (not private) so [AppCache] can layer its own keys over the same
    // store without every call site having to pass the storage around twice.
    internal val storage: AppStorage,
) {
    var token: String?
        get() = storage.getString(KEY_TOKEN)
        set(value) = storage.putString(KEY_TOKEN, value)

    var userId: Long?
        get() = storage.getString(KEY_USER_ID)?.toLongOrNull()
        set(value) = storage.putString(KEY_USER_ID, value?.toString())

    /** Theme preference: "system" (default), "dark" or "light". Survives logout. */
    var theme: String
        get() = storage.getString(KEY_THEME) ?: "system"
        set(value) = storage.putString(KEY_THEME, value)

    /**
     * Chats pinned on this device → when (epoch ms; 0 for pins saved before times were kept). The server
     * accepts a pin but may not keep it, so these hold the pins whatever it reports; [clear] drops them.
     * Stored as `id:time` pairs, comma-separated; older entries are a bare id.
     */
    var pinnedAt: Map<Long, Long>
        get() =
            storage
                .getString(KEY_PINNED)
                ?.split(',')
                ?.mapNotNull { entry ->
                    val parts = entry.split(':')
                    parts[0].toLongOrNull()?.let { it to (parts.getOrNull(1)?.toLongOrNull() ?: 0L) }
                }?.toMap() ?: emptyMap()
        set(value) = storage.putString(KEY_PINNED, value.entries.joinToString(",") { "${it.key}:${it.value}" }.ifEmpty { null })

    /** The chats in [pinnedAt]; setting it keeps the known pin times. */
    var pinnedChats: Set<Long>
        get() = pinnedAt.keys
        set(value) {
            val at = pinnedAt
            pinnedAt = value.associateWith { at[it] ?: 0L }
        }

    /** Accent color name (see Accent); like the theme, survives logout. */
    var accent: String?
        get() = storage.getString(KEY_ACCENT)
        set(value) = storage.putString(KEY_ACCENT, value)

    /** Whole-UI scale factor (1 = system size). */
    var uiScale: Float
        get() = scaleOf(KEY_UI_SCALE, UI_SCALE_RANGE)
        set(value) = storage.putString(KEY_UI_SCALE, value.toString())

    /** Text-only scale factor, on top of the system font size. */
    var fontScale: Float
        get() = scaleOf(KEY_FONT_SCALE, FONT_SCALE_RANGE)
        set(value) = storage.putString(KEY_FONT_SCALE, value.toString())

    /** "Отправка по вводу": Enter sends the message instead of breaking the line. */
    var sendOnEnter: Boolean
        get() = storage.getString(KEY_SEND_ON_ENTER) == "1"
        set(value) = storage.putString(KEY_SEND_ON_ENTER, if (value) "1" else null)

    /** Mod: show seconds in message/chat times. */
    var modShowSeconds: Boolean
        get() = storage.getString(KEY_MOD_SHOW_SECONDS) == "1"
        set(value) = storage.putString(KEY_MOD_SHOW_SECONDS, if (value) "1" else null)

    /** Mod: hide online/typing status in UI (local only). */
    var modHideOnline: Boolean
        get() = storage.getString(KEY_MOD_HIDE_ONLINE) == "1"
        set(value) = storage.putString(KEY_MOD_HIDE_ONLINE, if (value) "1" else null)

    /** Mod: show AI summary button in chat header. */
    var modAiButton: Boolean
        get() = storage.getString(KEY_MOD_AI_BUTTON) != "0"
        set(value) = storage.putString(KEY_MOD_AI_BUTTON, if (value) null else "0")

    /** Mod: glass-like translucent surfaces. */
    var modGlassStyle: Boolean
        get() = storage.getString(KEY_MOD_GLASS) == "1"
        set(value) = storage.putString(KEY_MOD_GLASS, if (value) "1" else null)

    /** Mod: hide obvious spam/ad messages. */
    var modHideAds: Boolean
        get() = storage.getString(KEY_MOD_HIDE_ADS) == "1"
        set(value) = storage.putString(KEY_MOD_HIDE_ADS, if (value) "1" else null)

    /** Material You rotating background shapes. */
    var modMaterialShapes: Boolean
        get() = storage.getString(KEY_MOD_MATERIAL_SHAPES) != "0"
        set(value) = storage.putString(KEY_MOD_MATERIAL_SHAPES, if (value) "1" else "0")

    /** Selected launcher icon alias. */
    var appIconAlias: String
        get() = storage.getString(KEY_APP_ICON) ?: "LauncherDefault"
        set(value) = storage.putString(KEY_APP_ICON, value)

    /** The chat background preset (see WALLPAPERS); per device, like the theme. */
    var chatWallpaper: Int
        get() = storage.getString(KEY_WALLPAPER)?.toIntOrNull() ?: 1
        set(value) = storage.putString(KEY_WALLPAPER, value.takeIf { it != 1 }?.toString())

    /** Custom chat wallpaper image URI/path; used when [chatWallpaper] == -1. */
    var customChatWallpaper: String?
        get() = storage.getString(KEY_CUSTOM_WALLPAPER)
        set(value) = storage.putString(KEY_CUSTOM_WALLPAPER, value?.takeIf { it.isNotBlank() })

    /** Locally created custom stickers (image file paths). */
    var customStickers: List<String>
        get() = storage.getString(KEY_CUSTOM_STICKERS)?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        set(value) = storage.putString(KEY_CUSTOM_STICKERS, value.filter { it.isNotBlank() }.joinToString("\n").takeIf { it.isNotBlank() })

    /** Bot username/phone used to create real Max stickers from photos (background). */
    var stickerBot: String
        get() = storage.getString(KEY_STICKER_BOT) ?: ""
        set(value) = storage.putString(KEY_STICKER_BOT, value.trim().takeIf { it.isNotBlank() })

    /** The emoji a double tap on a message reacts with; null = double tap does nothing. */
    var quickReaction: String?
        get() = storage.getString(KEY_QUICK_REACTION)
        set(value) = storage.putString(KEY_QUICK_REACTION, value)

    /** Built-in AI assistant settings. API keys themselves live in [SecretVault], never here. */
    var aiSettings: AiSettings
        get() {
            val defaults = AiSettings()
            val provider =
                runCatching {
                    AiProviderType.valueOf(storage.getString(KEY_AI_PROVIDER) ?: defaults.provider.name)
                }.getOrDefault(defaults.provider)
            return AiSettings(
                provider = provider,
                baseUrl = storage.getString(KEY_AI_BASE_URL) ?: defaults.baseUrl,
                model = storage.getString(KEY_AI_MODEL) ?: defaults.model,
                anthropicModel = storage.getString(KEY_AI_ANTHROPIC_MODEL) ?: defaults.anthropicModel,
                redactSensitive = storage.getString(KEY_AI_REDACT)?.toBooleanStrictOrNull() ?: defaults.redactSensitive,
                remoteConsent = storage.getString(KEY_AI_REMOTE_CONSENT)?.toBooleanStrictOrNull() ?: defaults.remoteConsent,
            )
        }
        set(value) {
            storage.putString(KEY_AI_PROVIDER, value.provider.name)
            storage.putString(KEY_AI_BASE_URL, value.baseUrl)
            storage.putString(KEY_AI_MODEL, value.model)
            storage.putString(KEY_AI_ANTHROPIC_MODEL, value.anthropicModel)
            storage.putString(KEY_AI_REDACT, value.redactSensitive.toString())
            storage.putString(KEY_AI_REMOTE_CONSENT, value.remoteConsent.toString())
        }

    private fun scaleOf(
        key: String,
        range: ClosedFloatingPointRange<Float>,
    ): Float = storage.getString(key)?.toFloatOrNull()?.coerceIn(range) ?: 1f

    /** A stable per-install device id (UUID format). Generated once, then persisted. */
    val deviceId: String
        get() = getOrCreate(KEY_DEVICE_ID)

    /** A stable per-install mt instance id (UUID format), required by the handshake. */
    val mtInstance: String
        get() = getOrCreate(KEY_MT_INSTANCE)

    private fun getOrCreate(key: String): String {
        storage.getString(key)?.let { return it }
        val generated = randomUuid()
        storage.putString(key, generated)
        return generated
    }

    fun clear() {
        token = null
        userId = null
        pinnedChats = emptySet()
    }

    companion object {
        val UI_SCALE_RANGE = 0.8f..1.3f
        val FONT_SCALE_RANGE = 0.8f..1.5f
        private const val KEY_ACCENT = "accent"
        private const val KEY_PINNED = "pinned_chats"
        private const val KEY_UI_SCALE = "ui_scale"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_SEND_ON_ENTER = "send_on_enter"
        private const val KEY_MOD_SHOW_SECONDS = "mod_show_seconds"
        private const val KEY_MOD_HIDE_ONLINE = "mod_hide_online"
        private const val KEY_MOD_AI_BUTTON = "mod_ai_button"
        private const val KEY_MOD_GLASS = "mod_glass_style"
        private const val KEY_MOD_HIDE_ADS = "mod_hide_ads"
        private const val KEY_APP_ICON = "app_icon_alias"
        private const val KEY_MOD_MATERIAL_SHAPES = "mod_material_shapes"
        private const val KEY_QUICK_REACTION = "quick_reaction"
        private const val KEY_WALLPAPER = "chat_wallpaper"
        private const val KEY_CUSTOM_WALLPAPER = "chat_wallpaper_custom"
        private const val KEY_CUSTOM_STICKERS = "custom_stickers"
        private const val KEY_STICKER_BOT = "sticker_bot"
        private const val KEY_AI_PROVIDER = "ai_provider"
        private const val KEY_AI_BASE_URL = "ai_base_url"
        private const val KEY_AI_MODEL = "ai_model"
        private const val KEY_AI_ANTHROPIC_MODEL = "ai_anthropic_model"
        private const val KEY_AI_REDACT = "ai_redact_sensitive"
        private const val KEY_AI_REMOTE_CONSENT = "ai_remote_consent"
        private const val KEY_TOKEN = "login_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_MT_INSTANCE = "mt_instance"
        private const val KEY_THEME = "theme"
    }
}

/** Generates a random UUID-v4-formatted string (8-4-4-4-12 hex). */
private fun randomUuid(): String {
    val hex = "0123456789abcdef"

    fun block(n: Int) = buildString { repeat(n) { append(hex[Random.nextInt(16)]) } }
    return "${block(8)}-${block(4)}-4${block(3)}-${hex[8 + Random.nextInt(4)]}${block(3)}-${block(12)}"
}
