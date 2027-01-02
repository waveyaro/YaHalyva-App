package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.firebase.SupportConfig
import com.example.firebase.SupportConfigRepository
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

private val PayPalBlue = Color(0xFF0070BA)
private val BannerDeepNavy = Color(0xFF0E2036)
private val BannerMidNavy = Color(0xFF163150)

private fun openSafeExternalUrl(context: Context, rawUrl: String) {
    val safe = SupportConfigRepository.safeHttpsOrMailtoUrl(rawUrl)
    if (safe.isBlank()) return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
    }
}

@Composable
fun InteractiveHeroBannerCard(
    supportEnabled: Boolean,
    onOpenYaTech: () -> Unit,
    onOpenYaGame: () -> Unit,
    onOpenHumanitarianAid: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenStudio: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var jokeIdx by remember { mutableIntStateOf(0) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_hero_banner"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 3.dp
    ) {
        Column {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                val w = maxWidth
                val h = maxHeight

                Image(
                    painter = painterResource(id = R.drawable.yh_hero_banner),
                    contentDescription = "Інтерактивний банер YaHalyava: YaTech, YaGame, PayPal допомога Україні, YaDopoboga, YarPrint, Yarovoy Studio",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                HeroHotspot(
                    left = w * 0.01f, top = h * 0.02f, width = w * 0.24f, height = h * 0.35f,
                    shape = CircleShape,
                    label = "YaTech — каталог техніки",
                    tag = "hero_hotspot_yatech",
                    onClick = onOpenYaTech
                )
                HeroHotspot(
                    left = w * 0.01f, top = h * 0.38f, width = w * 0.23f, height = h * 0.38f,
                    shape = CircleShape,
                    label = "YaGame — перепочинь",
                    tag = "hero_hotspot_yagame",
                    onClick = onOpenYaGame
                )
                if (supportEnabled) {
                    HeroHotspot(
                        left = w * 0.01f, top = h * 0.77f, width = w * 0.23f, height = h * 0.22f,
                        shape = RoundedCornerShape(14.dp),
                        label = "PayPal — допомога Україні та проєкту",
                        tag = "hero_hotspot_paypal",
                        onClick = onOpenSupport
                    )
                }
                HeroHotspot(
                    left = w * 0.26f, top = h * 0.10f, width = w * 0.48f, height = h * 0.86f,
                    shape = RoundedCornerShape(28.dp),
                    label = "Натисни на єнота за жартом",
                    tag = "hero_hotspot_raccoon",
                    onClick = {
                        val jokes = SupportConfigRepository.RACCOON_JOKES
                        val msg = jokes[jokeIdx % jokes.size]
                        jokeIdx++
                        onShowMessage(msg)
                    }
                )
                HeroHotspot(
                    left = w * 0.76f, top = h * 0.02f, width = w * 0.23f, height = h * 0.36f,
                    shape = CircleShape,
                    label = "YaDopoboga — гуманітарна допомога",
                    tag = "hero_hotspot_aid",
                    onClick = onOpenHumanitarianAid
                )
                HeroHotspot(
                    left = w * 0.76f, top = h * 0.39f, width = w * 0.23f, height = h * 0.34f,
                    shape = CircleShape,
                    label = "YarPrint — відкрити yarprint.pp.ua",
                    tag = "hero_hotspot_yarprint",
                    onClick = { openSafeExternalUrl(context, "https://yarprint.pp.ua") }
                )
                HeroHotspot(
                    left = w * 0.76f, top = h * 0.74f, width = w * 0.23f, height = h * 0.25f,
                    shape = CircleShape,
                    label = "Yarovoy Studio — зв'язатися або підтримати",
                    tag = "hero_hotspot_studio",
                    onClick = onOpenStudio
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroQuickPill("YaTech", Icons.Rounded.Bolt, CoralPrimary, "hero_pill_yatech", onOpenYaTech)
                HeroQuickPill("YaGame", Icons.Rounded.SportsEsports, AmberGold, "hero_pill_yagame", onOpenYaGame)
                if (supportEnabled) {
                    HeroQuickPill(
                        label = "Підтримати",
                        icon = Icons.Rounded.Favorite,
                        accent = PayPalBlue,
                        tag = "hero_pill_support",
                        filled = true,
                        onClick = onOpenSupport
                    )
                }
                HeroQuickPill("YaDopoboga", Icons.Rounded.VolunteerActivism, EmeraldSecondary, "hero_pill_aid", onOpenHumanitarianAid)
                HeroQuickPill(
                    label = "YarPrint",
                    icon = Icons.Rounded.Print,
                    accent = Color(0xFFF57C00),
                    tag = "hero_pill_yarprint",
                    onClick = { openSafeExternalUrl(context, "https://yarprint.pp.ua") }
                )
                HeroQuickPill("Studio", Icons.Rounded.Movie, Color(0xFF5C6BC0), "hero_pill_studio", onOpenStudio)
            }
        }
    }
}

@Composable
private fun HeroHotspot(
    left: androidx.compose.ui.unit.Dp,
    top: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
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
private fun HeroQuickPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    filled: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (filled) PayPalBlue else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (filled) Color.White.copy(alpha = 0.35f) else accent.copy(alpha = 0.35f)
        ),
        shadowElevation = if (filled) 2.dp else 1.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (filled) Color.White else accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (filled) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SupportProjectFeedCard(
    config: SupportConfig,
    onOpenSupport: () -> Unit,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val progress = remember(config) { SupportConfigRepository.progressInfo(config) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress.barFraction,
        label = "support_feed_progress"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("support_feed_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, PayPalBlue.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            PayPalBlue.copy(alpha = 0.08f),
                            AmberGold.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PayPalBlue.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = PayPalBlue,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Добровільна підтримка проєкту",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PayPalBlue
                            )
                        }
                    }
                    Text(
                        text = config.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (config.subtitle.isNotBlank()) {
                        Text(
                            text = config.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dismiss_support_feed_card")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Сховати картку підтримки"
                    )
                }
            }

            SupportProgressBlock(
                goalLabel = config.goalLabel,
                currencyLabel = config.currencyLabel,
                progress = progress,
                animatedFraction = animatedProgress
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenSupport,
                    colors = ButtonDefaults.buttonColors(containerColor = PayPalBlue),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("open_support_from_card")
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Підтримати проєкт", maxLines = 1)
                }
                if (config.paypalEmail.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(config.paypalEmail))
                            onShowMessage("Скопійовано PayPal: ${config.paypalEmail}")
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("copy_paypal_from_card")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PayPal", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun SupportProgressBlock(
    goalLabel: String,
    currencyLabel: String,
    progress: com.example.firebase.SupportProgressInfo,
    animatedFraction: Float,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = goalLabel.ifBlank { "На сервери, каву єноту та допомогу Україні" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${SupportConfigRepository.formatMoney(progress.raised, currencyLabel)} / ${SupportConfigRepository.formatMoney(progress.goal, currencyLabel)} (${progress.percent}%)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { animatedFraction },
            color = EmeraldSecondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Text(
            text = progress.joke,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = CoralPrimary
        )
    }
}

@Composable
fun SupportProjectDialog(
    config: SupportConfig,
    focusStudio: Boolean = false,
    onDismiss: () -> Unit,
    onOpenFeedback: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val progress = remember(config) { SupportConfigRepository.progressInfo(config) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress.barFraction,
        label = "support_dialog_progress"
    )
    val safePayPalUrl = SupportConfigRepository.safeHttpsOrMailtoUrl(config.paypalUrl)
    val safeMonoUrl = SupportConfigRepository.safeHttpsOrMailtoUrl(config.monobankUrl)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .testTag("support_project_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, PayPalBlue.copy(alpha = 0.4f)),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = PayPalBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (focusStudio) "Yarovoy Studio & Підтримка YaHalyava" else config.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_support_dialog")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Закрити")
                    }
                }

                if (config.subtitle.isNotBlank()) {
                    Text(
                        text = config.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SupportProgressBlock(
                        goalLabel = config.goalLabel,
                        currencyLabel = config.currencyLabel,
                        progress = progress,
                        animatedFraction = animatedProgress,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (config.paypalEmail.isNotBlank() || safePayPalUrl.isNotBlank()) {
                    SupportMethodRow(
                        label = "PayPal",
                        value = config.paypalEmail.ifBlank { safePayPalUrl },
                        copyEnabled = config.paypalEmail.isNotBlank(),
                        openUrl = safePayPalUrl.ifBlank { "" },
                        openLabel = "PayPal",
                        onCopy = {
                            clipboard.setText(AnnotatedString(config.paypalEmail))
                            onShowMessage("Скопійовано PayPal: ${config.paypalEmail}")
                        },
                        onOpen = { openSafeExternalUrl(context, safePayPalUrl) }
                    )
                }

                if (safeMonoUrl.isNotBlank()) {
                    SupportMethodRow(
                        label = "Монобанка / Збір",
                        value = safeMonoUrl,
                        copyEnabled = true,
                        openUrl = safeMonoUrl,
                        openLabel = "Банка",
                        onCopy = {
                            clipboard.setText(AnnotatedString(safeMonoUrl))
                            onShowMessage("Скопійовано посилання на банку")
                        },
                        onOpen = { openSafeExternalUrl(context, safeMonoUrl) }
                    )
                }

                if (config.cardNumber.isNotBlank()) {
                    val cardLbl = if (config.cardHolder.isNotBlank()) "Картка (${config.cardHolder})" else "Картка"
                    SupportMethodRow(
                        label = cardLbl,
                        value = config.cardNumber,
                        copyEnabled = true,
                        onCopy = {
                            clipboard.setText(AnnotatedString(config.cardNumber))
                            onShowMessage("Скопійовано номер картки")
                        }
                    )
                }

                if (config.cryptoAddress.isNotBlank()) {
                    SupportMethodRow(
                        label = config.cryptoLabel.ifBlank { "Crypto" },
                        value = config.cryptoAddress,
                        copyEnabled = true,
                        onCopy = {
                            clipboard.setText(AnnotatedString(config.cryptoAddress))
                            onShowMessage("Скопійовано криптоадресу")
                        }
                    )
                }

                val extraMethods = remember(config.extraMethodsJson) {
                    SupportConfigRepository.parseExtraMethods(config.extraMethodsJson)
                        .filter { it.enabled && (it.url.isNotBlank() || it.details.isNotBlank()) }
                }
                extraMethods.forEach { method ->
                    val label = if (method.note.isNotBlank()) "${method.name} — ${method.note}" else method.name
                    val displayValue = method.details.ifBlank { method.url }
                    SupportMethodRow(
                        label = label,
                        value = displayValue,
                        copyEnabled = displayValue.isNotBlank(),
                        openUrl = method.url,
                        openLabel = "Перейти",
                        onCopy = {
                            clipboard.setText(AnnotatedString(displayValue))
                            onShowMessage("Скопійовано: ${method.name}")
                        },
                        onOpen = { openSafeExternalUrl(context, method.url) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { SupportConfigRepository.shareProject(context, config.title) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("support_share_project")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Поділитися", maxLines = 1)
                    }
                    if (focusStudio && onOpenFeedback != null) {
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenFeedback()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("support_open_feedback")
                        ) {
                            Text("Написати нам", maxLines = 1)
                        }
                    } else if (config.paypalEmail.isNotBlank()) {
                        OutlinedButton(
                            onClick = { openSafeExternalUrl(context, "mailto:${config.paypalEmail}") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("support_mailto_studio")
                        ) {
                            Text("Написати", maxLines = 1)
                        }
                    }
                }

                Text(
                    text = "Усі функції YaHalyava залишаються повністю безкоштовними. Підтримка є суто добровільною й допомагає оплачувати хостинг, світло та ініціативи для України.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SupportMethodRow(
    label: String,
    value: String,
    copyEnabled: Boolean,
    openUrl: String = "",
    openLabel: String = "Відкрити",
    onCopy: () -> Unit,
    onOpen: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (copyEnabled) {
                    OutlinedButton(
                        onClick = onCopy,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Копіювати")
                    }
                }
                if (openUrl.isNotBlank()) {
                    Button(
                        onClick = onOpen,
                        colors = ButtonDefaults.buttonColors(containerColor = PayPalBlue),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(openLabel)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
