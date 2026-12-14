package com.drdisagree.teledrive.desktop.ui

import com.drdisagree.teledrive.presentation.platform.TelegramLinkOpener
import java.awt.Desktop
import java.net.URI

/**
 * On Desktop, always present the scannable QR code directly (scanning from the phone's Telegram
 * app is faster and avoids spawning blocking `reg`/`xdg-mime` child processes on the UI thread).
 */
class DesktopTelegramLinkOpener : TelegramLinkOpener {

    override val canOpenTelegram: Boolean = false

    override fun open(link: String): Boolean = runCatching {
        Desktop.getDesktop().browse(URI(link))
        true
    }.getOrDefault(false)
}
