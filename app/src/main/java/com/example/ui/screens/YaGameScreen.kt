package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.data.model.YaGameConfig
import com.example.ui.YaGameLocalizedText

private const val LOCAL_KYIV_GAME_ASSET = "file:///android_asset/games/kyiv_adventure.html"

private enum class ActiveGameKind {
    KYIV_OFFLINE,
    GAMEZOP_ONLINE
}

@Composable
fun YaGameScreen(
    language: PortalLanguage,
    config: YaGameConfig,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    onActiveGameModeChanged: (Boolean) -> Unit = {}
) {
    var activeKindName by rememberSaveable { mutableStateOf<String?>(null) }
    val activeKind = activeKindName?.let { runCatching { ActiveGameKind.valueOf(it) }.getOrNull() }

    DisposableEffect(activeKind) {
        onActiveGameModeChanged(activeKind != null)
        onDispose {
            if (activeKind != null) onActiveGameModeChanged(false)
        }
    }

    if (activeKind != null) {
        val gameUrl = if (activeKind == ActiveGameKind.KYIV_OFFLINE) {
            val langParam = when (language) {
                PortalLanguage.UK -> "uk"
                PortalLanguage.DE -> "de"
                PortalLanguage.EN -> "en"
                PortalLanguage.HE -> "he"
                PortalLanguage.FR -> "fr"
                PortalLanguage.RU -> "ru"
            }
            "$LOCAL_KYIV_GAME_ASSET?lang=$langParam"
        } else {
            config.gamezopUrl
        }
        val playerTitle = if (activeKind == ActiveGameKind.KYIV_OFFLINE) {
            YaGameLocalizedText.kyivTitle(language)
        } else {
            config.gamezopTitle.ifBlank { YaGameLocalizedText.gzDefaultTitle(language) }
        }

        YaGameWebPlayer(
            url = gameUrl,
            title = playerTitle,
            isPartnerOnline = activeKind == ActiveGameKind.GAMEZOP_ONLINE,
            language = language,
            onExit = { activeKindName = null },
            onShowMessage = onShowMessage
        )
        return
    }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "yagame_hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, Color(0xFFEA580C).copy(alpha = 0.36f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFF97316).copy(alpha = 0.16f),
                                        Color(0xFFF59E0B).copy(alpha = 0.12f),
                                        Color(0xFFEF4444).copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("yagame_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = YaGameLocalizedText.backToHub(language)
                                )
                            }
                            Image(
                                painter = painterResource(id = R.drawable.yagame_logo),
                                contentDescription = "YaGame",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(72.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFFEA580C)
                                ) {
                                    Text(
                                        text = YaGameLocalizedText.badge(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = YaGameLocalizedText.title(language),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = YaGameLocalizedText.subtitle(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "yagame_kyiv_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, Color(0xFFEA580C).copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clickable { activeKindName = ActiveGameKind.KYIV_OFFLINE.name }
                                .testTag("yagame_kyiv_thumb_button")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.kyiv_adventure_thumb),
                                contentDescription = YaGameLocalizedText.kyivTitle(language),
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier.fillMaxSize()
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                GamePill(
                                    text = YaGameLocalizedText.offlinePill(language),
                                    bg = Color(0xFF10B981).copy(alpha = 0.92f),
                                    fg = Color.White
                                )
                                GamePill(
                                    text = YaGameLocalizedText.freePill(language),
                                    bg = Color.White.copy(alpha = 0.92f),
                                    fg = Color(0xFF1F2937)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFEA580C).copy(alpha = 0.95f),
                                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.9f)),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                                    .size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = YaGameLocalizedText.playNow(language),
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = YaGameLocalizedText.kyivTag(language).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFEA580C)
                            )
                            Text(
                                text = YaGameLocalizedText.kyivTitle(language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = YaGameLocalizedText.kyivDesc(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = YaGameLocalizedText.kyivControls(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }

                            Button(
                                onClick = { activeKindName = ActiveGameKind.KYIV_OFFLINE.name },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("yagame_play_kyiv_button")
                            ) {
                                Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                Text(
                                    text = YaGameLocalizedText.playNow(language),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (config.isGamezopVisible) {
                item(key = "yagame_gamezop_card") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, Color(0xFF0D9488).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideogameAsset,
                                    contentDescription = null,
                                    tint = Color(0xFF0D9488)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    GamePill(
                                        text = YaGameLocalizedText.partnerPill(language),
                                        bg = Color(0xFF0EA5E9).copy(alpha = 0.16f),
                                        fg = Color(0xFF0284C7)
                                    )
                                    GamePill(
                                        text = YaGameLocalizedText.freePill(language),
                                        bg = MaterialTheme.colorScheme.surfaceVariant,
                                        fg = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "GAMEZOP HTML5",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0D9488)
                            )
                            Text(
                                text = config.gamezopTitle.ifBlank { YaGameLocalizedText.gzDefaultTitle(language) },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = YaGameLocalizedText.gzDesc(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = { activeKindName = ActiveGameKind.GAMEZOP_ONLINE.name },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("yagame_play_gamezop_button")
                            ) {
                                Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                Text(
                                    text = YaGameLocalizedText.openCatalog(language),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item(key = "yagame_bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GamePill(text: String, bg: Color, fg: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YaGameWebPlayer(
    url: String,
    title: String,
    isPartnerOnline: Boolean,
    language: PortalLanguage,
    onExit: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun pausePlayer() {
        webViewRef?.let { wv ->
            runCatching { wv.evaluateJavascript("window.YaGameBridge && window.YaGameBridge.pause();", null) }
            runCatching { wv.onPause() }
            runCatching { wv.pauseTimers() }
        }
    }

    fun resumePlayer() {
        webViewRef?.let { wv ->
            runCatching { wv.resumeTimers() }
            runCatching { wv.onResume() }
            runCatching { wv.evaluateJavascript("window.YaGameBridge && window.YaGameBridge.resume();", null) }
        }
    }

    BackHandler {
        val wv = webViewRef
        if (isPartnerOnline && wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            pausePlayer()
            onExit()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> pausePlayer()
                Lifecycle.Event.ON_RESUME -> resumePlayer()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            pausePlayer()
            webViewRef?.let { wv ->
                runCatching { wv.loadUrl("about:blank") }
                runCatching { wv.stopLoading() }
                runCatching { wv.destroy() }
            }
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111827))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    pausePlayer()
                    onExit()
                },
                modifier = Modifier.testTag("yagame_player_exit_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = YaGameLocalizedText.backToHub(language),
                    tint = Color.White
                )
            }
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    webViewRef?.let { wv ->
                        wv.loadUrl(url)
                    }
                },
                modifier = Modifier.testTag("yagame_player_reload_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = YaGameLocalizedText.restart(language),
                    tint = Color.White
                )
            }
            if (isPartnerOnline && YaGameConfig.isSafeHttpsUrl(url)) {
                IconButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }.onFailure {
                            onShowMessage(YaGameLocalizedText.externalLinkError(language))
                        }
                    },
                    modifier = Modifier.testTag("yagame_player_browser_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = YaGameLocalizedText.openExternal(language),
                        tint = Color.White
                    )
                }
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(android.graphics.Color.BLACK)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        loadsImagesAutomatically = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        allowFileAccess = !isPartnerOnline
                        allowContentAccess = false
                        cacheMode = if (isPartnerOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_NO_CACHE
                    }
                    if (isPartnerOnline) {
                        runCatching {
                            val cm = CookieManager.getInstance()
                            cm.setAcceptCookie(true)
                            cm.setAcceptThirdPartyCookies(this, true)
                        }
                    }
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val uri = request?.url ?: return false
                            val scheme = uri.scheme?.lowercase().orEmpty()
                            if (scheme == "file" && !isPartnerOnline) {
                                return false
                            }
                            if (isPartnerOnline && scheme == "https") {
                                return false
                            }
                            return if (scheme == "http" || scheme == "https" || scheme == "mailto" || scheme == "tel") {
                                runCatching {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }.onFailure {
                                    onShowMessage(YaGameLocalizedText.externalLinkError(language))
                                }
                                true
                            } else {
                                true
                            }
                        }
                    }
                    loadUrl(url)
                    webViewRef = this
                }
            },
            update = { /* keep active game alive across recompositions */ }
        )
    }
}
