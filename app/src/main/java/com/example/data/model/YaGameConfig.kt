package com.example.data.model

import android.net.Uri

data class YaGameConfig(
    val gamezopEnabled: Boolean = false,
    val gamezopUrl: String = "",
    val gamezopTitle: String = ""
) {
    fun normalized(): YaGameConfig {
        val rawUrl = gamezopUrl.trim().take(300)
        val safeUrl = if (isSafeHttpsUrl(rawUrl)) rawUrl else ""
        return copy(
            gamezopUrl = safeUrl,
            gamezopTitle = gamezopTitle.trim().take(80)
        )
    }

    val isGamezopVisible: Boolean
        get() = gamezopEnabled && isSafeHttpsUrl(gamezopUrl)

    companion object {
        fun isSafeHttpsUrl(raw: String): Boolean {
            if (raw.isBlank()) return false
            val parsed = runCatching { Uri.parse(raw.trim()) }.getOrNull() ?: return false
            return parsed.scheme.equals("https", ignoreCase = true) && !parsed.host.isNullOrBlank()
        }
    }
}
