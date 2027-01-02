package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PortalLanguage
import com.example.firebase.AffiliateConfig
import com.example.firebase.AffiliatePartner
import com.example.firebase.AffiliateSale
import com.example.firebase.DealVoteStats
import com.example.firebase.GrowthAffiliateRepository
import com.example.firebase.RetentionState
import com.example.ui.PortalText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.ceil

@Composable
fun DailyStreakStripCard(
    onOpenYaTechEnergy: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    language: PortalLanguage = PortalLanguage.UK
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(GrowthAffiliateRepository.loadLocalRetention(context)) }
    var showWatchTags by remember { mutableStateOf(false) }
    var showCalculators by remember { mutableStateOf(false) }
    var showPartnerWallet by remember { mutableStateOf(false) }
    val today = remember { GrowthAffiliateRepository.todayIso() }

    LaunchedEffect(Unit) {
        state = GrowthAffiliateRepository.loadRetentionState(context)
    }

    val claimedToday = state.lastCheckInDay == today
    val tagsCount = remember(state.watchTags) {
        state.watchTags.split(",").map { it.trim() }.filter { it.isNotBlank() }.size
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("growth_streak_strip"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CoralPrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Серія бонусів",
                            tint = CoralPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Серія: ${state.currentStreak} дн. • ${state.bonusPoints} балів",
                                ru = "Серия: ${state.currentStreak} дн. • ${state.bonusPoints} баллов",
                                en = "Streak: ${state.currentStreak}d • ${state.bonusPoints} pts",
                                de = "Serie: ${state.currentStreak} T. • ${state.bonusPoints} Pkt.",
                                fr = "Série : ${state.currentStreak} j. • ${state.bonusPoints} pts",
                                he = "רצף: ${state.currentStreak} ימים • ${state.bonusPoints} נק'"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            repeat(7) { idx ->
                                val active = idx < (state.currentStreak % 7).let { if (it == 0 && state.currentStreak > 0) 7 else it }
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(if (active) EmeraldSecondary else MaterialTheme.colorScheme.outlineVariant)
                                )
                            }
                            if (state.freezeCharges > 0) {
                                Icon(
                                    Icons.Rounded.AcUnit,
                                    contentDescription = "Freeze",
                                    tint = EmeraldSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${state.freezeCharges}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSecondary
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val (next, msg) = GrowthAffiliateRepository.claimDailyCheckIn(context)
                            state = next
                            onShowMessage(msg)
                        }
                    },
                    enabled = !claimedToday,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (claimedToday) EmeraldSecondary else CoralPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("claim_daily_bonus_button")
                ) {
                    Text(
                        text = if (claimedToday) {
                            PortalText.tr(language, uk = "Отримано", ru = "Получено", en = "Claimed", de = "Erhalten", fr = "Reçu", he = "התקבל")
                        } else {
                            PortalText.tr(language, uk = "Забрати", ru = "Забрать", en = "Claim", de = "Abholen", fr = "Prendre", he = "קבל")
                        },
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showWatchTags = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_watch_tags_button")
                ) {
                    Icon(Icons.Rounded.Tag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (tagsCount > 0) {
                            PortalText.tr(language, uk = "Теги ($tagsCount)", ru = "Теги ($tagsCount)", en = "Tags ($tagsCount)", de = "Tags ($tagsCount)", fr = "Tags ($tagsCount)", he = "תגיות ($tagsCount)")
                        } else {
                            PortalText.tr(language, uk = "Мої теги", ru = "Мои теги", en = "My tags", de = "Meine Tags", fr = "Mes tags", he = "התגיות שלי")
                        },
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = { showCalculators = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_calculators_button")
                ) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        PortalText.tr(language, uk = "Калькулятори", ru = "Калькуляторы", en = "Calculators", de = "Rechner", fr = "Calculateurs", he = "מחשבונים"),
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = { showPartnerWallet = true },
                    border = BorderStroke(1.dp, EmeraldSecondary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_partner_wallet_button")
                ) {
                    Icon(
                        Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = EmeraldSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        PortalText.tr(language, uk = "Заробіток YaTech", ru = "Заработок YaTech", en = "YaTech Rewards", de = "YaTech-Bonus", fr = "Gains YaTech", he = "הכנסות YaTech"),
                        color = EmeraldSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showWatchTags) {
        WatchTagsDialog(
            initialTags = state.watchTags,
            onDismiss = { showWatchTags = false },
            onSave = { raw ->
                scope.launch {
                    state = GrowthAffiliateRepository.saveWatchTags(context, raw)
                    showWatchTags = false
                    onShowMessage("Теги відстеження збережено")
                }
            }
        )
    }

    if (showCalculators) {
        CalculatorsDialog(
            totalSavedUah = state.totalSavedUah,
            onDismiss = { showCalculators = false },
            onSaveSavings = { delta ->
                scope.launch {
                    state = GrowthAffiliateRepository.addSavedAmount(context, delta)
                    onShowMessage("Додано ${GrowthAffiliateRepository.formatUah(delta)} у скарбничку економії!")
                }
            },
            onOpenYaTechEnergy = {
                showCalculators = false
                onOpenYaTechEnergy()
            }
        )
    }

    if (showPartnerWallet) {
        PartnerWalletDialog(
            onDismiss = { showPartnerWallet = false },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
fun WatchTagsDialog(
    initialTags: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialTags) }
    val suggestions = listOf("EcoFlow", "LiFePO4", "Hikvision", "Ajax", "Роутер", "Кешбек", "Знижка")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Мої теги відстеження") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Введіть до 15 ключових слів через кому — ми підсвітимо збіги в стрічці акцій.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(320) },
                    label = { Text("Ключові слова") },
                    placeholder = { Text("EcoFlow, Hikvision, кава") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("watch_tags_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    suggestions.forEach { tag ->
                        FilterChip(
                            selected = text.contains(tag, ignoreCase = true),
                            onClick = {
                                val current = text.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList()
                                if (current.any { it.equals(tag, ignoreCase = true) }) {
                                    current.removeAll { it.equals(tag, ignoreCase = true) }
                                } else if (current.size < 15) {
                                    current.add(tag)
                                }
                                text = current.joinToString(", ")
                            },
                            label = { Text(tag) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Зберегти") }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Закрити") }
        }
    )
}

@Composable
fun CalculatorsDialog(
    totalSavedUah: Double,
    onDismiss: () -> Unit,
    onSaveSavings: (Double) -> Unit,
    onOpenYaTechEnergy: () -> Unit
) {
    var tabIdx by remember { mutableIntStateOf(0) }
    // Power calculator
    var wattsText by remember { mutableStateOf("120") }
    var hoursText by remember { mutableStateOf("6") }
    // Discount calculator
    var priceText by remember { mutableStateOf("4500") }
    var saleText by remember { mutableStateOf("20") }
    var promoText by remember { mutableStateOf("10") }
    var cashbackText by remember { mutableStateOf("5") }

    val watts = wattsText.toDoubleOrNull()?.coerceIn(1.0, 20000.0) ?: 120.0
    val hours = hoursText.toDoubleOrNull()?.coerceIn(0.5, 168.0) ?: 6.0
    val whNeeded = ceil(watts * hours / 0.85).toInt()
    val kwhNeeded = whNeeded / 1000.0
    val ah12v = ceil(whNeeded / 12.8).toInt()
    val ah48v = ceil(whNeeded / 51.2).toInt()

    val basePrice = priceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val salePct = saleText.toDoubleOrNull()?.coerceIn(0.0, 99.0) ?: 0.0
    val promoPct = promoText.toDoubleOrNull()?.coerceIn(0.0, 99.0) ?: 0.0
    val cbPct = cashbackText.toDoubleOrNull()?.coerceIn(0.0, 99.0) ?: 0.0
    val afterSale = basePrice * (1.0 - salePct / 100.0)
    val afterPromo = afterSale * (1.0 - promoPct / 100.0)
    val cashbackAmt = afterPromo * (cbPct / 100.0)
    val effectiveTotal = afterPromo - cashbackAmt
    val totalSaved = (basePrice - effectiveTotal).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Калькулятори YaHalyava") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TabRow(selectedTabIndex = tabIdx) {
                    Tab(
                        selected = tabIdx == 0,
                        onClick = { tabIdx = 0 },
                        text = { Text("Автономність") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    Tab(
                        selected = tabIdx == 1,
                        onClick = { tabIdx = 1 },
                        text = { Text("Реальна знижка") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }

                if (tabIdx == 0) {
                    Text(
                        "Розрахунок ємності зарядної станції або LiFePO4 акумулятора на час відключення світла (із запасом 15%).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = wattsText,
                        onValueChange = { wattsText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(7) },
                        label = { Text("Навантаження приладів (Вт)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                        label = { Text("Годин без світла") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Роутер 15Вт" to "15", "Ноут 65Вт" to "65", "Котел 120Вт" to "120", "Холодильник 180Вт" to "180").forEach { (label, v) ->
                            FilterChip(
                                selected = wattsText == v,
                                onClick = { wattsText = v },
                                label = { Text(label) }
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldSecondary.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Потрібно: $whNeeded Вт·год (${String.format(Locale.US, "%.2f", kwhNeeded)} кВт·год)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSecondary
                            )
                            Text(
                                "LiFePO4 12V ≈ $ah12v А·год • 48V ≈ $ah48v А·год",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Button(
                        onClick = onOpenYaTechEnergy,
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("calc_open_yatech_energy")
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Підібрати станцію у YaTech")
                    }
                } else {
                    Text(
                        "Скарбничка економії: ${GrowthAffiliateRepository.formatUah(totalSavedUah)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
                        label = { Text("Ціна до знижки (₴)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = saleText,
                            onValueChange = { saleText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                            label = { Text("Знижка %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = promoText,
                            onValueChange = { promoText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                            label = { Text("Промо %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cashbackText,
                            onValueChange = { cashbackText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                            label = { Text("Кешбек %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AmberGold.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "До сплати: ${GrowthAffiliateRepository.formatUah(effectiveTotal)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Реальна економія: ${GrowthAffiliateRepository.formatUah(totalSaved)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Button(
                        onClick = { onSaveSavings(totalSaved) },
                        enabled = totalSaved > 0.0,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("calc_add_savings_button")
                    ) {
                        Text("Додати економію в скарбничку")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Закрити") }
        }
    )
}

@Composable
fun PartnerWalletDialog(
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf("") }
    var config by remember { mutableStateOf(AffiliateConfig()) }
    var partner by remember { mutableStateOf<AffiliatePartner?>(null) }
    var sales by remember { mutableStateOf<List<AffiliateSale>>(emptyList()) }
    var payoutContact by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        loading = true
        config = GrowthAffiliateRepository.fetchAffiliateConfig(context, force = true)
        val res = GrowthAffiliateRepository.loadOrEnrollPartner(context)
        res.onSuccess { p ->
            partner = p
            payoutContact = p.payoutContact
            sales = GrowthAffiliateRepository.fetchMySales(context)
        }.onFailure { err ->
            errorMsg = if (err.message == "SIGN_IN_REQUIRED") {
                "Увійдіть через Google у профілі, щоб отримати персональні реферальні посилання та бачити баланс."
            } else {
                "Не вдалося завантажити партнерський кабінет."
            }
        }
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Партнерка YaTech • Заробіток") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    loading -> Text("Завантаження…")
                    errorMsg.isNotBlank() -> Text(errorMsg, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    partner != null -> {
                        val p = partner!!
                        val rate = GrowthAffiliateRepository.effectiveRate(p, config)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldSecondary.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Ваш код: ${p.refCode}", fontWeight = FontWeight.Bold)
                                Text(
                                    "Ваша ставка: ${String.format(Locale.US, "%.1f", rate)}% з підтверджених продажів YaTech",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSecondary
                                )
                                if (config.payoutNote.isNotBlank()) {
                                    Text(config.payoutNote, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MoneyKpiTile("Очікує", GrowthAffiliateRepository.formatUah(p.pendingUah), Modifier.weight(1f))
                            MoneyKpiTile("Нараховано", GrowthAffiliateRepository.formatUah(p.approvedUah), Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MoneyKpiTile("Виплачено", GrowthAffiliateRepository.formatUah(p.paidOutUah), Modifier.weight(1f))
                            MoneyKpiTile("Усього", GrowthAffiliateRepository.formatUah(p.totalEarnedUah), Modifier.weight(1f))
                        }

                        val portalLink = GrowthAffiliateRepository.buildPartnerLink("PORTAL", "", p.refCode)
                        val catalogLink = GrowthAffiliateRepository.buildPartnerLink("YATECH_CATALOG", "", p.refCode)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(portalLink))
                                    onShowMessage("Посилання на портал скопійовано")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Портал", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Рекомендую техніку у каталозі YaTech: $catalogLink")
                                    }
                                    context.startActivity(Intent.createChooser(share, "Поділитися реф-посиланням YaTech"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("YaTech", maxLines = 1)
                            }
                        }

                        OutlinedTextField(
                            value = payoutContact,
                            onValueChange = { payoutContact = it.take(180) },
                            label = { Text("Контакт для зв'язку щодо виплат") },
                            placeholder = { Text("@telegram або телефон") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Заборонено зберігати дані банківських карток — узгодження виплат відбувається поза додатком через контакт.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    GrowthAffiliateRepository.updatePayoutContact(context, payoutContact)
                                        .onSuccess { onShowMessage("Контакт збережено") }
                                        .onFailure { onShowMessage("Помилка збереження контакту") }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) { Text("Зберегти контакт") }

                        HorizontalDivider()
                        Text("Мої продажі (${sales.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (sales.isEmpty()) {
                            Text(
                                "Поки немає підтверджених замовлень за вашим кодом.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            sales.take(12).forEach { s ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(s.itemTitle, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "Замовлення: ${GrowthAffiliateRepository.formatUah(s.orderAmountUah)} • ${s.commissionPercent}% = ${GrowthAffiliateRepository.formatUah(s.commissionAmountUah)} • ${s.status}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Закрити") }
        }
    )
}

@Composable
private fun MoneyKpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DealFreshnessVoteRow(
    dealKey: String,
    dealTitle: String,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stats by remember(dealKey) { mutableStateOf(DealVoteStats(dealKey = dealKey)) }
    var myVote by remember(dealKey) { mutableStateOf(GrowthAffiliateRepository.getLocalVote(context, dealKey)) }

    LaunchedEffect(dealKey) {
        if (dealKey.isNotBlank()) {
            stats = GrowthAffiliateRepository.fetchVoteStats(context, dealKey)
        }
    }

    val warnExpired = stats.expiredCount >= 3 && stats.expiredCount > stats.worksCount

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (warnExpired) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CoralPrimary.copy(alpha = 0.14f)
            ) {
                Text(
                    "Потребує перевірки — користувачі повідомили, що акція могла закінчитися",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoralPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        GrowthAffiliateRepository.castDealVote(context, dealKey, dealTitle, "WORKS")
                            .onSuccess {
                                stats = it
                                myVote = GrowthAffiliateRepository.getLocalVote(context, dealKey)
                            }
                            .onFailure {
                                onShowMessage("Увійдіть через Google, щоб голосувати")
                            }
                    }
                },
                border = if (myVote == "WORKS") BorderStroke(1.5.dp, EmeraldSecondary) else null,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vote_works_button")
            ) {
                Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Працює (${stats.worksCount})")
            }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        GrowthAffiliateRepository.castDealVote(context, dealKey, dealTitle, "EXPIRED")
                            .onSuccess {
                                stats = it
                                myVote = GrowthAffiliateRepository.getLocalVote(context, dealKey)
                            }
                            .onFailure {
                                onShowMessage("Увійдіть через Google, щоб голосувати")
                            }
                    }
                },
                border = if (myVote == "EXPIRED") BorderStroke(1.5.dp, CoralPrimary) else null,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vote_expired_button")
            ) {
                Icon(Icons.Rounded.ThumbDown, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Закінчилось (${stats.expiredCount})")
            }
        }
    }
}
