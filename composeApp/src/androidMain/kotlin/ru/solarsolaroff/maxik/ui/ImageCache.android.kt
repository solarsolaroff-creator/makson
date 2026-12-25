package ru.solarsolaroff.maxik.ui

import ru.solarsolaroff.maxik.Session
import ru.solarsolaroff.maxik.data.blobFilesSize
import ru.solarsolaroff.maxik.data.deleteAllBlobFiles
import java.io.File

actual fun imageCacheDirectory(): String? = runCatching { File(Session.appContext.cacheDir, "image_cache").absolutePath }.getOrNull()

actual fun imageCacheSizeOnDisk(): Long = runCatching { blobFilesSize(File(Session.appContext.cacheDir, "image_cache")) }.getOrDefault(0L)

actual fun clearImageCacheOnDisk() {
    runCatching { deleteAllBlobFiles(File(Session.appContext.cacheDir, "image_cache")) }
}
