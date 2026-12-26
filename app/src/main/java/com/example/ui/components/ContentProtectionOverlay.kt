package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Paint
import android.graphics.Typeface
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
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
 * Crisp transparent YaHalyava raccoon badge stamped on deal images & hero banners
 * (bottom-left by default) so shared visuals always preserve clean brand attribution.
 */
@Composable
fun YaHalyavaLogoWatermarkStamp(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 52.dp,
    alpha: Float = 0.92f,
    @androidx.annotation.DrawableRes logoResId: Int = com.example.R.drawable.yahalyava_badge_wm
) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(id = logoResId),
        contentDescription = null,
        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        alpha = alpha,
        modifier = modifier.size(size)
    )
}

/**
 * Balanced, non-interactive diagonal watermark overlay combining slightly brighter
 * yahalyva.pp.ua text with faint transparent raccoon logo emblems so captures and
 * phone-to-phone videos keep clear attribution without interfering with main text.
 */
@Composable
fun ContentProtectionWatermark(
    visible: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    watermarkText: String = "yahalyva.pp.ua • YaHalyava"
) {
    if (!visible) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val textColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.11f)
    } else {
        Color(0xFF1A1C1E).copy(alpha = 0.095f)
    }
    val paint = remember(textColor, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor.toArgb()
            textSize = with(density) { 14.5.sp.toPx() }
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.05f
        }
    }
    val badgeSizePx = with(density) { 64.dp.toPx() }.toInt().coerceAtLeast(32)
    val badgeBitmap = remember(context, badgeSizePx) {
        runCatching {
            val raw = android.graphics.BitmapFactory.decodeResource(
                context.resources,
                com.example.R.drawable.yahalyava_badge_wm
            )
            if (raw != null) {
                val scaled = android.graphics.Bitmap.createScaledBitmap(raw, badgeSizePx, badgeSizePx, true)
                if (scaled !== raw) raw.recycle()
                scaled
            } else null
        }.getOrNull()
    }
    val badgePaint = remember(isDarkTheme) {
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = if (isDarkTheme) 22 else 18 // ~7–8.5% subtle emblem alpha
        }
    }
    val stepX = with(density) { 240.dp.toPx() }
    val stepY = with(density) { 140.dp.toPx() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas
            nativeCanvas.save()
            nativeCanvas.rotate(-25f, w / 2f, h / 2f)

            val pad = maxOf(w, h)
            var row = 0
            var y = -pad * 0.5f
            while (y < h + pad * 0.6f) {
                val xOffset = if (row % 2 == 0) 0f else stepX * 0.5f
                var x = -pad * 0.5f + xOffset
                var col = 0
                while (x < w + pad * 0.6f) {
                    nativeCanvas.drawText(watermarkText, x, y, paint)
                    if (badgeBitmap != null && (row + col) % 2 == 0) {
                        nativeCanvas.drawBitmap(
                            badgeBitmap,
                            x + stepX * 0.25f,
                            y + stepY * 0.18f,
                            badgePaint
                        )
                    }
                    x += stepX
                    col += 1
                }
                y += stepY
                row += 1
            }

            nativeCanvas.restore()
        }
    }
}
