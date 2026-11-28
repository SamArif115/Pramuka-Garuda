package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max

object PhotoEncodingHelper {
    private const val MAX_DIMENSION = 240
    private const val JPEG_QUALITY = 70

    fun uriToCompressedBase64(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val original = BitmapFactory.decodeStream(inputStream) ?: return null
                val scale = MAX_DIMENSION.toFloat() / max(original.width, original.height).toFloat()
                val targetWidth = if (scale < 1f) (original.width * scale).toInt().coerceAtLeast(1) else original.width
                val targetHeight = if (scale < 1f) (original.height * scale).toInt().coerceAtLeast(1) else original.height
                val resized = if (targetWidth != original.width || targetHeight != original.height) {
                    Bitmap.createScaledBitmap(original, targetWidth, targetHeight, true)
                } else {
                    original
                }
                val outputStream = ByteArrayOutputStream()
                resized.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
                if (resized !== original) {
                    resized.recycle()
                }
                original.recycle()
                Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            }
        }.getOrNull()
    }

    fun base64ToImageBitmap(base64: String?): ImageBitmap? {
        if (base64.isNullOrBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}
