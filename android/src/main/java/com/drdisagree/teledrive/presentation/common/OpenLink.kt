package com.drdisagree.teledrive.presentation.common

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

fun openLink(context: Context, url: String) {
    val uri = runCatching { url.trim().toUri() }.getOrNull() ?: return
    val scheme = uri.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
}
