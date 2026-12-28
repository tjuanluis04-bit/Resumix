package com.resumix.app.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent

fun Context.copiarAlPortapapeles(etiqueta: String, texto: String) {
    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(etiqueta, texto))
}

fun Context.leerPortapapeles(): String? {
    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).coerceToText(this)?.toString()
}

fun Context.compartirTexto(titulo: String, texto: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    startActivity(Intent.createChooser(intent, titulo))
}
