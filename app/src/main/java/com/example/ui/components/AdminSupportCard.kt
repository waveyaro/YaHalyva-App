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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import com.example.firebase.SupportConfig
import com.example.firebase.SupportConfigRepository
import kotlinx.coroutines.launch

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
    }

    suspend fun reload() {
        loading = true
        val fresh = SupportConfigRepository.refreshOnce(context)
        applyConfig(fresh)
        loading = false
    }

    LaunchedEffect(Unit) { reload() }

    val draft = SupportConfig(
        enabled = enabled,
        heroBannerEnabled = heroBannerEnabled,
        feedCardEnabled = feedCardEnabled,
        title = title,
        subtitle = subtitle,
        goalLabel = goalLabel,
        goalAmountUah = goalText.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0,
        raisedAmountUah = raisedText.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0,
        currencyLabel = currencyLabel.ifBlank { "₴" },
        paypalEmail = paypalEmail,
        paypalUrl = paypalUrl,
        monobankUrl = monobankUrl,
        cardNumber = cardNumber,
        cardHolder = cardHolder,
        cryptoLabel = cryptoLabel,
        cryptoAddress = cryptoAddress
    )
    val previewProgress = SupportConfigRepository.progressInfo(draft)
    val animatedPreview by animateFloatAsState(
        targetValue = previewProgress.barFraction,
        label = "admin_support_preview"
    )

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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = SupportBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Підтримка проєкту та банер",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = { scope.launch { reload() } },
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
                        val next = (draft.raisedAmountUah + 500.0).coerceAtMost(100_000_000.0)
                        raisedText = next.toLong().toString()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("+500 ₴") }
                OutlinedButton(
                    onClick = {
                        val next = (draft.raisedAmountUah + 1000.0).coerceAtMost(100_000_000.0)
                        raisedText = next.toLong().toString()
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

            Button(
                onClick = {
                    if (saving) return@Button
                    saving = true
                    scope.launch {
                        SupportConfigRepository.saveConfig(context, draft)
                            .onSuccess {
                                applyConfig(it)
                                onShowMessage("Підтримку проєкту збережено")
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
                Text(if (saving) "Збереження…" else "Зберегти підтримку проєкту")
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
