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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.firebase.BannerCarouselRepository
import com.example.firebase.BannerConfig
import com.example.firebase.BannerSlide
import com.example.firebase.SupportConfigRepository
import com.example.ui.PortalText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import kotlinx.coroutines.delay

private val CarPayPalBlue = Color(0xFF0070BA)
private val CarSkyBlue = Color(0xFF2196F3)
private val CarPrintOrange = Color(0xFFF57C00)
private val CarStudioViolet = Color(0xFF5C6BC0)

private data class EcoQuickTileData(
    val label: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val tag: String,
    val isHighlighted: Boolean = false,
    val onClick: () -> Unit
)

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
    modifier: Modifier = Modifier,
    language: PortalLanguage = PortalLanguage.UK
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

    val supportLabel = PortalText.tr(
        language, uk = "Підтримати", ru = "Поддержать", en = "Support",
        de = "Helfen", fr = "Soutenir", he = "תמיכה"
    )
    val aidLabel = PortalText.tr(
        language, uk = "Допомога", ru = "Помощь", en = "Aid",
        de = "Hilfe", fr = "Aide", he = "סיוע"
    )

    val tiles = buildList {
        add(EcoQuickTileData("YaTech", Icons.Rounded.Bolt, CoralPrimary, Color(0xFFFF8A65), "hero_pill_yatech", onClick = onOpenYaTech))
        add(EcoQuickTileData("YaGame", Icons.Rounded.SportsEsports, Color(0xFFFFA000), AmberGold, "hero_pill_yagame", onClick = onOpenYaGame))
        if (supportEnabled) {
            add(EcoQuickTileData(supportLabel, Icons.Rounded.Favorite, CarPayPalBlue, CarSkyBlue, "hero_pill_support", isHighlighted = true, onClick = onOpenSupport))
        }
        add(EcoQuickTileData(aidLabel, Icons.Rounded.VolunteerActivism, EmeraldSecondary, Color(0xFF26A69A), "hero_pill_aid", onClick = onOpenHumanitarianAid))
        add(EcoQuickTileData("YarPrint", Icons.Rounded.Print, CarPrintOrange, Color(0xFFFFB74D), "hero_pill_yarprint", onClick = { openCarouselUrl(context, "https://yarprint.pp.ua") }))
        add(EcoQuickTileData("Studio", Icons.Rounded.Movie, CarStudioViolet, Color(0xFF64B5F6), "hero_pill_studio", onClick = onOpenStudio))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_banner_carousel"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 3.dp
    ) {
        Column {
            CarouselStageBox(
                slides = slides,
                currentIndex = safeIdx,
                supportEnabled = supportEnabled,
                language = language,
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
                    language = language,
                    onSelectSlide = { currentIndex = it },
                    onTogglePause = { userPaused = !userPaused }
                )
            }

            // Responsive tactile ecosystem button grid (no horizontal clipping on phones)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                            )
                        )
                    )
                    .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 10.dp)
            ) {
                val columns = if (maxWidth >= 560.dp) tiles.size.coerceAtMost(6) else 3
                val rows = tiles.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { tile ->
                                EcoQuickTileButton(
                                    tile = tile,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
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
    modifier: Modifier = Modifier,
    language: PortalLanguage = PortalLanguage.UK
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

    val promoTag = PortalText.tr(
        language, uk = "ПРОМО ПРОЄКТУ • YaHalyava", ru = "ПРОМО ПРОЕКТА • YaHalyava",
        en = "PROJECT PROMO • YaHalyava", de = "PROJEKT-PROMO • YaHalyava",
        fr = "PROMO PROJET • YaHalyava", he = "פרומו • YaHalyava"
    )
    val separateNote = if (bannerConfig.adGuardEnabled) {
        PortalText.tr(
            language, uk = "Окремо від реклами", ru = "Отдельно от рекламы",
            en = "Separate from ads", de = "Getrennt von Werbung",
            fr = "Séparé des pubs", he = "נפרד מפרסומות"
        )
    } else {
        PortalText.tr(
            language, uk = "Карусель", ru = "Карусель", en = "Carousel",
            de = "Karussell", fr = "Carrousel", he = "קרוסלה"
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feed_banner_carousel"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CarPayPalBlue.copy(alpha = 0.25f)),
        shadowElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = promoTag,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CarPayPalBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = separateNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            CarouselStageBox(
                slides = slides,
                currentIndex = safeIdx,
                supportEnabled = supportEnabled,
                language = language,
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
                    language = language,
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
    language: PortalLanguage,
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
    val prevCd = PortalText.tr(language, uk = "Попередній слайд", ru = "Предыдущий слайд", en = "Previous slide", de = "Vorherige Folie", fr = "Diapositive précédente", he = "שקופית קודמת")
    val nextCd = PortalText.tr(language, uk = "Наступний слайд", ru = "Следующий слайд", en = "Next slide", de = "Nächste Folie", fr = "Diapositive suivante", he = "שקופית הבאה")

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(MaterialTheme.colorScheme.surfaceVariant)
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
                        model = com.example.firebase.MediaConfigRepository.optimizeImageUrl(activeSlide.imageUrl),
                        contentDescription = activeSlide.title,
                        placeholder = painterResource(drawableRes ?: R.drawable.yh_banner_deals_3d),
                        error = painterResource(drawableRes ?: R.drawable.yh_banner_deals_3d),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(drawableRes ?: R.drawable.yh_banner_deals_3d),
                        contentDescription = activeSlide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (activeSlide.actionType == "HOTSPOTS") {
                    SlideHotspot(w * 0.01f, h * 0.02f, w * 0.24f, h * 0.35f, CircleShape, "YaTech", "car_hs_yatech", onOpenYaTech)
                    SlideHotspot(w * 0.01f, h * 0.38f, w * 0.23f, h * 0.38f, CircleShape, "YaGame", "car_hs_yagame", onOpenYaGame)
                    if (supportEnabled) {
                        SlideHotspot(w * 0.01f, h * 0.77f, w * 0.23f, h * 0.22f, RoundedCornerShape(14.dp), "Support", "car_hs_paypal", onOpenSupport)
                    }
                    SlideHotspot(w * 0.26f, h * 0.10f, w * 0.48f, h * 0.86f, RoundedCornerShape(28.dp), "Joke", "car_hs_joke", onJoke)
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
                    .testTag("car_prev_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.86f),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.08f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = prevCd,
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .minimumInteractiveComponentSize()
                    .testTag("car_next_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.86f),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.08f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = nextCd,
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
    language: PortalLanguage,
    onSelectSlide: (Int) -> Unit,
    onTogglePause: () -> Unit
) {
    val playText = PortalText.tr(language, uk = "Пуск", ru = "Пуск", en = "Play", de = "Start", fr = "Lire", he = "הפעל")
    val pauseText = PortalText.tr(language, uk = "Пауза", ru = "Пауза", en = "Pause", de = "Pause", fr = "Pause", he = "השהה")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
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
                        .semantics { contentDescription = "Slide ${i + 1}" }
                        .padding(horizontal = 3.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (active) 22.dp else 7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (active) CoralPrimary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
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
                    contentDescription = if (paused) playText else pauseText,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (paused) playText else pauseText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EcoQuickTileButton(
    tile: EcoQuickTileData,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (tile.isHighlighted) {
        Brush.linearGradient(listOf(tile.startColor, tile.endColor))
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (tile.isHighlighted) Color.Transparent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (tile.isHighlighted) Color.White.copy(alpha = 0.35f)
            else tile.startColor.copy(alpha = 0.25f)
        ),
        shadowElevation = if (tile.isHighlighted) 3.dp else 1.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .then(if (bgBrush != null) Modifier.background(bgBrush) else Modifier)
            .clickable(role = Role.Button, onClick = tile.onClick)
            .testTag(tile.tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (tile.isHighlighted) Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.14f))
                        ) else Brush.linearGradient(
                            listOf(tile.startColor, tile.endColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = tile.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (tile.isHighlighted) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 6.dp)
            )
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
