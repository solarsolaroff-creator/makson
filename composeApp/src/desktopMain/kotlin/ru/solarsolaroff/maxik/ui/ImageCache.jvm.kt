package ru.solarsolaroff.maxik.ui

import ru.solarsolaroff.maxik.data.blobFilesSize
import ru.solarsolaroff.maxik.data.deleteAllBlobFiles
import java.io.File

actual fun imageCacheDirectory(): String? =
    runCatching {
        File(System.getProperty("user.home"), ".maxik/image_cache").absolutePath
    }.getOrNull()

actual fun imageCacheSizeOnDisk(): Long =
    runCatching {
        blobFilesSize(File(System.getProperty("user.home"), ".maxik/image_cache"))
    }.getOrDefault(0L)

actual fun clearImageCacheOnDisk() {
    runCatching { deleteAllBlobFiles(File(System.getProperty("user.home"), ".maxik/image_cache")) }
}
