package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.example.data.model.PortalLanguage
import com.example.firebase.ManualBanEntry
import com.example.firebase.SecurityAuditEntry
import com.example.firebase.SecurityConfig
import com.example.firebase.SecurityShieldRepository
import com.example.firebase.VisitorLogEntry
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun AdminSecurityCard(
    language: PortalLanguage,
    googleEmail: String,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isAdmin = googleEmail.equals("waveyaro@gmail.com", ignoreCase = true)

    var cfg by remember { mutableStateOf(SecurityConfig()) }
    var countriesText by remember { mutableStateOf("RU,BY") }
    var blockMsgText by remember { mutableStateOf(SecurityConfig().blockMessage) }
    var logs by remember { mutableStateOf<List<VisitorLogEntry>>(emptyList()) }
    var bans by remember { mutableStateOf<List<ManualBanEntry>>(emptyList()) }
    var audit by remember { mutableStateOf<List<SecurityAuditEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var showAudit by remember { mutableStateOf(false) }
    var filterMode by remember { mutableStateOf("ALL") }
    var search by remember { mutableStateOf("") }

    var banKind by remember { mutableStateOf("IP") }
    var banValue by remember { mutableStateOf("") }
    var banReason by remember { mutableStateOf("") }

    fun refresh() {
        if (!isAdmin) return
        scope.launch {
            loading = true
            val c = SecurityShieldRepository.getConfig(context)
            cfg = c
            countriesText = c.blockedCountries
            blockMsgText = c.blockMessage
            SecurityShieldRepository.listVisitorLogs(context, 120).onSuccess { logs = it }
            SecurityShieldRepository.listManualBans(context).onSuccess { bans = it }
            SecurityShieldRepository.listAudit(context, 50).onSuccess { audit = it }
            loading = false
        }
    }

    LaunchedEffect(isAdmin, expanded) {
        if (isAdmin && expanded && logs.isEmpty()) refresh()
    }

    val filteredLogs = remember(logs, filterMode, search) {
        val q = search.trim().lowercase()
        logs.filter { l ->
            when (filterMode) {
                "GUEST" -> if (l.isRegistered) return@filter false
                "REG" -> if (!l.isRegistered) return@filter false
                "BLOCKED" -> if (!l.wasBlocked) return@filter false
            }
            if (q.isEmpty()) true
            else listOf(
                l.ip, l.countryCode, l.countryName, l.city, l.isp, l.asn,
                l.email, l.phone, l.deviceId, l.deviceLabel, l.eventType
            ).joinToString(" ").lowercase().contains(q)
        }
    }

    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayCount = logs.count { it.createdAtMillis >= todayStart }
    val guestCount = logs.count { !it.isRegistered }
    val blockedCount = logs.count { it.wasBlocked }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_security_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = EmeraldSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Центр безпеки та відвідувачі",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAdmin) {
                                "Сьогодні: $todayCount • Гостей: $guestCount • Блок: $blockedCount • Банів: ${bans.size}"
                            } else {
                                "Увійдіть через Google waveyaro@gmail.com вище"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("admin_security_toggle_btn")
                ) {
                    Text(if (expanded) "Згорнути" else "Відкрити")
                }
            }

            if (expanded) {
                if (!isAdmin) {
                    Text(
                        text = "Для доступу до журналу IP, країн, блокувань та експорту для кіберполіції потрібен верифікований вхід Google waveyaro@gmail.com.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Записувати всіх відвідувачів", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = cfg.loggingEnabled,
                            onCheckedChange = { cfg = cfg.copy(loggingEnabled = it) },
                            modifier = Modifier.testTag("sec_switch_logging")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Блокувати вибрані країни", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = cfg.countryBlockEnabled,
                            onCheckedChange = { cfg = cfg.copy(countryBlockEnabled = it) },
                            modifier = Modifier.testTag("sec_switch_country")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Повноекранний екран блоку", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = cfg.fullScreenBlock,
                            onCheckedChange = { cfg = cfg.copy(fullScreenBlock = it) },
                            modifier = Modifier.testTag("sec_switch_fullscreen")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Пропускати Googlebot (SEO)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = cfg.allowSearchBots,
                            onCheckedChange = { cfg = cfg.copy(allowSearchBots = it) },
                            modifier = Modifier.testTag("sec_switch_bots")
                        )
                    }

                    Text("Країни блокування (ISO-коди):", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val activeList = SecurityShieldRepository.normalizeCountries(countriesText).split(",").filter { it.isNotBlank() }
                        listOf("RU", "BY", "IR", "KP").forEach { cc ->
                            val selected = activeList.contains(cc)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val next = activeList.toMutableList()
                                    if (selected) next.remove(cc) else next.add(cc)
                                    countriesText = next.joinToString(",")
                                },
                                label = { Text(cc) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = countriesText,
                        onValueChange = { countriesText = it.uppercase() },
                        label = { Text("Список країн (напр. RU,BY)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = blockMsgText,
                        onValueChange = { blockMsgText = it },
                        label = { Text("Текст на екрані блокування") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    SecurityShieldRepository.saveConfig(
                                        context,
                                        cfg.copy(blockedCountries = countriesText, blockMessage = blockMsgText)
                                    ).onSuccess {
                                        cfg = it
                                        onShowMessage("✓ Налаштування безпеки збережено")
                                    }.onFailure {
                                        onShowMessage("Помилка: ${it.message}")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier.testTag("sec_save_config_btn")
                        ) {
                            Text("Зберегти")
                        }
                        OutlinedButton(onClick = { refresh() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Оновити", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (loading) "..." else "Оновити")
                        }
                    }

                    // Manual IP / Device ban form
                    Text("Ручний бан IP / пристрою", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("IP", "DEVICE", "ACCOUNT").forEach { k ->
                            FilterChip(
                                selected = banKind == k,
                                onClick = { banKind = k },
                                label = { Text(k) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = banValue,
                        onValueChange = { banValue = it },
                        label = { Text("IP, ID пристрою або email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = banReason,
                        onValueChange = { banReason = it },
                        label = { Text("Причина (бот, троль, шахрай)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                val until = System.currentTimeMillis() + 30L * 86_400_000L
                                SecurityShieldRepository.addManualBan(context, banKind, banValue, until, banReason)
                                    .onSuccess {
                                        banValue = ""
                                        banReason = ""
                                        onShowMessage("✓ Додано у блок на 30 дн.")
                                        refresh()
                                    }
                                    .onFailure { onShowMessage("Помилка: ${it.message}") }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Заблокувати (30 дн.)")
                    }

                    if (bans.isNotEmpty()) {
                        bans.take(10).forEach { b ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("[${b.kind}] ${b.rawValue}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        if (b.reason.isNotBlank()) Text(b.reason, style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = {
                                        scope.launch {
                                            SecurityShieldRepository.removeManualBan(context, b)
                                                .onSuccess {
                                                    onShowMessage("✓ Блок знято")
                                                    refresh()
                                                }
                                        }
                                    }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Зняти блок", modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Visitor logs & Cyberpolice export
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Журнал (${filteredLogs.size}/${logs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = {
                                SecurityShieldRepository.shareCyberpoliceReport(context, filteredLogs, asJson = false)
                                scope.launch { SecurityShieldRepository.logAudit(context, "EXPORT_REPORT", "TXT", "${filteredLogs.size} records") }
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("TXT")
                            }
                            TextButton(onClick = {
                                SecurityShieldRepository.shareCyberpoliceReport(context, filteredLogs, asJson = true)
                                scope.launch { SecurityShieldRepository.logAudit(context, "EXPORT_REPORT", "JSON", "${filteredLogs.size} records") }
                            }) {
                                Text("JSON")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ALL" to "Всі", "GUEST" to "Гості", "REG" to "Акаунти", "BLOCKED" to "Блок").forEach { (k, lbl) ->
                            FilterChip(selected = filterMode == k, onClick = { filterMode = k }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Пошук: IP, країна, ISP, email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (filteredLogs.isEmpty()) {
                        Text(
                            text = if (loading) "Завантаження журналу..." else "Записів поки немає.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        filteredLogs.take(25).forEach { l ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (l.wasBlocked) CoralPrimary.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${l.countryCode.ifBlank { "??" }} ${l.city.ifBlank { l.countryName }} • ${l.ip.ifBlank { "—" }} • ${l.platform}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${SecurityShieldRepository.formatKyivTime(l.createdAtMillis)} • ${l.eventType}${if (l.wasBlocked) " [БЛОК]" else ""}${if (l.isProxyHint) " [VPN?]" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (l.wasBlocked) CoralPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "ISP: ${listOf(l.isp, l.asn).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "—" }} | ${l.deviceLabel}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        text = if (l.isRegistered) "Акаунт: ${l.email.ifBlank { l.phone.ifBlank { l.displayName } }}" else "Гість (без реєстрації)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (l.ip.isNotBlank()) {
                                            TextButton(onClick = {
                                                scope.launch {
                                                    SecurityShieldRepository.addManualBan(
                                                        context, "IP", l.ip,
                                                        System.currentTimeMillis() + 30L * 86_400_000L,
                                                        "Блокування з журналу безпеки"
                                                    ).onSuccess {
                                                        onShowMessage("✓ IP ${l.ip} заблоковано")
                                                        refresh()
                                                    }
                                                }
                                            }) { Text("Бан IP") }
                                        }
                                        TextButton(onClick = {
                                            SecurityShieldRepository.shareCyberpoliceReport(context, listOf(l), asJson = false)
                                        }) { Text("Довідка TXT") }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Аудит адміна (${audit.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showAudit = !showAudit }) {
                            Text(if (showAudit) "Сховати" else "Показати")
                        }
                    }
                    if (showAudit) {
                        audit.take(15).forEach { a ->
                            Text(
                                text = "• ${a.action} | ${a.target} | ${a.platform} ${SecurityShieldRepository.formatKyivTime(a.createdAtMillis)}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
