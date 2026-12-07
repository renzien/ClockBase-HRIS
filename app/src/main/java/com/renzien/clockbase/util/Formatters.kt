package com.renzien.clockbase.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(amount)}"
}

fun copyUriToCompressedJpeg(
    context: Context,
    uri: Uri,
    prefix: String = "receipt"
): File? = runCatching {
    val destFile = File(context.cacheDir, "${prefix}_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(destFile).use { output ->
            input.copyTo(output)
        }
    } ?: return null
    GeofenceHelper.compressAndOrientJpeg(destFile, maxDimension = 1280, quality = 82)
}.getOrNull()
