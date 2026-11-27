package com.lifeos.app.core.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

fun normalizeUrl(url: String): String {
    val trimmed = url.trim()
    if (trimmed.isEmpty()) return trimmed
    return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        trimmed
    } else {
        "https://$trimmed"
    }
}

fun openUrl(context: Context, url: String) {
    if (url.isBlank()) return
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizeUrl(url)))
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
    }
}
