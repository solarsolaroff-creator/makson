package ru.solarsolaroff.maxik.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import ru.solarsolaroff.maxik.resources.Res
import ru.solarsolaroff.maxik.resources.add
import ru.solarsolaroff.maxik.resources.alternate_email
import ru.solarsolaroff.maxik.resources.arrow_back
import ru.solarsolaroff.maxik.resources.arrow_downward
import ru.solarsolaroff.maxik.resources.attach_file
import ru.solarsolaroff.maxik.resources.bar_chart
import ru.solarsolaroff.maxik.resources.block
import ru.solarsolaroff.maxik.resources.bookmark_filled
import ru.solarsolaroff.maxik.resources.brightness_auto
import ru.solarsolaroff.maxik.resources.call
import ru.solarsolaroff.maxik.resources.call_end
import ru.solarsolaroff.maxik.resources.cameraswitch
import ru.solarsolaroff.maxik.resources.campaign_filled
import ru.solarsolaroff.maxik.resources.chat
import ru.solarsolaroff.maxik.resources.chat_filled
import ru.solarsolaroff.maxik.resources.check
import ru.solarsolaroff.maxik.resources.check_circle_filled
import ru.solarsolaroff.maxik.resources.chevron_right
import ru.solarsolaroff.maxik.resources.cleaning_services
import ru.solarsolaroff.maxik.resources.close
import ru.solarsolaroff.maxik.resources.collapse_content
import ru.solarsolaroff.maxik.resources.content_copy
import ru.solarsolaroff.maxik.resources.dark_mode
import ru.solarsolaroff.maxik.resources.database
import ru.solarsolaroff.maxik.resources.delete
import ru.solarsolaroff.maxik.resources.description_filled
import ru.solarsolaroff.maxik.resources.devices_filled
import ru.solarsolaroff.maxik.resources.done_all
import ru.solarsolaroff.maxik.resources.download
import ru.solarsolaroff.maxik.resources.edit
import ru.solarsolaroff.maxik.resources.expand_content
import ru.solarsolaroff.maxik.resources.favorite_filled
import ru.solarsolaroff.maxik.resources.folder
import ru.solarsolaroff.maxik.resources.format_size
import ru.solarsolaroff.maxik.resources.forward
import ru.solarsolaroff.maxik.resources.group
import ru.solarsolaroff.maxik.resources.group_add
import ru.solarsolaroff.maxik.resources.group_filled
import ru.solarsolaroff.maxik.resources.image_filled
import ru.solarsolaroff.maxik.resources.info
import ru.solarsolaroff.maxik.resources.keep_off
import ru.solarsolaroff.maxik.resources.keyboard_arrow_down
import ru.solarsolaroff.maxik.resources.keyboard_arrow_up
import ru.solarsolaroff.maxik.resources.keyboard_return
import ru.solarsolaroff.maxik.resources.light_mode
import ru.solarsolaroff.maxik.resources.link
import ru.solarsolaroff.maxik.resources.location_on
import ru.solarsolaroff.maxik.resources.lock
import ru.solarsolaroff.maxik.resources.logout
import ru.solarsolaroff.maxik.resources.mark_chat_read
import ru.solarsolaroff.maxik.resources.mark_chat_unread
import ru.solarsolaroff.maxik.resources.mic
import ru.solarsolaroff.maxik.resources.mic_off
import ru.solarsolaroff.maxik.resources.mood
import ru.solarsolaroff.maxik.resources.more_vert
import ru.solarsolaroff.maxik.resources.notifications
import ru.solarsolaroff.maxik.resources.notifications_off
import ru.solarsolaroff.maxik.resources.open_in_new
import ru.solarsolaroff.maxik.resources.palette_filled
import ru.solarsolaroff.maxik.resources.pause
import ru.solarsolaroff.maxik.resources.person_add
import ru.solarsolaroff.maxik.resources.person_filled
import ru.solarsolaroff.maxik.resources.photo_camera_filled
import ru.solarsolaroff.maxik.resources.play_arrow
import ru.solarsolaroff.maxik.resources.push_pin
import ru.solarsolaroff.maxik.resources.qr_code_scanner
import ru.solarsolaroff.maxik.resources.refresh
import ru.solarsolaroff.maxik.resources.reply
import ru.solarsolaroff.maxik.resources.schedule
import ru.solarsolaroff.maxik.resources.search
import ru.solarsolaroff.maxik.resources.send
import ru.solarsolaroff.maxik.resources.settings
import ru.solarsolaroff.maxik.resources.settings_filled
import ru.solarsolaroff.maxik.resources.share
import ru.solarsolaroff.maxik.resources.shield_filled
import ru.solarsolaroff.maxik.resources.smart_toy_filled
import ru.solarsolaroff.maxik.resources.verified_filled
import ru.solarsolaroff.maxik.resources.video_chat
import ru.solarsolaroff.maxik.resources.videocam
import ru.solarsolaroff.maxik.resources.videocam_off
import ru.solarsolaroff.maxik.resources.visibility
import ru.solarsolaroff.maxik.resources.visibility_off
import ru.solarsolaroff.maxik.resources.zoom_in
import org.jetbrains.compose.resources.painterResource

/**
 * Material Symbols (Rounded) icons, downloaded as SVGs under composeResources/drawable and
 * exposed as [Painter]s for use with `Icon(...)`. Each painter is monochrome, so
 * `Icon` tints it with the current content color (or an explicit `tint`).
 *
 * Replaces the Unicode/emoji glyphs we used to render via `Text(...)`, which
 * relied on the platform fallback font and looked inconsistent across Android
 * and desktop.
 */
object AppIcons {
    val Back: Painter @Composable get() = painterResource(Res.drawable.arrow_back)
    val More: Painter @Composable get() = painterResource(Res.drawable.more_vert)
    val Send: Painter @Composable get() = painterResource(Res.drawable.send)

    /** Re-send a message whose attachments failed to upload. */
    val Retry: Painter @Composable get() = painterResource(Res.drawable.refresh)
    val Close: Painter @Composable get() = painterResource(Res.drawable.close)
    val Edit: Painter @Composable get() = painterResource(Res.drawable.edit)
    val Play: Painter @Composable get() = painterResource(Res.drawable.play_arrow)

    /** Stop playing a voice message. */
    val Pause: Painter @Composable get() = painterResource(Res.drawable.pause)
    val Attach: Painter @Composable get() = painterResource(Res.drawable.attach_file)

    /** Record a voice message. */
    val Mic: Painter @Composable get() = painterResource(Res.drawable.mic)

    /** Record a round video message. */
    val VideoNote: Painter @Composable get() = painterResource(Res.drawable.video_chat)

    /** Open an already-downloaded file in another app. */
    val Open: Painter @Composable get() = painterResource(Res.drawable.open_in_new)
    val Search: Painter @Composable get() = painterResource(Res.drawable.search)

    // Message context-menu actions.
    val Reply: Painter @Composable get() = painterResource(Res.drawable.reply)
    val Copy: Painter @Composable get() = painterResource(Res.drawable.content_copy)
    val Forward: Painter @Composable get() = painterResource(Res.drawable.forward)
    val Delete: Painter @Composable get() = painterResource(Res.drawable.delete)

    // Expand/collapse the extra row of reactions.
    val Expand: Painter @Composable get() = painterResource(Res.drawable.expand_content)
    val Collapse: Painter @Composable get() = painterResource(Res.drawable.collapse_content)

    // Message delivery state: single check = delivered, double check = read.
    val Delivered: Painter @Composable get() = painterResource(Res.drawable.check)
    val Read: Painter @Composable get() = painterResource(Res.drawable.done_all)

    // Bottom navigation tabs.
    val Chats: Painter @Composable get() = painterResource(Res.drawable.chat)
    val Contacts: Painter @Composable get() = painterResource(Res.drawable.group)
    val Settings: Painter @Composable get() = painterResource(Res.drawable.settings)

    // Filled variants for the selected tab, per Material 3 navigation-bar guidance.
    val ChatsSelected: Painter @Composable get() = painterResource(Res.drawable.chat_filled)
    val ContactsSelected: Painter @Composable get() = painterResource(Res.drawable.group_filled)
    val SettingsSelected: Painter @Composable get() = painterResource(Res.drawable.settings_filled)

    /** Muted chat marker in the chat list. */
    val Muted: Painter @Composable get() = painterResource(Res.drawable.notifications_off)
    val Unmuted: Painter @Composable get() = painterResource(Res.drawable.notifications)
    val Pin: Painter @Composable get() = painterResource(Res.drawable.push_pin)

    // Settings rows (filled, drawn white on a colored tile).
    val QrScan: Painter @Composable get() = painterResource(Res.drawable.qr_code_scanner)
    val Lock: Painter @Composable get() = painterResource(Res.drawable.lock)
    val Clean: Painter @Composable get() = painterResource(Res.drawable.cleaning_services)
    val Info: Painter @Composable get() = painterResource(Res.drawable.info)
    val Logout: Painter @Composable get() = painterResource(Res.drawable.logout)
    val HideOnline: Painter @Composable get() = painterResource(Res.drawable.visibility_off)

    // Calls: chat-header buttons and in-call controls.
    // Jump-to-latest button in the chat.
    val ScrollDown: Painter @Composable get() = painterResource(Res.drawable.arrow_downward)
    val Call: Painter @Composable get() = painterResource(Res.drawable.call)
    val VideoCall: Painter @Composable get() = painterResource(Res.drawable.video_chat)
    val CallEnd: Painter @Composable get() = painterResource(Res.drawable.call_end)
    val MicOff: Painter @Composable get() = painterResource(Res.drawable.mic_off)
    val Video: Painter @Composable get() = painterResource(Res.drawable.videocam)
    val VideoOff: Painter @Composable get() = painterResource(Res.drawable.videocam_off)
    val SwitchCamera: Painter @Composable get() = painterResource(Res.drawable.cameraswitch)

    // Redesign additions.
    val Add: Painter @Composable get() = painterResource(Res.drawable.add)
    val PersonAdd: Painter @Composable get() = painterResource(Res.drawable.person_add)
    val GroupAdd: Painter @Composable get() = painterResource(Res.drawable.group_add)
    val Link: Painter @Composable get() = painterResource(Res.drawable.link)
    val Share: Painter @Composable get() = painterResource(Res.drawable.share)
    val ArrowDown: Painter @Composable get() = painterResource(Res.drawable.keyboard_arrow_down)
    val ArrowUp: Painter @Composable get() = painterResource(Res.drawable.keyboard_arrow_up)
    val Emoji: Painter @Composable get() = painterResource(Res.drawable.mood)
    val MarkRead: Painter @Composable get() = painterResource(Res.drawable.mark_chat_read)
    val MarkUnread: Painter @Composable get() = painterResource(Res.drawable.mark_chat_unread)
    val Location: Painter @Composable get() = painterResource(Res.drawable.location_on)
    val Poll: Painter @Composable get() = painterResource(Res.drawable.bar_chart)
    val Block: Painter @Composable get() = painterResource(Res.drawable.block)
    val Devices: Painter @Composable get() = painterResource(Res.drawable.devices_filled)
    val Palette: Painter @Composable get() = painterResource(Res.drawable.palette_filled)
    val Shield: Painter @Composable get() = painterResource(Res.drawable.shield_filled)
    val Channel: Painter @Composable get() = painterResource(Res.drawable.campaign_filled)
    val Person: Painter @Composable get() = painterResource(Res.drawable.person_filled)
    val Username: Painter @Composable get() = painterResource(Res.drawable.alternate_email)
    val Clock: Painter @Composable get() = painterResource(Res.drawable.schedule)
    val Unpin: Painter @Composable get() = painterResource(Res.drawable.keep_off)
    val Download: Painter @Composable get() = painterResource(Res.drawable.download)
    val DarkMode: Painter @Composable get() = painterResource(Res.drawable.dark_mode)
    val LightMode: Painter @Composable get() = painterResource(Res.drawable.light_mode)
    val AutoMode: Painter @Composable get() = painterResource(Res.drawable.brightness_auto)
    val ChevronRight: Painter @Composable get() = painterResource(Res.drawable.chevron_right)
    val Visibility: Painter @Composable get() = painterResource(Res.drawable.visibility)
    val Bookmark: Painter @Composable get() = painterResource(Res.drawable.bookmark_filled)
    val Image: Painter @Composable get() = painterResource(Res.drawable.image_filled)
    val Camera: Painter @Composable get() = painterResource(Res.drawable.photo_camera_filled)
    val Document: Painter @Composable get() = painterResource(Res.drawable.description_filled)
    val Folder: Painter @Composable get() = painterResource(Res.drawable.folder)
    val Storage: Painter @Composable get() = painterResource(Res.drawable.database)
    val FontSize: Painter @Composable get() = painterResource(Res.drawable.format_size)
    val Zoom: Painter @Composable get() = painterResource(Res.drawable.zoom_in)
    val Verified: Painter @Composable get() = painterResource(Res.drawable.verified_filled)
    val CheckCircle: Painter @Composable get() = painterResource(Res.drawable.check_circle_filled)
    val Enter: Painter @Composable get() = painterResource(Res.drawable.keyboard_return)
    val Heart: Painter @Composable get() = painterResource(Res.drawable.favorite_filled)
    val Bot: Painter @Composable get() = painterResource(Res.drawable.smart_toy_filled)
}
