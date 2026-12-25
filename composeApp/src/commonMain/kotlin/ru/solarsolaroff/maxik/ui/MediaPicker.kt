package ru.solarsolaroff.maxik.ui

import androidx.compose.runtime.Composable
import ru.solarsolaroff.maxik.model.PickedMedia

/**
 * Returns a launcher lambda that opens the platform photo/video picker. [onPicked]
 * fires with the chosen item (already read into memory), or not at all if the user
 * cancels. Android uses the system Photo Picker; desktop is a stub for now.
 */
@Composable
expect fun rememberPhotoPickLauncher(onPicked: (PickedMedia) -> Unit): () -> Unit

/** Launcher that captures a photo with the system camera. Desktop is a stub. */
@Composable
expect fun rememberCameraPhotoLauncher(onPicked: (PickedMedia) -> Unit): () -> Unit

/** Launcher that records a video with the system camera. Desktop is a stub. */
@Composable
expect fun rememberCameraVideoLauncher(onPicked: (PickedMedia) -> Unit): () -> Unit

/** Launcher that picks an arbitrary file (any MIME type). Desktop is a stub. */
@Composable
expect fun rememberFilePickLauncher(onPicked: (PickedMedia) -> Unit): () -> Unit

/** Launcher that picks a single image (for an avatar). Desktop is a stub. */
@Composable
expect fun rememberSingleImagePickLauncher(onPicked: (PickedMedia) -> Unit): () -> Unit

/** Picks an image and persists it as a custom chat wallpaper; returns local path/URI string. */
@Composable
expect fun rememberWallpaperPickLauncher(onPicked: (String) -> Unit): () -> Unit

/** Picks images and persists them as custom stickers; returns local path strings. */
@Composable
expect fun rememberStickerPickLauncher(onPicked: (String) -> Unit): () -> Unit

/** Builds a [ru.solarsolaroff.maxik.model.PickedMedia] from a local file path (for custom stickers). */
expect fun pickedMediaFromPath(path: String): ru.solarsolaroff.maxik.model.PickedMedia?

/** True on platforms where camera capture is available (Android). */
expect val cameraCaptureSupported: Boolean
