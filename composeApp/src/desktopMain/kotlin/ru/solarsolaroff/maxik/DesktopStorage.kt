package ru.solarsolaroff.maxik

import ru.solarsolaroff.maxik.data.AppStorage
import ru.solarsolaroff.maxik.data.blobFilesSize
import ru.solarsolaroff.maxik.data.deleteAllBlobFiles
import ru.solarsolaroff.maxik.data.deleteBlobFile
import ru.solarsolaroff.maxik.data.readBlobFile
import ru.solarsolaroff.maxik.data.writeBlobFile
import java.io.File
import java.util.Properties

/**
 * [AppStorage] backed by a plain properties file under the user's home dir.
 * This is the desktop counterpart of AndroidStorage.
 */
class DesktopStorage : AppStorage {
    private val file = File(System.getProperty("user.home"), ".maxik/prefs.properties")
    private val blobDir = File(System.getProperty("user.home"), ".maxik/blobs")
    private val props = Properties()

    init {
        if (file.exists()) file.inputStream().use { props.load(it) }
    }

    override fun getString(key: String): String? = props.getProperty(key)

    override fun putString(
        key: String,
        value: String?,
    ) {
        if (value == null) props.remove(key) else props.setProperty(key, value)
        file.parentFile?.mkdirs()
        file.outputStream().use { props.store(it, "Maxik") }
    }

    override fun readBlob(name: String): String? = readBlobFile(blobDir, name)

    override fun writeBlob(
        name: String,
        value: String,
    ) = writeBlobFile(blobDir, name, value)

    override fun deleteBlob(name: String) = deleteBlobFile(blobDir, name)

    override fun deleteAllBlobs() = deleteAllBlobFiles(blobDir)

    override fun blobsSizeBytes(): Long = blobFilesSize(blobDir)
}
