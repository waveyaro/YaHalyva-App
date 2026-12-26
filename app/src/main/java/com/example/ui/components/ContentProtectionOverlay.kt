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
 * Blocks screenshots and screen recording on real Android devices for regular users
 * via FLAG_SECURE, while allowing authenticated admins to capture freely.
 * Note: FLAG_SECURE prevents OS-level capture (including Clarity screen video replays);
 * rollback note 13-52 preserved if replays are ever preferred over capture blocking.
 */
@Composable
fun ContentProtectionFlagEffect(isAdminAuthenticated: Boolean) {
    val context = LocalContext.current
    DisposableEffect(context, isAdminAuthenticated) {
        val window = context.findActivity()?.window
        if (isAdminAuthenticated || isRunningOnEmulator()) {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose { }
    }
}

/**
 * Visible, non-interactive diagonal watermark overlay so even filming one smartphone
 * with another phone's camera or running OCR/AI always keeps yahalyva.pp.ua clearly stamped.
 */
@Composable
fun ContentProtectionWatermark(
    visible: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    watermarkText: String = "yahalyva.pp.ua • YaHalyava"
) {
    if (!visible) return

    val density = LocalDensity.current
    val textColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color(0xFF1A1C1E).copy(alpha = 0.14f)
    }
    val paint = remember(textColor, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor.toArgb()
            textSize = with(density) { 15.sp.toPx() }
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.05f
        }
    }
    val stepX = with(density) { 235.dp.toPx() }
    val stepY = with(density) { 125.dp.toPx() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas
            nativeCanvas.save()
            nativeCanvas.rotate(-26f, w / 2f, h / 2f)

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
