package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Paint
import android.graphics.Typeface
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun isRunningOnEmulator(): Boolean {
    val fingerprint = android.os.Build.FINGERPRINT.lowercase()
    val model = android.os.Build.MODEL.lowercase()
    val brand = android.os.Build.BRAND.lowercase()
    val device = android.os.Build.DEVICE.lowercase()
    val product = android.os.Build.PRODUCT.lowercase()
    val hardware = android.os.Build.HARDWARE.lowercase()
    return fingerprint.startsWith("generic") ||
        fingerprint.contains("emulator") ||
        model.contains("google_sdk") ||
        model.contains("emulator") ||
        model.contains("android sdk built for") ||
        product.contains("sdk_gphone") ||
        product.contains("cf_") ||
        product.contains("emulator") ||
        product.contains("simulator") ||
        hardware.contains("goldfish") ||
        hardware.contains("ranchu") ||
        hardware.contains("cutf") ||
        fingerprint.contains("cutf") ||
        fingerprint.contains("vsoc") ||
        (brand.startsWith("generic") && device.startsWith("generic"))
}

/**
 * Blocks OS-level screenshots, screen recording, and capture apps via FLAG_SECURE
 * for regular users on real phones, automatically unlocking for authenticated Admins
 * and skipping the window flag on emulators so the streaming preview remains visible.
 */
@Composable
fun ContentProtectionFlagEffect(isAdminAuthenticated: Boolean) {
    val context = LocalContext.current
    val shouldProtect = remember(isAdminAuthenticated) {
        !isAdminAuthenticated && !isRunningOnEmulator()
    }
    DisposableEffect(context, shouldProtect) {
        val window = context.findActivity()?.window
        if (window != null) {
            if (shouldProtect) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
        onDispose { }
    }
}

/**
 * Subtle, non-interactive diagonal watermark overlay so even photos taken with
 * another camera or processed by AI OCR keep the yahalyva.pp.ua attribution.
 */
@Composable
fun ContentProtectionWatermark(
    visible: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    watermarkText: String = "yahalyva.pp.ua"
) {
    if (!visible) return

    val density = LocalDensity.current
    val textColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.055f)
    } else {
        Color(0xFF1A1C1E).copy(alpha = 0.048f)
    }
    val paint = remember(textColor, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor.toArgb()
            textSize = with(density) { 14.sp.toPx() }
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.06f
        }
    }
    val stepX = with(density) { 210.dp.toPx() }
    val stepY = with(density) { 150.dp.toPx() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas
            nativeCanvas.save()
            nativeCanvas.rotate(-24f, w / 2f, h / 2f)

            val pad = maxOf(w, h)
            var row = 0
            var y = -pad * 0.5f
            while (y < h + pad * 0.6f) {
                val xOffset = if (row % 2 == 0) 0f else stepX * 0.5f
                var x = -pad * 0.5f + xOffset
                while (x < w + pad * 0.6f) {
                    nativeCanvas.drawText(watermarkText, x, y, paint)
                    x += stepX
                }
                y += stepY
                row += 1
            }

            nativeCanvas.restore()
        }
    }
}
