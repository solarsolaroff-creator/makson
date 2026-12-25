package ru.solarsolaroff.maxik.ui

import androidx.compose.runtime.Composable
import ru.solarsolaroff.maxik.model.DeviceContact

// Desktop has no address book.
@Composable
actual fun rememberDeviceContacts(): List<DeviceContact> = emptyList()
