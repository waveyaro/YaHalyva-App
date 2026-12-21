package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdFeedConfig
import com.example.data.model.AdMixMode
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoogleAdSettingsCard(
    config: AdFeedConfig,
    language: PortalLanguage,
    onSaveConfig: (AdFeedConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var enabled by remember(config) { mutableStateOf(config.googleAdsEnabled) }
    var feedInterval by remember(config) { mutableIntStateOf(config.feedInterval) }
    var mixMode by remember(config) { mutableStateOf(config.mixMode) }
    var maxGoogle by remember(config) { mutableIntStateOf(config.maxGoogleInFeed) }
    var androidNativeId by remember(config) { mutableStateOf(config.androidNativeUnitId) }
    var webInFeedSlot by remember(config) { mutableStateOf(config.webInFeedSlotId) }
    var webDetailSlot by remember(config) { mutableStateOf(config.webDetailSlotId) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("google_ad_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = PortalText.tr(
                    language,
                    uk = "Реклама Google (AdMob / AdSense)",
                    de = "Google-Werbung (AdMob / AdSense)",
                    en = "Google Ads (AdMob / AdSense)",
                    he = "פרסום Google (AdMob / AdSense)",
                    fr = "Publicités Google (AdMob / AdSense)",
                    ru = "Реклама Google (AdMob / AdSense)"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Показувати рекламу Google",
                        de = "Google-Anzeigen aktivieren",
                        en = "Show Google ads",
                        he = "הצגת מודעות Google",
                        fr = "Afficher les annonces Google",
                        ru = "Показывать рекламу Google"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    modifier = Modifier.testTag("google_ads_enabled_switch")
                )
            }

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Крок показу у стрічці (через скільки акцій)",
                    de = "Abstand im Feed (alle N Deals)",
                    en = "Feed spacing (every N posts)",
                    he = "מרווח בפיד (כל N פוסטים)",
                    fr = "Fréquence dans le fil (tous les N posts)",
                    ru = "Шаг показа в ленте (через сколько акций)"
                ),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(2, 3, 4, 5, 6).forEach { step ->
                    FilterChip(
                        selected = feedInterval == step,
                        onClick = { feedInterval = step },
                        label = { Text("$step") },
                        modifier = Modifier.testTag("ad_interval_chip_$step")
                    )
                }
            }

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Режим поєднання зі своєю рекламою",
                    de = "Kombination mit eigenen Bannern",
                    en = "Mixing with your own banners",
                    he = "שילוב עם באנרים משלך",
                    fr = "Mélange avec vos bannières",
                    ru = "Режим сочетания со своей рекламой"
                ),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = mixMode == AdMixMode.ALTERNATE,
                    onClick = { mixMode = AdMixMode.ALTERNATE },
                    label = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Чергувати",
                                de = "Abwechseln",
                                en = "Alternate",
                                he = "לסירוגין",
                                fr = "Alterner",
                                ru = "Чередовать"
                            )
                        )
                    },
                    modifier = Modifier.testTag("ad_mix_alternate_chip")
                )
                FilterChip(
                    selected = mixMode == AdMixMode.OWN_FIRST,
                    onClick = { mixMode = AdMixMode.OWN_FIRST },
                    label = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Своя спочатку",
                                de = "Eigene zuerst",
                                en = "Own first",
                                he = "שלי קודם",
                                fr = "Les miennes d'abord",
                                ru = "Своя сначала"
                            )
                        )
                    },
                    modifier = Modifier.testTag("ad_mix_own_first_chip")
                )
            }

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Макс. блоків Google у стрічці",
                    de = "Max. Google-Blöcke im Feed",
                    en = "Max Google blocks in feed",
                    he = "מקסימום בלוקים של Google",
                    fr = "Max blocs Google dans le fil",
                    ru = "Макс. блоков Google в ленте"
                ),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(2, 3, 4, 6).forEach { cap ->
                    FilterChip(
                        selected = maxGoogle == cap,
                        onClick = { maxGoogle = cap },
                        label = { Text("$cap") },
                        modifier = Modifier.testTag("ad_max_google_chip_$cap")
                    )
                }
            }

            OutlinedTextField(
                value = androidNativeId,
                onValueChange = { androidNativeId = it },
                label = { Text("AdMob Native Unit ID (optional)") },
                placeholder = { Text("ca-app-pub-.../...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admob_native_unit_input")
            )
            OutlinedTextField(
                value = webInFeedSlot,
                onValueChange = { webInFeedSlot = it.filter(Char::isDigit).take(24) },
                label = { Text("AdSense In-Feed Slot ID (optional)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("adsense_infeed_slot_input")
            )
            OutlinedTextField(
                value = webDetailSlot,
                onValueChange = { webDetailSlot = it.filter(Char::isDigit).take(24) },
                label = { Text("AdSense Detail Slot ID (optional)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("adsense_detail_slot_input")
            )

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Поки Native / Slot ID порожні, додаток використовує поточний банерний ID AdMob, а сайт не малює порожні рамки.",
                    de = "Solange optionale IDs leer sind, nutzt die App den aktuellen Banner-ID-Fallback.",
                    en = "While optional IDs are blank, Android reuses your current banner ID and the site skips empty boxes.",
                    he = "כאשר המזהים ריקים, האפליקציה משתמשת בבאנר הקיים.",
                    fr = "Si les IDs optionnels sont vides, l'app réutilise votre bannière actuelle.",
                    ru = "Пока опциональные ID пустые, приложение использует текущий банерный ID AdMob, а сайт не рисует пустые рамки."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    onSaveConfig(
                        AdFeedConfig(
                            googleAdsEnabled = enabled,
                            feedInterval = feedInterval,
                            mixMode = mixMode,
                            maxGoogleInFeed = maxGoogle,
                            androidNativeUnitId = androidNativeId,
                            webInFeedSlotId = webInFeedSlot,
                            webDetailSlotId = webDetailSlot
                        ).normalized()
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_google_ad_settings_button")
            ) {
                Text(
                    PortalText.tr(
                        language,
                        uk = "Зберегти налаштування реклами",
                        de = "Anzeigeneinstellungen speichern",
                        en = "Save ad settings",
                        he = "שמור הגדרות פרסום",
                        fr = "Enregistrer les réglages pub",
                        ru = "Сохранить настройки рекламы"
                    )
                )
            }
        }
    }
}
