package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.firebase.ExtraPaymentMethod
import com.example.firebase.SupportConfig
import com.example.firebase.SupportConfigRepository
import com.example.firebase.SupportDonationRecord
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SupportBlue = Color(0xFF0070BA)

@Composable
fun AdminSupportCard(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    var enabled by remember { mutableStateOf(true) }
    var heroBannerEnabled by remember { mutableStateOf(true) }
    var feedCardEnabled by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf(SupportConfig().title) }
    var subtitle by remember { mutableStateOf(SupportConfig().subtitle) }
    var goalLabel by remember { mutableStateOf(SupportConfig().goalLabel) }
    var goalText by remember { mutableStateOf("10000") }
    var raisedText by remember { mutableStateOf("0") }
    var currencyLabel by remember { mutableStateOf("₴") }
    var paypalEmail by remember { mutableStateOf("family-radio@ua.fm") }
    var paypalUrl by remember { mutableStateOf("") }
    var monobankUrl by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var cardHolder by remember { mutableStateOf("Yarovoy Studio") }
    var cryptoLabel by remember { mutableStateOf("USDT TRC20") }
    var cryptoAddress by remember { mutableStateOf("") }
    var extraMethods by remember { mutableStateOf<List<ExtraPaymentMethod>>(emptyList()) }

    // Private donation ledger state
    var donations by remember { mutableStateOf<List<SupportDonationRecord>>(emptyList()) }
    var donEditing by remember { mutableStateOf<SupportDonationRecord?>(null) }
    var donAmountText by remember { mutableStateOf("") }
    var donProvider by remember { mutableStateOf("PayPal") }
    var donDonor by remember { mutableStateOf("") }
    var donNote by remember { mutableStateOf("") }
    var donSyncTotal by remember { mutableStateOf(true) }
    var donSaving by remember { mutableStateOf(false) }

    fun applyConfig(cfg: SupportConfig) {
        enabled = cfg.enabled
        heroBannerEnabled = cfg.heroBannerEnabled
        feedCardEnabled = cfg.feedCardEnabled
        title = cfg.title
        subtitle = cfg.subtitle
        goalLabel = cfg.goalLabel
        goalText = if (cfg.goalAmountUah % 1.0 == 0.0) cfg.goalAmountUah.toLong().toString() else cfg.goalAmountUah.toString()
        raisedText = if (cfg.raisedAmountUah % 1.0 == 0.0) cfg.raisedAmountUah.toLong().toString() else cfg.raisedAmountUah.toString()
        currencyLabel = cfg.currencyLabel
        paypalEmail = cfg.paypalEmail
        paypalUrl = cfg.paypalUrl
        monobankUrl = cfg.monobankUrl
        cardNumber = cfg.cardNumber
        cardHolder = cfg.cardHolder
        cryptoLabel = cfg.cryptoLabel
        cryptoAddress = cfg.cryptoAddress
        extraMethods = SupportConfigRepository.parseExtraMethods(cfg.extraMethodsJson)
    }

    suspend fun reloadDonations() {
        SupportConfigRepository.adminListDonations(context).onSuccess {
            donations = it
        }
    }

    suspend fun reloadAll() {
        loading = true
        val fresh = SupportConfigRepository.refreshOnce(context)
        applyConfig(fresh)
        reloadDonations()
        loading = false
    }

    LaunchedEffect(Unit) { reloadAll() }

    fun buildDraft(customRaised: Double? = null): SupportConfig {
        val parsedRaised = customRaised ?: (raisedText.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0)
        return SupportConfig(
            enabled = enabled,
            heroBannerEnabled = heroBannerEnabled,
            feedCardEnabled = feedCardEnabled,
            title = title,
            subtitle = subtitle,
            goalLabel = goalLabel,
            goalAmountUah = goalText.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0,
            raisedAmountUah = parsedRaised,
            currencyLabel = currencyLabel.ifBlank { "₴" },
            paypalEmail = paypalEmail,
            paypalUrl = paypalUrl,
            monobankUrl = monobankUrl,
            cardNumber = cardNumber,
            cardHolder = cardHolder,
            cryptoLabel = cryptoLabel,
            cryptoAddress = cryptoAddress,
            extraMethodsJson = SupportConfigRepository.encodeExtraMethods(extraMethods)
        )
    }

    val draft = buildDraft()
    val previewProgress = SupportConfigRepository.progressInfo(draft)
    val animatedPreview by animateFloatAsState(
        targetValue = previewProgress.barFraction,
        label = "admin_support_preview"
    )
    val dateFmt = remember { SimpleDateFormat("dd.MM.yy HH:mm", Locale("uk", "UA")) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_support_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SupportBlue.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = SupportBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Підтримка, еквайринги та донати",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = { scope.launch { reloadAll() } },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Оновити налаштування підтримки")
                }
            }

            if (loading) {
                Text("Завантаження…", style = MaterialTheme.typography.bodySmall)
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                SupportProgressBlock(
                    goalLabel = draft.goalLabel,
                    currencyLabel = draft.currencyLabel,
                    progress = previewProgress,
                    animatedFraction = animatedPreview,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        raisedText = (draft.raisedAmountUah + 500.0).coerceAtMost(100_000_000.0).toLong().toString()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("+500 ₴") }
                OutlinedButton(
                    onClick = {
                        raisedText = (draft.raisedAmountUah + 1000.0).coerceAtMost(100_000_000.0).toLong().toString()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("+1000 ₴") }
                OutlinedButton(
                    onClick = { raisedText = "0" },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Скинути") }
            }

            AdminSwitchRow("Показувати модуль підтримки", enabled) { enabled = it }
            AdminSwitchRow("Показувати інтерактивний банер", heroBannerEnabled) { heroBannerEnabled = it }
            AdminSwitchRow("Показувати м'яку картку в стрічці", feedCardEnabled) { feedCardEnabled = it }

            HorizontalDivider()

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(140) },
                label = { Text("Заголовок вікна підтримки") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it.take(600) },
                label = { Text("Гумористичний опис") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = goalLabel,
                onValueChange = { goalLabel = it.take(180) },
                label = { Text("Підпис цілі збору") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(12) },
                    label = { Text("Ціль") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = raisedText,
                    onValueChange = { raisedText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(12) },
                    label = { Text("Зібрано") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = currencyLabel,
                    onValueChange = { currencyLabel = it.take(12) },
                    label = { Text("Вал.") },
                    modifier = Modifier.width(72.dp)
                )
            }

            HorizontalDivider()

            OutlinedTextField(
                value = paypalEmail,
                onValueChange = { paypalEmail = it.take(160) },
                label = { Text("PayPal email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = paypalUrl,
                onValueChange = { paypalUrl = it.take(400) },
                label = { Text("PayPal https:// посилання (необов'язково)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = monobankUrl,
                onValueChange = { monobankUrl = it.take(400) },
                label = { Text("Монобанка https:// посилання") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { cardNumber = it.take(64) },
                    label = { Text("Номер картки") },
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = cardHolder,
                    onValueChange = { cardHolder = it.take(120) },
                    label = { Text("Власник") },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cryptoLabel,
                    onValueChange = { cryptoLabel = it.take(60) },
                    label = { Text("Мережа") },
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = cryptoAddress,
                    onValueChange = { cryptoAddress = it.take(160) },
                    label = { Text("Криптоадреса") },
                    modifier = Modifier.weight(1.4f)
                )
            }

            HorizontalDivider()
            Text(
                text = "Інші еквайринги та платіжні сервіси",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Додайте LiqPay, WayForPay, Приват24 Конверт, Donatello, Buy Me a Coffee, Patreon, Stripe або свій сервіс (після цього натисніть «Зберегти»).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SupportConfigRepository.ACQUIRING_PRESETS.forEach { (presetName, presetNote) ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            if (extraMethods.size < 20) {
                                extraMethods = extraMethods + ExtraPaymentMethod(
                                    id = "m_${System.currentTimeMillis()}_${extraMethods.size}",
                                    name = presetName,
                                    note = presetNote,
                                    enabled = true
                                )
                            }
                        },
                        label = { Text("+ $presetName") }
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = {
                        if (extraMethods.size < 20) {
                            extraMethods = extraMethods + ExtraPaymentMethod(
                                id = "m_${System.currentTimeMillis()}_${extraMethods.size}",
                                name = "Новий сервіс",
                                enabled = true
                            )
                        }
                    },
                    label = { Text("+ Свій сервіс") }
                )
            }

            extraMethods.forEachIndexed { idx, method ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Switch(
                                    checked = method.enabled,
                                    onCheckedChange = { checked ->
                                        extraMethods = extraMethods.toMutableList().also {
                                            it[idx] = method.copy(enabled = checked)
                                        }
                                    }
                                )
                                Text(method.name.ifBlank { "Сервіс" }, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = {
                                    extraMethods = extraMethods.toMutableList().also { it.removeAt(idx) }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Видалити сервіс")
                            }
                        }
                        OutlinedTextField(
                            value = method.name,
                            onValueChange = { v ->
                                extraMethods = extraMethods.toMutableList().also { it[idx] = method.copy(name = v.take(80)) }
                            },
                            label = { Text("Назва сервісу") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = method.url,
                            onValueChange = { v ->
                                extraMethods = extraMethods.toMutableList().also { it[idx] = method.copy(url = v.take(400)) }
                            },
                            label = { Text("https:// посилання на оплату") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = method.details,
                                onValueChange = { v ->
                                    extraMethods = extraMethods.toMutableList().also { it[idx] = method.copy(details = v.take(180)) }
                                },
                                label = { Text("Реквізит / IBAN") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = method.note,
                                onValueChange = { v ->
                                    extraMethods = extraMethods.toMutableList().also { it[idx] = method.copy(note = v.take(140)) }
                                },
                                label = { Text("Підпис") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (saving) return@Button
                    saving = true
                    scope.launch {
                        SupportConfigRepository.saveConfig(context, buildDraft())
                            .onSuccess {
                                applyConfig(it)
                                onShowMessage("Налаштування та платіжні сервіси збережено")
                            }
                            .onFailure {
                                onShowMessage("Помилка збереження (потрібен вхід адміністратора)")
                            }
                        saving = false
                    }
                },
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = SupportBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_save_support_config")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (saving) "Збереження…" else "Зберегти налаштування та сервіси")
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Журнал донатів (тільки адмін)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = {
                        val total = donations.sumOf { it.amountUah }
                        raisedText = if (total % 1.0 == 0.0) total.toLong().toString() else total.toString()
                        scope.launch {
                            SupportConfigRepository.saveConfig(context, buildDraft(total))
                                .onSuccess {
                                    applyConfig(it)
                                    onShowMessage("Прогрес-бар оновлено: ${SupportConfigRepository.formatMoney(total, currencyLabel)}")
                                }
                                .onFailure { onShowMessage("Помилка оновлення суми") }
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Перерахувати") }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SupportConfigRepository.PROVIDER_OPTIONS.forEach { p ->
                    FilterChip(
                        selected = donProvider == p,
                        onClick = { donProvider = p },
                        label = { Text(p) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = donAmountText,
                    onValueChange = { donAmountText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(12) },
                    label = { Text("Сума (${currencyLabel.ifBlank { "₴" }})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = donDonor,
                    onValueChange = { donDonor = it.take(120) },
                    label = { Text("Від кого") },
                    modifier = Modifier.weight(1.1f)
                )
            }
            OutlinedTextField(
                value = donNote,
                onValueChange = { donNote = it.take(300) },
                label = { Text("Коментар до донату") },
                modifier = Modifier.fillMaxWidth()
            )
            if (donEditing == null) {
                AdminSwitchRow("Додати суму до прогрес-бару", donSyncTotal) { donSyncTotal = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (donEditing != null) {
                    OutlinedButton(
                        onClick = {
                            donEditing = null
                            donAmountText = ""
                            donDonor = ""
                            donNote = ""
                            donSyncTotal = true
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Скасувати") }
                }
                Button(
                    onClick = {
                        val amt = donAmountText.replace(',', '.').toDoubleOrNull() ?: 0.0
                        if (amt <= 0.0 || donSaving) return@Button
                        donSaving = true
                        scope.launch {
                            val currentEdit = donEditing
                            SupportConfigRepository.adminSaveDonation(
                                context = context,
                                existingDocId = currentEdit?.docId,
                                amountUah = amt,
                                currency = currencyLabel.ifBlank { "₴" },
                                provider = donProvider,
                                donorLabel = donDonor,
                                note = donNote,
                                createdAtMillis = currentEdit?.createdAtMillis
                            ).onSuccess {
                                if (currentEdit == null && donSyncTotal) {
                                    val nextTotal = (draft.raisedAmountUah + amt).coerceAtMost(100_000_000.0)
                                    raisedText = if (nextTotal % 1.0 == 0.0) nextTotal.toLong().toString() else nextTotal.toString()
                                    SupportConfigRepository.saveConfig(context, buildDraft(nextTotal))
                                }
                                donEditing = null
                                donAmountText = ""
                                donDonor = ""
                                donNote = ""
                                donSyncTotal = true
                                reloadDonations()
                                onShowMessage("Донат збережено")
                            }.onFailure {
                                onShowMessage("Помилка збереження донату")
                            }
                            donSaving = false
                        }
                    },
                    enabled = !donSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = SupportBlue),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_save_donation_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (donEditing != null) "Зберегти правку" else "Додати донат")
                }
            }

            if (donations.isEmpty()) {
                Text(
                    text = "Записів ще немає. Додайте перший донат вище — журнал видно тільки адміністратору.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val sum = donations.sumOf { it.amountUah }
                Text(
                    text = "Записів: ${donations.size} • Разом: ${SupportConfigRepository.formatMoney(sum, currencyLabel)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                donations.take(30).forEach { rec ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${SupportConfigRepository.formatMoney(rec.amountUah, rec.currency)} • ${rec.provider}" +
                                        if (rec.donorLabel.isNotBlank()) " • ${rec.donorLabel}" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val dateStr = if (rec.createdAtMillis > 0L) dateFmt.format(Date(rec.createdAtMillis)) else ""
                                val meta = listOf(dateStr, rec.note).filter { it.isNotBlank() }.joinToString(" — ")
                                if (meta.isNotBlank()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        donEditing = rec
                                        donAmountText = if (rec.amountUah % 1.0 == 0.0) rec.amountUah.toLong().toString() else rec.amountUah.toString()
                                        donProvider = rec.provider
                                        donDonor = rec.donorLabel
                                        donNote = rec.note
                                        donSyncTotal = false
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Редагувати донат")
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            SupportConfigRepository.adminDeleteDonation(context, rec.docId)
                                                .onSuccess {
                                                    reloadDonations()
                                                    onShowMessage("Донат видалено")
                                                }
                                                .onFailure { onShowMessage("Помилка видалення") }
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Видалити донат")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
