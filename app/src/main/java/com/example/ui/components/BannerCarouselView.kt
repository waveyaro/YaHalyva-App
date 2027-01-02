package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.firebase.BannerCarouselRepository
import com.example.firebase.BannerConfig
import com.example.firebase.BannerSlide
import com.example.firebase.SupportConfigRepository
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import kotlinx.coroutines.delay

private val CarNavy = Color(0xFF0E2036)
private val CarMidNavy = Color(0xFF163150)
private val CarPayPalBlue = Color(0xFF0070BA)

private fun openCarouselUrl(context: Context, raw: String) {
    val safe = BannerCarouselRepository.safeHttpsOrMailtoUrl(raw)
    if (safe.isBlank()) return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
    }
}

@Composable
fun BannerCarouselHeroCard(
    bannerConfig: BannerConfig,
    supportEnabled: Boolean,
    pauseExternal: Boolean = false,
    onOpenYaTech: () -> Unit,
    onOpenYaGame: () -> Unit,
    onOpenHumanitarianAid: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenStudio: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val slides = remember(bannerConfig.slidesJson) {
        BannerCarouselRepository.parseSlides(bannerConfig.slidesJson)
            .filter { it.enabled && it.showInHero }
    }
    if (slides.isEmpty()) return

    var currentIndex by remember { mutableIntStateOf(0) }
    var userPaused by remember { mutableStateOf(false) }
    var jokeIdx by remember { mutableIntStateOf(0) }
    val safeIdx = currentIndex % slides.size

    LaunchedEffect(bannerConfig.autoPlay, bannerConfig.rotationSeconds, slides.size, userPaused, pauseExternal) {
        if (bannerConfig.autoPlay && slides.size > 1 && !userPaused && !pauseExternal) {
            while (true) {
                delay(bannerConfig.rotationSeconds.coerceIn(3, 60) * 1000L)
                currentIndex = (currentIndex + 1) % slides.size
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_banner_carousel"),
        shape = RoundedCornerShape(18.dp),
        color = CarNavy,
        border = BorderStroke(1.5.dp, CoralPrimary.copy(alpha = 0.45f)),
        shadowElevation = 4.dp
    ) {
        Column {
            CarouselStageBox(
                slides = slides,
                currentIndex = safeIdx,
                supportEnabled = supportEnabled,
                onPrev = { currentIndex = (safeIdx - 1 + slides.size) % slides.size },
                onNext = { currentIndex = (safeIdx + 1) % slides.size },
                onOpenYaTech = onOpenYaTech,
                onOpenYaGame = onOpenYaGame,
                onOpenHumanitarianAid = onOpenHumanitarianAid,
                onOpenSupport = onOpenSupport,
                onOpenStudio = onOpenStudio,
                onJoke = {
                    val jokes = SupportConfigRepository.RACCOON_JOKES
                    onShowMessage(jokes[jokeIdx % jokes.size])
                    jokeIdx++
                },
                onOpenUrl = { url -> openCarouselUrl(context, url) }
            )

            if (slides.size > 1) {
                CarouselControlsBar(
                    slideCount = slides.size,
                    activeIndex = safeIdx,
                    paused = userPaused,
                    onSelectSlide = { currentIndex = it },
                    onTogglePause = { userPaused = !userPaused }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CarNavy, CarMidNavy, CarNavy)))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CarouselQuickPill("YaTech", Icons.Rounded.Bolt, CoralPrimary, "hero_pill_yatech", onOpenYaTech)
                CarouselQuickPill("YaGame", Icons.Rounded.SportsEsports, AmberGold, "hero_pill_yagame", onOpenYaGame)
                if (supportEnabled) {
                    CarouselQuickPill(
                        label = "Підтримати",
                        icon = Icons.Rounded.Favorite,
                        accent = CarPayPalBlue,
                        tag = "hero_pill_support",
                        onClick = onOpenSupport,
                        filled = true
                    )
                }
                CarouselQuickPill("YaDopoboga", Icons.Rounded.VolunteerActivism, EmeraldSecondary, "hero_pill_aid", onOpenHumanitarianAid)
                CarouselQuickPill(
                    label = "YarPrint",
                    icon = Icons.Rounded.Print,
                    accent = Color(0xFFFFB74D),
                    tag = "hero_pill_yarprint",
                    onClick = { openCarouselUrl(context, "https://yarprint.pp.ua") }
                )
                CarouselQuickPill("Yarovoy Studio", Icons.Rounded.Movie, Color(0xFF90CAF9), "hero_pill_studio", onOpenStudio)
            }
        }
    }
}

@Composable
fun BannerCarouselFeedCard(
    bannerConfig: BannerConfig,
    supportEnabled: Boolean,
    pauseExternal: Boolean = false,
    onOpenYaTech: () -> Unit,
    onOpenYaGame: () -> Unit,
    onOpenHumanitarianAid: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenStudio: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val slides = remember(bannerConfig.slidesJson) {
        BannerCarouselRepository.parseSlides(bannerConfig.slidesJson)
            .filter { it.enabled && it.showInFeed }
    }
    if (slides.isEmpty()) return

    var currentIndex by remember { mutableIntStateOf(if (slides.size > 1) 1 else 0) }
    var userPaused by remember { mutableStateOf(false) }
    var jokeIdx by remember { mutableIntStateOf(0) }
    val safeIdx = currentIndex % slides.size

    LaunchedEffect(bannerConfig.autoPlay, bannerConfig.rotationSeconds, slides.size, userPaused, pauseExternal) {
        if (bannerConfig.autoPlay && slides.size > 1 && !userPaused && !pauseExternal) {
            while (true) {
                delay(bannerConfig.rotationSeconds.coerceIn(3, 60) * 1000L + 700L)
                currentIndex = (currentIndex + 1) % slides.size
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feed_banner_carousel"),
        shape = RoundedCornerShape(16.dp),
        color = CarNavy,
        border = BorderStroke(1.5.dp, CarPayPalBlue.copy(alpha = 0.4f)),
        shadowElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CarNavy, CarMidNavy)))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ПРОМО ПРОЄКТУ • YaHalyava",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberGold
                )
                Text(
                    text = if (bannerConfig.adGuardEnabled) "Окремо від реклами" else "Карусель",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFF7E8).copy(alpha = 0.8f)
                )
            }

            CarouselStageBox(
                slides = slides,
                currentIndex = safeIdx,
                supportEnabled = supportEnabled,
                onPrev = { currentIndex = (safeIdx - 1 + slides.size) % slides.size },
                onNext = { currentIndex = (safeIdx + 1) % slides.size },
                onOpenYaTech = onOpenYaTech,
                onOpenYaGame = onOpenYaGame,
                onOpenHumanitarianAid = onOpenHumanitarianAid,
                onOpenSupport = onOpenSupport,
                onOpenStudio = onOpenStudio,
                onJoke = {
                    val jokes = SupportConfigRepository.RACCOON_JOKES
                    onShowMessage(jokes[jokeIdx % jokes.size])
                    jokeIdx++
                },
                onOpenUrl = { url -> openCarouselUrl(context, url) }
            )

            if (slides.size > 1) {
                CarouselControlsBar(
                    slideCount = slides.size,
                    activeIndex = safeIdx,
                    paused = userPaused,
                    onSelectSlide = { currentIndex = it },
                    onTogglePause = { userPaused = !userPaused }
                )
            }
        }
    }
}

@Composable
private fun CarouselStageBox(
    slides: List<BannerSlide>,
    currentIndex: Int,
    supportEnabled: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenYaTech: () -> Unit,
    onOpenYaGame: () -> Unit,
    onOpenHumanitarianAid: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenStudio: () -> Unit,
    onJoke: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(CarNavy)
    ) {
        val w = maxWidth
        val h = maxHeight
        val slide = slides[currentIndex]

        Crossfade(
            targetState = slide,
            animationSpec = tween(durationMillis = 360),
            label = "banner_slide_crossfade"
        ) { activeSlide ->
            Box(modifier = Modifier.fillMaxSize()) {
                val drawableRes = BannerCarouselRepository.BUILTIN_DRAWABLES[activeSlide.imageKey]
                if (activeSlide.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = activeSlide.imageUrl,
                        contentDescription = activeSlide.title,
                        placeholder = painterResource(drawableRes ?: R.drawable.yh_hero_banner),
                        error = painterResource(drawableRes ?: R.drawable.yh_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(drawableRes ?: R.drawable.yh_hero_banner),
                        contentDescription = activeSlide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (activeSlide.actionType == "HOTSPOTS") {
                    SlideHotspot(w * 0.01f, h * 0.02f, w * 0.24f, h * 0.35f, CircleShape, "YaTech", "car_hs_yatech", onOpenYaTech)
                    SlideHotspot(w * 0.01f, h * 0.38f, w * 0.23f, h * 0.38f, CircleShape, "YaGame", "car_hs_yagame", onOpenYaGame)
                    if (supportEnabled) {
                        SlideHotspot(w * 0.01f, h * 0.77f, w * 0.23f, h * 0.22f, RoundedCornerShape(14.dp), "Підтримати проєкт", "car_hs_paypal", onOpenSupport)
                    }
                    SlideHotspot(w * 0.26f, h * 0.10f, w * 0.48f, h * 0.86f, RoundedCornerShape(28.dp), "Жарт від єнота", "car_hs_joke", onJoke)
                    SlideHotspot(w * 0.76f, h * 0.02f, w * 0.23f, h * 0.36f, CircleShape, "YaDopoboga", "car_hs_aid", onOpenHumanitarianAid)
                    SlideHotspot(w * 0.76f, h * 0.39f, w * 0.23f, h * 0.34f, CircleShape, "YarPrint", "car_hs_yarprint") { onOpenUrl("https://yarprint.pp.ua") }
                    SlideHotspot(w * 0.76f, h * 0.74f, w * 0.23f, h * 0.25f, CircleShape, "Yarovoy Studio", "car_hs_studio", onOpenStudio)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics { contentDescription = activeSlide.title }
                            .clickable(role = Role.Button) {
                                when (activeSlide.actionType) {
                                    "YATECH" -> onOpenYaTech()
                                    "YAGAME" -> onOpenYaGame()
                                    "AID" -> onOpenHumanitarianAid()
                                    "JOKE" -> onJoke()
                                    "URL" -> if (activeSlide.targetUrl.isNotBlank()) onOpenUrl(activeSlide.targetUrl) else onOpenSupport()
                                    else -> if (supportEnabled) onOpenSupport() else onJoke()
                                }
                            }
                            .testTag("car_slide_cover_${activeSlide.id}")
                    )
                }
            }
        }

        if (slides.size > 1) {
            IconButton(
                onClick = onPrev,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .minimumInteractiveComponentSize()
                    .padding(start = 4.dp)
                    .testTag("car_prev_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CarNavy.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Попередній слайд", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .minimumInteractiveComponentSize()
                    .padding(end = 4.dp)
                    .testTag("car_next_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CarNavy.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Наступний слайд", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
private fun CarouselControlsBar(
    slideCount: Int,
    activeIndex: Int,
    paused: Boolean,
    onSelectSlide: (Int) -> Unit,
    onTogglePause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0B1A2C))
            .padding(horizontal = 10.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slideCount) { i ->
                val active = i == activeIndex
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Button) { onSelectSlide(i) }
                        .semantics { contentDescription = "Слайд ${i + 1}" }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 22.dp else 8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) AmberGold else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.White.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(999.dp))
                .clickable(role = Role.Button, onClick = onTogglePause)
                .testTag("car_pause_toggle")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (paused) "Відновити автозміну" else "Пауза",
                    tint = Color(0xFFFFF7E8),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (paused) "Пуск" else "Пауза",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFF7E8)
                )
            }
        }
    }
}

@Composable
private fun SlideHotspot(
    left: Dp,
    top: Dp,
    width: Dp,
    height: Dp,
    shape: Shape,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = left, y = top)
            .size(width = width, height = height)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(tag)
    )
}

@Composable
private fun CarouselQuickPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    filled: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (filled) CarPayPalBlue else Color.White.copy(alpha = 0.1f),
        border = BorderStroke(
            1.dp,
            if (filled) Color.White.copy(alpha = 0.45f) else accent.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (filled) Color.White else accent, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFFF7E8), maxLines = 1)
        }
    }
}
