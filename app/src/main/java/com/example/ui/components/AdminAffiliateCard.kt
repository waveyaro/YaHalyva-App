package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.firebase.AffiliateConfig
import com.example.firebase.AffiliatePartner
import com.example.firebase.AffiliateSale
import com.example.firebase.DealVoteStats
import com.example.firebase.GrowthAffiliateRepository
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import kotlinx.coroutines.launch

@Composable
fun AdminAffiliateCard(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loading by remember { mutableStateOf(false) }
    var config by remember { mutableStateOf(AffiliateConfig()) }
    var partners by remember { mutableStateOf<List<AffiliatePartner>>(emptyList()) }
    var sales by remember { mutableStateOf<List<AffiliateSale>>(emptyList()) }
    var clicksByRef by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var flaggedDeals by remember { mutableStateOf<List<DealVoteStats>>(emptyList()) }

    var cfgEnabled by remember { mutableStateOf(false) }
    var cfgDefaultPct by remember { mutableStateOf("0") }
    var cfgDays by remember { mutableStateOf("30") }
    var cfgNote by remember { mutableStateOf("") }

    var selectedPartner by remember { mutableStateOf<AffiliatePartner?>(null) }
    var saleTitle by remember { mutableStateOf("") }
    var saleBrand by remember { mutableStateOf("") }
    var saleSku by remember { mutableStateOf("") }
    var saleOrderUah by remember { mutableStateOf("") }
    var saleStatus by remember { mutableStateOf("APPROVED") }
    var saleNote by remember { mutableStateOf("") }

    suspend fun reload() {
        loading = true
        val cfg = GrowthAffiliateRepository.fetchAffiliateConfig(context, force = true)
        config = cfg
        cfgEnabled = cfg.enabled
        cfgDefaultPct = cfg.defaultPercent.toString()
        cfgDays = cfg.attributionDays.toString()
        cfgNote = cfg.payoutNote
        GrowthAffiliateRepository.adminListPartners(context).onSuccess {
            partners = it
            if (selectedPartner == null && it.isNotEmpty()) selectedPartner = it.first()
        }
        GrowthAffiliateRepository.adminListSales(context).onSuccess { sales = it }
        clicksByRef = GrowthAffiliateRepository.adminListClicksByRef(context)
        flaggedDeals = GrowthAffiliateRepository.fetchAllVoteStats(context)
            .filter { it.expiredCount >= 2 }
        loading = false
    }

    LaunchedEffect(Unit) { reload() }

    val totalPending = partners.sumOf { it.pendingUah }
    val totalApproved = partners.sumOf { it.approvedUah }
    val totalPaid = partners.sumOf { it.paidOutUah }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_affiliate_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = EmeraldSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        "Партнерка YaTech % (0–100%)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    IconButton(onClick = { scope.launch { reload() } }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Оновити")
                    }
                    IconButton(onClick = { GrowthAffiliateRepository.sharePartnerCsvReport(context, partners, sales) }) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = "Експорт CSV")
                    }
                }
            }

            if (loading) {
                Text("Завантаження партнерських даних…", style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMoneyBadge("Партнерів", "${partners.size}", Modifier.weight(1f))
                AdminMoneyBadge("Очікує", GrowthAffiliateRepository.formatUah(totalPending), Modifier.weight(1f))
                AdminMoneyBadge("Борг", GrowthAffiliateRepository.formatUah(totalApproved), Modifier.weight(1f))
                AdminMoneyBadge("Виплач.", GrowthAffiliateRepository.formatUah(totalPaid), Modifier.weight(1f))
            }

            HorizontalDivider()
            Text("Глобальні налаштування", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Програма увімкнена")
                Switch(checked = cfgEnabled, onCheckedChange = { cfgEnabled = it })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cfgDefaultPct,
                    onValueChange = { cfgDefaultPct = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                    label = { Text("Базовий % (0–100)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cfgDays,
                    onValueChange = { cfgDays = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Днів (1–90)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = cfgNote,
                onValueChange = { cfgNote = it.take(360) },
                label = { Text("Примітка для партнерів (умови виплат)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    scope.launch {
                        val pct = (cfgDefaultPct.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
                        val days = (cfgDays.toIntOrNull() ?: 30).coerceIn(1, 90)
                        GrowthAffiliateRepository.adminSaveAffiliateConfig(context, cfgEnabled, pct, days, cfgNote)
                            .onSuccess {
                                config = it
                                onShowMessage("Ставку $pct% збережено")
                            }
                            .onFailure { onShowMessage("Помилка збереження налаштувань") }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_save_aff_config")
            ) { Text("Зберегти глобальну ставку") }

            HorizontalDivider()
            Text("Зареєстровані партнери (${partners.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (partners.isEmpty()) {
                Text(
                    "Партнерів ще немає. Вони з'являться тут після відкриття кабінету «Заробіток YaTech».",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                partners.forEach { p ->
                    PartnerRateRow(
                        partner = p,
                        clicks = clicksByRef[p.refCode] ?: p.clicksCount,
                        defaultConfig = config,
                        onSave = { useCustom, pct, enabled ->
                            scope.launch {
                                GrowthAffiliateRepository.adminUpdatePartnerRate(context, p, useCustom, pct, enabled)
                                    .onSuccess {
                                        onShowMessage("Ставку для ${p.refCode} оновлено")
                                        reload()
                                    }
                                    .onFailure { onShowMessage("Помилка оновлення ставки") }
                            }
                        }
                    )
                }
            }

            if (partners.isNotEmpty()) {
                HorizontalDivider()
                Text("Додати / підтвердити продаж YaTech", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    partners.forEach { p ->
                        FilterChip(
                            selected = selectedPartner?.userId == p.userId,
                            onClick = { selectedPartner = p },
                            label = { Text(p.refCode) }
                        )
                    }
                }
                val sp = selectedPartner ?: partners.first()
                val effRate = GrowthAffiliateRepository.effectiveRate(sp, config)
                val orderNum = saleOrderUah.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val previewComm = GrowthAffiliateRepository.roundMoney(orderNum * effRate / 100.0)

                OutlinedTextField(
                    value = saleTitle,
                    onValueChange = { saleTitle = it.take(180) },
                    label = { Text("Товар / замовлення YaTech") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = saleBrand,
                        onValueChange = { saleBrand = it.take(80) },
                        label = { Text("Бренд") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = saleSku,
                        onValueChange = { saleSku = it.take(64) },
                        label = { Text("SKU") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = saleOrderUah,
                    onValueChange = { saleOrderUah = it.filter { c -> c.isDigit() || c == '.' }.take(10) },
                    label = { Text("Сума замовлення (₴) • Комісія ${effRate}% = ${GrowthAffiliateRepository.formatUah(previewComm)}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PENDING" to "Очікує", "APPROVED" to "Нарахувати", "PAID" to "Виплачено").forEach { (st, label) ->
                        FilterChip(
                            selected = saleStatus == st,
                            onClick = { saleStatus = st },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = saleNote,
                    onValueChange = { saleNote = it.take(280) },
                    label = { Text("Примітка (номер замовлення / коментар)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        scope.launch {
                            GrowthAffiliateRepository.adminCreateSale(
                                context = context,
                                partner = sp,
                                itemTitle = saleTitle,
                                brandName = saleBrand,
                                sku = saleSku,
                                orderAmountUah = orderNum,
                                commissionPercent = effRate,
                                status = saleStatus,
                                buyerNote = saleNote
                            ).onSuccess {
                                saleTitle = ""
                                saleBrand = ""
                                saleSku = ""
                                saleOrderUah = ""
                                saleNote = ""
                                onShowMessage("Продаж проведено (${GrowthAffiliateRepository.formatUah(it.commissionAmountUah)})")
                                reload()
                            }.onFailure { onShowMessage("Помилка проведення продажу") }
                        }
                    },
                    enabled = orderNum > 0.0,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_add_aff_sale")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Записати продаж і нарахувати %")
                }
            }

            if (sales.isNotEmpty()) {
                HorizontalDivider()
                Text("Журнал продажів (${sales.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                sales.take(20).forEach { s ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${s.refCode} • ${s.itemTitle}", fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${GrowthAffiliateRepository.formatUah(s.orderAmountUah)} × ${s.commissionPercent}% = ${GrowthAffiliateRepository.formatUah(s.commissionAmountUah)} [${s.status}]",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSecondary
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (s.status != "APPROVED") {
                                    OutlinedButton(
                                        onClick = { scope.launch { GrowthAffiliateRepository.adminUpdateSaleStatus(context, s, "APPROVED"); reload() } },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) { Text("Нарахувати") }
                                }
                                if (s.status != "PAID") {
                                    OutlinedButton(
                                        onClick = { scope.launch { GrowthAffiliateRepository.adminUpdateSaleStatus(context, s, "PAID"); reload() } },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) { Text("Виплачено") }
                                }
                                if (s.status != "CANCELLED") {
                                    OutlinedButton(
                                        onClick = { scope.launch { GrowthAffiliateRepository.adminUpdateSaleStatus(context, s, "CANCELLED"); reload() } },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) { Text("Скасувати") }
                                }
                            }
                        }
                    }
                }
            }

            if (flaggedDeals.isNotEmpty()) {
                HorizontalDivider()
                Text("Скарги на неактуальні акції (${flaggedDeals.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                flaggedDeals.take(10).forEach { d ->
                    Text(
                        "• ${d.dealTitle.ifBlank { d.dealKey }} — Працює: ${d.worksCount}, Закінч.: ${d.expiredCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PartnerRateRow(
    partner: AffiliatePartner,
    clicks: Long,
    defaultConfig: AffiliateConfig,
    onSave: (Boolean, Double?, Boolean) -> Unit
) {
    var useCustom by remember(partner.userId, partner.useCustomPercent) { mutableStateOf(partner.useCustomPercent) }
    var pctText by remember(partner.userId, partner.customPercent) {
        mutableStateOf((partner.customPercent ?: defaultConfig.defaultPercent).toString())
    }
    var enabled by remember(partner.userId, partner.partnerEnabled) { mutableStateOf(partner.partnerEnabled) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${partner.displayName.ifBlank { "Партнер" }} (${partner.refCode})",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Кліків: $clicks • Замовл.: ${partner.ordersCount} • До виплати: ${GrowthAffiliateRepository.formatUah(partner.approvedUah)} • Випл.: ${GrowthAffiliateRepository.formatUah(partner.paidOutUah)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (partner.payoutContact.isNotBlank()) {
                        Text("Контакт: ${partner.payoutContact}", style = MaterialTheme.typography.labelSmall, color = EmeraldSecondary)
                    }
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = useCustom,
                    onClick = { useCustom = !useCustom },
                    label = { Text(if (useCustom) "Особистий %" else "Загальний %") }
                )
                OutlinedTextField(
                    value = pctText,
                    onValueChange = { pctText = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                    enabled = useCustom,
                    label = { Text("0–100%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(100.dp)
                )
                Button(
                    onClick = {
                        val p = pctText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                        onSave(useCustom, if (useCustom) p else null, enabled)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("OK") }
            }
        }
    }
}

@Composable
private fun AdminMoneyBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
