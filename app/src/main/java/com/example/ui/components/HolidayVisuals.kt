package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveHolidayState
import com.example.data.model.HolidayTheme
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.ChristmasCrimsonDark
import com.example.ui.theme.ChristmasCrimsonLight
import com.example.ui.theme.ChristmasPineDark
import com.example.ui.theme.ChristmasPineLight
import com.example.ui.theme.EasterLilacDark
import com.example.ui.theme.EasterLilacLight
import com.example.ui.theme.EasterMintLight
import com.example.ui.theme.HalloweenOrangeDark
import com.example.ui.theme.HalloweenOrangeLight
import com.example.ui.theme.HalloweenPurpleLight
import com.example.ui.theme.NewYearChampagneDark
import com.example.ui.theme.NewYearChampagneLight
import com.example.ui.theme.NewYearEmeraldDark
import com.example.ui.theme.NewYearEmeraldLight
import com.example.ui.theme.NicholasBlueDark
import com.example.ui.theme.NicholasBlueLight
import com.example.ui.theme.NicholasGoldDark
import com.example.ui.theme.NicholasGoldLight
import com.example.ui.theme.SnowParticleDark
import com.example.ui.theme.SnowParticleLight
import com.example.ui.theme.UkraineDayBlueDark
import com.example.ui.theme.UkraineDayBlueLight
import com.example.ui.theme.UkraineDayGoldDark
import com.example.ui.theme.UkraineDayGoldLight
import com.example.ui.theme.ValentineRoseDark
import com.example.ui.theme.ValentineRoseLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class ParticleSeed(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmp: Float,
    val phase: Float,
    val variant: Int
)

@Composable
fun HolidayVisualOverlay(
    holiday: HolidayTheme,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    if (holiday == HolidayTheme.NONE) return

    val particles = remember {
        List(26) { index ->
            val f = (index * 37 % 100) / 100f
            val yOff = (index * 53 % 100) / 100f
            val spd = 0.65f + ((index * 19) % 10) * 0.08f
            val rad = 2.4f + ((index * 13) % 5) * 0.9f
            val sway = 10f + ((index * 29) % 16)
            val phase = (index * 0.75f)
            ParticleSeed(
                xFraction = f,
                yOffset = yOff,
                speed = spd,
                radiusDp = rad,
                swayAmp = sway,
                phase = phase,
                variant = index % 4
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "holiday_particles")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fall_cycle"
    )
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle_cycle"
    )

    val snowColor = if (isDarkTheme) SnowParticleDark else SnowParticleLight

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("holiday_visual_overlay")
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        when (holiday) {
            HolidayTheme.ST_NICHOLAS -> {
                particles.forEach { p ->
                    val y = ((p.yOffset + progress * p.speed) % 1f) * h
                    val x = (p.xFraction * w + sin(progress * 2f * PI.toFloat() + p.phase) * p.swayAmp)
                        .coerceIn(0f, w)
                    val radiusPx = p.radiusDp.dp.toPx()
                    if (p.variant == 0) {
                        drawSparkleStar(
                            center = Offset(x, y),
                            radius = radiusPx * 1.45f,
                            color = (if (isDarkTheme) NicholasGoldDark else NicholasGoldLight).copy(alpha = 0.42f * twinkle)
                        )
                    } else {
                        drawCircle(
                            color = snowColor.copy(alpha = 0.28f),
                            radius = radiusPx,
                            center = Offset(x, y)
                        )
                    }
                }
            }

            HolidayTheme.CHRISTMAS -> {
                // Soft golden star glow in top-end sky
                drawSparkleStar(
                    center = Offset(w * 0.88f, h * 0.09f),
                    radius = 18.dp.toPx() * (0.85f + 0.15f * twinkle),
                    color = (if (isDarkTheme) NicholasGoldDark else NicholasGoldLight).copy(alpha = 0.38f * twinkle)
                )
                particles.forEach { p ->
                    val y = ((p.yOffset + progress * p.speed) % 1f) * h
                    val x = (p.xFraction * w + sin(progress * 2f * PI.toFloat() + p.phase) * p.swayAmp)
                        .coerceIn(0f, w)
                    val radiusPx = p.radiusDp.dp.toPx()
                    val color = when (p.variant) {
                        0 -> (if (isDarkTheme) ChristmasCrimsonDark else ChristmasCrimsonLight).copy(alpha = 0.28f)
                        1 -> (if (isDarkTheme) ChristmasPineDark else ChristmasPineLight).copy(alpha = 0.24f)
                        2 -> (if (isDarkTheme) NicholasGoldDark else NicholasGoldLight).copy(alpha = 0.32f * twinkle)
                        else -> snowColor.copy(alpha = 0.26f)
                    }
                    drawCircle(color = color, radius = radiusPx, center = Offset(x, y))
                }
            }

            HolidayTheme.NEW_YEAR -> {
                // Two gentle celebratory firework bursts at upper corners
                drawFireworkBurst(
                    center = Offset(w * 0.18f, h * 0.14f),
                    maxRadius = 46.dp.toPx(),
                    cycle = progress,
                    color = (if (isDarkTheme) NewYearChampagneDark else NewYearChampagneLight).copy(alpha = 0.30f)
                )
                drawFireworkBurst(
                    center = Offset(w * 0.82f, h * 0.18f),
                    maxRadius = 52.dp.toPx(),
                    cycle = (progress + 0.5f) % 1f,
                    color = (if (isDarkTheme) NewYearEmeraldDark else NewYearEmeraldLight).copy(alpha = 0.30f)
                )
                particles.forEach { p ->
                    val y = ((p.yOffset + progress * p.speed * 1.15f) % 1f) * h
                    val x = (p.xFraction * w + cos(progress * 2f * PI.toFloat() + p.phase) * p.swayAmp)
                        .coerceIn(0f, w)
                    val radiusPx = p.radiusDp.dp.toPx()
                    val color = when (p.variant) {
                        0 -> (if (isDarkTheme) NewYearChampagneDark else NewYearChampagneLight).copy(alpha = 0.34f)
                        1 -> (if (isDarkTheme) NewYearEmeraldDark else NewYearEmeraldLight).copy(alpha = 0.28f)
                        2 -> (if (isDarkTheme) AmberGoldDark else ChristmasCrimsonLight).copy(alpha = 0.26f)
                        else -> snowColor.copy(alpha = 0.26f)
                    }
                    if (p.variant == 0) {
                        drawSparkleStar(Offset(x, y), radiusPx * 1.3f, color)
                    } else {
                        drawCircle(color = color, radius = radiusPx, center = Offset(x, y))
                    }
                }
            }

            HolidayTheme.VALENTINE -> {
                val heartColor = if (isDarkTheme) ValentineRoseDark else ValentineRoseLight
                particles.forEach { p ->
                    // Float gently upward
                    val y = h - (((p.yOffset + progress * p.speed) % 1f) * h)
                    val x = (p.xFraction * w + sin(progress * 2f * PI.toFloat() + p.phase) * p.swayAmp)
                        .coerceIn(0f, w)
                    drawMiniHeart(
                        center = Offset(x, y),
                        sizePx = p.radiusDp.dp.toPx() * 2.1f,
                        color = heartColor.copy(alpha = 0.22f)
                    )
                }
            }

            HolidayTheme.EASTER -> {
                particles.forEach { p ->
                    val y = ((p.yOffset + progress * p.speed * 0.85f) % 1f) * h
                    val x = (p.xFraction * w + sin(progress * 2f * PI.toFloat() + p.phase) * p.swayAmp)
                        .coerceIn(0f, w)
                    val color = when (p.variant) {
                        0 -> (if (isDarkTheme) EasterLilacDark else EasterLilacLight).copy(alpha = 0.24f)
                        1 -> (if (isDarkTheme) AmberGoldDark else EasterMintLight).copy(alpha = 0.24f)
                        else -> (if (isDarkTheme) ValentineRoseDark else EasterLilacLight).copy(alpha = 0.20f)
                    }
                    drawCircle(color = color, radius = p.radiusDp.dp.toPx() * 1.15f, center = Offset(x, y))
                }
            }

            HolidayTheme.UKRAINE_DAY -> {
                particles.forEach { p ->
                    val y = ((p.yOffset + progress * p.speed * 0.85f) % 1f) * h
                    val x = (p.xFraction * w + sin(progress * 2f * PI.toFloat() + p.phase) * p.swayAmp)
                        .coerceIn(0f, w)
                    val color = if (p.variant % 2 == 0) {
                        (if (isDarkTheme) UkraineDayBlueDark else UkraineDayBlueLight).copy(alpha = 0.26f)
                    } else {
                        (if (isDarkTheme) UkraineDayGoldDark else UkraineDayGoldLight).copy(alpha = 0.30f * twinkle)
                    }
                    drawSparkleStar(Offset(x, y), p.radiusDp.dp.toPx() * 1.3f, color)
                }
            }

            HolidayTheme.HALLOWEEN -> {
                particles.forEach { p ->
                    val y = h - (((p.yOffset + progress * p.speed) % 1f) * h)
                    val x = (p.xFraction * w + cos(progress * 2f * PI.toFloat() + p.phase) * p.swayAmp)
                        .coerceIn(0f, w)
                    val color = if (p.variant % 2 == 0) {
                        (if (isDarkTheme) HalloweenOrangeDark else HalloweenOrangeLight).copy(alpha = 0.26f)
                    } else {
                        HalloweenPurpleLight.copy(alpha = 0.22f)
                    }
                    drawCircle(color = color, radius = p.radiusDp.dp.toPx(), center = Offset(x, y))
                }
            }

            HolidayTheme.NONE -> Unit
        }
    }
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color, style = Fill)
}

private fun DrawScope.drawFireworkBurst(
    center: Offset,
    maxRadius: Float,
    cycle: Float,
    color: Color
) {
    val r = (cycle % 0.5f) / 0.5f * maxRadius
    val alphaFactor = 1f - ((cycle % 0.5f) / 0.5f)
    val rays = 10
    for (i in 0 until rays) {
        val angle = (2f * PI.toFloat() * i) / rays
        val dotCenter = Offset(
            x = center.x + cos(angle) * r,
            y = center.y + sin(angle) * r
        )
        drawCircle(
            color = color.copy(alpha = color.alpha * alphaFactor),
            radius = 2.6.dp.toPx(),
            center = dotCenter
        )
    }
}

private fun DrawScope.drawMiniHeart(center: Offset, sizePx: Float, color: Color) {
    val half = sizePx * 0.5f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.85f)
        cubicTo(
            center.x - sizePx,
            center.y + half * 0.1f,
            center.x - half,
            center.y - half * 0.85f,
            center.x,
            center.y - half * 0.2f
        )
        cubicTo(
            center.x + half,
            center.y - half * 0.85f,
            center.x + sizePx,
            center.y + half * 0.1f,
            center.x,
            center.y + half * 0.85f
        )
        close()
    }
    drawPath(path = path, color = color, style = Fill)
}

@Composable
fun HolidayCelebrationBanner(
    holiday: ActiveHolidayState,
    language: PortalLanguage,
    isAutoMode: Boolean,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null
) {
    if (!holiday.isActive) return

    val gradientColors = when (holiday.styleTheme) {
        HolidayTheme.ST_NICHOLAS -> listOf(NicholasBlueLight, NicholasGoldLight)
        HolidayTheme.CHRISTMAS -> listOf(ChristmasCrimsonLight, ChristmasPineLight)
        HolidayTheme.NEW_YEAR -> listOf(NewYearEmeraldLight, NewYearChampagneLight)
        HolidayTheme.VALENTINE -> listOf(ValentineRoseLight, HalloweenOrangeLight)
        HolidayTheme.EASTER -> listOf(EasterLilacLight, EasterMintLight)
        HolidayTheme.UKRAINE_DAY -> listOf(UkraineDayBlueLight, UkraineDayGoldLight)
        HolidayTheme.HALLOWEEN -> listOf(HalloweenPurpleLight, HalloweenOrangeLight)
        HolidayTheme.NONE -> listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("holiday_celebration_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        CustomIconOrEmoji(
                            customIconUri = holiday.customIconUri,
                            fallbackEmoji = holiday.badgeEmoji,
                            contentDescription = holiday.title,
                            sizeDp = 30
                        )
                        Text(
                            text = holiday.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.padding(vertical = 1.dp)
                                )
                                Text(
                                    text = if (isAutoMode) {
                                        PortalText.tr(language, "Авто-свято", "Auto-Fest", "Auto Holiday", "חג אוטומטי", "Fête auto", "Авто-праздник")
                                    } else {
                                        PortalText.tr(language, "Обрано адміном", "Admin-Modus", "Admin Theme", "מצב מנהל", "Mode admin", "Выбор админа")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (onDismiss != null) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("holiday_banner_dismiss")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = PortalText.tr(
                                    language,
                                    uk = "Приховати святковий банер",
                                    de = "Festbanner ausblenden",
                                    en = "Hide holiday banner",
                                    he = "הסתר באנר חג",
                                    fr = "Masquer la bannière festive",
                                    ru = "Скрыть праздничный баннер"
                                ),
                                tint = Color.White
                            )
                        }
                    }
                }

                if (holiday.greeting.isNotBlank()) {
                    Text(
                        text = holiday.greeting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                }
            }
        }
    }
}
