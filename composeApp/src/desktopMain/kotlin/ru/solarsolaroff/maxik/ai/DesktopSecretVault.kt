package ru.solarsolaroff.maxik.ai

import java.io.File
import java.util.Properties

/**
 * Desktop fallback for [SecretVault]: a separate user-only properties file under
 * `~/.maxik/`. Android builds use [AndroidSecretVault] with the Android Keystore.
 */
class DesktopSecretVault : SecretVault {
    private val file = File(System.getProperty("user.home"), ".maxik/secrets.properties")
    private val props = Properties()

    init {
        if (file.exists()) file.inputStream().use { props.load(it) }
    }

    override fun put(
        name: String,
        value: String?,
    ) {
        if (value.isNullOrBlank()) props.remove(name) else props.setProperty(name, value)
        file.parentFile?.mkdirs()
        file.outputStream().use { props.store(it, "Maxik AI secrets (device only)") }
        runCatching {
            file.setReadable(false, false)
            file.setReadable(true, true)
            file.setWritable(false, false)
            file.setWritable(true, true)
        }
    }

    override fun get(name: String): String? = props.getProperty(name)

    override fun clearAll() {
        props.clear()
        if (file.exists()) file.delete()
    }
}
