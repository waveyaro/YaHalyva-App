package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageUrlUtils {
    private val GOOGLE_DRIVE_FILE_REGEX =
        Regex("""^https?://drive\.google\.com/file/d/([a-zA-Z0-9_-]+)""", RegexOption.IGNORE_CASE)
    private val GOOGLE_DRIVE_ID_QUERY_REGEX =
        Regex("""[?&]id=([a-zA-Z0-9_-]+)""")
    private val DOMAIN_WITHOUT_SCHEME_REGEX =
        Regex("""^[a-zA-Z0-9-]+(\.[a-zA-Z0-9-]+)+([/?#].*)?$""")

    fun isSafeRasterDataUrl(raw: String): Boolean {
        val lower = raw.trim().lowercase()
        return lower.startsWith("data:image/jpeg;base64,") ||
            lower.startsWith("data:image/jpg;base64,") ||
            lower.startsWith("data:image/png;base64,") ||
            lower.startsWith("data:image/webp;base64,") ||
            lower.startsWith("data:image/gif;base64,")
    }

    fun normalizeCloudImageUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        val lower = trimmed.lowercase()
        if (lower.startsWith("drawable:") || lower.startsWith("file://") || lower.startsWith("content://")) {
            return trimmed
        }
        if (lower.startsWith("data:")) {
            return if (isSafeRasterDataUrl(trimmed)) trimmed else ""
        }
        val withScheme = when {
            lower.startsWith("http://promoter.in.ua") || lower.startsWith("http://www.promoter.in.ua") ->
                "https://" + trimmed.removePrefix("http://")
            lower.startsWith("https://") || lower.startsWith("http://") -> trimmed
            DOMAIN_WITHOUT_SCHEME_REGEX.matches(trimmed) -> "https://$trimmed"
            else -> return trimmed
        }

        // Google Drive share links -> direct thumbnail endpoint usable in both Android and browsers
        val driveFileMatch = GOOGLE_DRIVE_FILE_REGEX.find(withScheme)
        if (driveFileMatch != null) {
            val id = driveFileMatch.groupValues[1]
            return "https://drive.google.com/thumbnail?id=$id&sz=w1000"
        }
        if (withScheme.startsWith("https://drive.google.com/open", ignoreCase = true) ||
            withScheme.startsWith("http://drive.google.com/open", ignoreCase = true) ||
            withScheme.startsWith("https://drive.google.com/uc", ignoreCase = true) ||
            withScheme.startsWith("http://drive.google.com/uc", ignoreCase = true)
        ) {
            val idMatch = GOOGLE_DRIVE_ID_QUERY_REGEX.find(withScheme)
            if (idMatch != null) {
                return "https://drive.google.com/thumbnail?id=${idMatch.groupValues[1]}&sz=w1000"
            }
        }

        // Dropbox share links -> direct raw stream
        if (withScheme.contains("dropbox.com/", ignoreCase = true)) {
            return when {
                withScheme.contains("dl=0", ignoreCase = true) ->
                    withScheme.replace(Regex("""dl=0""", RegexOption.IGNORE_CASE), "raw=1")
                withScheme.contains("raw=1", ignoreCase = true) ||
                    withScheme.contains("dl=1", ignoreCase = true) -> withScheme
                withScheme.contains("?") -> "$withScheme&raw=1"
                else -> "$withScheme?raw=1"
            }
        }

        return withScheme
    }

    suspend fun encodeLocalImageAsDataUrl(
        context: Context,
        uriString: String,
        maxSide: Int = 640,
        quality: Int = 70,
        maxChars: Int = 180_000
    ): String? = withContext(Dispatchers.IO) {
        val trimmed = uriString.trim()
        if (!trimmed.startsWith("file://", ignoreCase = true) &&
            !trimmed.startsWith("content://", ignoreCase = true)
        ) {
            return@withContext null
        }
        runCatching {
            val rawBytes = if (trimmed.startsWith("file://", ignoreCase = true)) {
                val path = Uri.parse(trimmed).path ?: return@runCatching null
                val file = File(path)
                if (!file.exists()) return@runCatching null
                file.readBytes()
            } else {
                context.contentResolver.openInputStream(Uri.parse(trimmed))?.use { it.readBytes() }
                    ?: return@runCatching null
            }
            val original = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                ?: return@runCatching null
            try {
                val attempts = listOf(maxSide to quality, 480 to 60, 360 to 52)
                for ((limit, q) in attempts) {
                    val largest = maxOf(original.width, original.height)
                    val scaled = if (largest > limit) {
                        val scale = limit.toFloat() / largest.toFloat()
                        Bitmap.createScaledBitmap(
                            original,
                            (original.width * scale).toInt().coerceAtLeast(1),
                            (original.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                    } else {
                        original
                    }
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, q, out)
                    if (scaled !== original) scaled.recycle()
                    val dataUrl = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    if (dataUrl.length <= maxChars) return@runCatching dataUrl
                }
                null
            } finally {
                original.recycle()
            }
        }.getOrNull()
    }
}
