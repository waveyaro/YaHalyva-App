package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

private data class UkrainianAdNetworkPreset(
    val id: String,
    val name: String,
    val badge: String,
    val cabinetUrl: String,
    val summaryUk: String,
    val summaryRu: String,
    val summaryEn: String,
    val summaryDe: String,
    val presetAd: AdPlacementEntity
)

private fun ukrainianAdNetworks(): List<UkrainianAdNetworkPreset> = listOf(
    UkrainianAdNetworkPreset(
        id = "salesdoubler",
        name = "SalesDoubler",
        badge = "UA CPA #1",
        cabinetUrl = "https://salesdoubler.pro",
        summaryUk = "Топова українська CPA-мережа (фінанси, e-commerce, доставка, промокоди). Актуальний домен salesdoubler.pro.",
        summaryRu = "Топовая украинская CPA-сеть (финансы, e-commerce, доставка, промокоды). Актуальный домен salesdoubler.pro.",
        summaryEn = "Leading Ukrainian CPA network (fintech, e-commerce, delivery, promo offers). Active domain: salesdoubler.pro.",
        summaryDe = "Führendes ukrainisches CPA-Netzwerk (Finanzen, E-Commerce, Promo-Codes). Aktuelle Domain: salesdoubler.pro.",
        presetAd = AdPlacementEntity(
            id = 0L,
            title = "SalesDoubler UA Partner",
            adType = AdType.TEXT_AD.name,
            slot = AdPlacementSlot.FEED_INLINE.name,
            targetUrl = "https://salesdoubler.pro",
            textHeadline = "🇺🇦 Гарячі знижки та кешбек від партнерів UA",
            textBody = "Вставте ваше партнерське посилання SalesDoubler та отримуйте дохід за кожен перехід і замовлення.",
            textCtaLabel = "Забрати →",
            textAccentColor = "UKRAINE",
            heightDp = 120,
            isActive = true,
            durationUnit = AdDurationUnit.UNLIMITED.name
        )
    ),
    UkrainianAdNetworkPreset(
        id = "admitad_ua",
        name = "Admitad UA",
        badge = "CPA & Купони",
        cabinetUrl = "https://www.admitad.com/ua/",
        summaryUk = "Партнерські програми Rozetka, Comfy, Prom, AliExpress і магазинів ЄС. Ідеально для промокодів YaHalyava.",
        summaryRu = "Партнёрские программы Rozetka, Comfy, Prom, AliExpress и магазинов ЕС. Идеально подходит для промокодов YaHalyava.",
        summaryEn = "Affiliate offers for Rozetka, Comfy, Prom, AliExpress & EU stores. Ideal for YaHalyava promo codes.",
        summaryDe = "Affiliate-Programme für Rozetka, Comfy, AliExpress & EU-Shops. Perfekt für YaHalyava-Gutscheine.",
        presetAd = AdPlacementEntity(
            id = 0L,
            title = "Admitad UA Promo Banner",
            adType = AdType.TEXT_AD.name,
            slot = AdPlacementSlot.HEADER_BANNER.name,
            targetUrl = "https://www.admitad.com/ua/",
            textHeadline = "🔥 Промокоди та знижки до -60% у топ-магазинах",
            textBody = "Замініть посилання на ваш Admitad Deeplink (Rozetka, Comfy, AliExpress або DE-шопи).",
            textCtaLabel = "У магазин →",
            textAccentColor = "CORAL",
            heightDp = 120,
            isActive = true,
            durationUnit = AdDurationUnit.UNLIMITED.name
        )
    ),
    UkrainianAdNetworkPreset(
        id = "mgid_ua",
        name = "MGID",
        badge = "Native Ads UA",
        cabinetUrl = "https://www.mgid.com/uk",
        summaryUk = "Міжнародна нативна рекламна мережа з українським корінням. Сильна заміна AdSense/AdMob для мобільного трафіку.",
        summaryRu = "Международная нативная рекламная сеть с украинскими корнями. Отличная альтернатива AdSense/AdMob для мобильного трафика.",
        summaryEn = "Ukrainian-founded global native ad network. Strong AdSense/AdMob alternative for mobile portals.",
        summaryDe = "Global aktives Native-Ad-Netzwerk mit ukrainischen Wurzeln. Starke Alternative zu AdSense/AdMob.",
        presetAd = AdPlacementEntity(
            id = 0L,
            title = "MGID UA Native Campaign",
            adType = AdType.HTML_CODE.name,
            slot = AdPlacementSlot.FEED_INLINE.name,
            targetUrl = "https://www.mgid.com/uk",
            htmlCode = """
                <div style="font-family:sans-serif;background:linear-gradient(135deg,#0057B7,#003B7E);color:#fff;padding:14px 16px;border-radius:14px;">
                  <div style="font-size:10px;font-weight:700;opacity:0.9;">РЕКЛАМА • ПАРТНЕР UA</div>
                  <div style="font-size:15px;font-weight:800;margin-top:3px;">Кращі пропозиції дня від MGID UA</div>
                  <div style="font-size:12px;opacity:0.92;margin-top:2px;">Вставте пряме посилання кампанії або картинку банера</div>
                  <a href="https://www.mgid.com/uk" style="background:#FFD700;color:#1A1C1E;font-weight:800;">Дивитись →</a>
                </div>
            """.trimIndent(),
            heightDp = 120,
            isActive = true,
            durationUnit = AdDurationUnit.UNLIMITED.name
        )
    ),
    UkrainianAdNetworkPreset(
        id = "admixer_ua",
        name = "Admixer",
        badge = "UA Programmatic",
        cabinetUrl = "https://admixer.ua",
        summaryUk = "Українська программатик-платформа з підтримкою мобільних банерів та прямих угод із брендами України.",
        summaryRu = "Украинская programmatic-платформа с поддержкой мобильных баннеров и прямых размещений от брендов Украины.",
        summaryEn = "Ukrainian programmatic ad platform supporting mobile banners and direct UA brand campaigns.",
        summaryDe = "Ukrainische Programmatic-Plattform für mobile Banner und direkte Markenkampagnen.",
        presetAd = AdPlacementEntity(
            id = 0L,
            title = "Admixer UA Banner",
            adType = AdType.IMAGE_BANNER.name,
            slot = AdPlacementSlot.FEED_INLINE.name,
            imageUri = "drawable:img_ad_banner_de",
            targetUrl = "https://admixer.ua",
            heightDp = 110,
            isActive = true,
            durationUnit = AdDurationUnit.UNLIMITED.name
        )
    ),
    UkrainianAdNetworkPreset(
        id = "promoter_ua",
        name = "Promoter.in.ua",
        badge = "Каталог акцій",
        cabinetUrl = "https://promoter.in.ua",
        summaryUk = "Каталог промоакцій для автоімпорту контенту у YaHalyava (не рекламна мережа для монетизації).",
        summaryRu = "Каталог промоакций для автоимпорта контента в YaHalyava (не рекламная сеть для монетизации).",
        summaryEn = "Ukrainian promo directory used for content auto-sync (not an ad monetization network).",
        summaryDe = "Ukrainisches Promo-Verzeichnis für den automatischen Import (kein Werbenetzwerk).",
        presetAd = AdPlacementEntity(
            id = 0L,
            title = "Promoter.in.ua x YaHalyava",
            adType = AdType.TEXT_AD.name,
            slot = AdPlacementSlot.DETAIL_BOTTOM.name,
            targetUrl = "https://promoter.in.ua",
            textHeadline = "🇺🇦 Свіжі українські промоакції на Promoter.in.ua",
            textBody = "Додайте свою реферальну або промо-мітку у Target URL.",
            textCtaLabel = "Відкрити →",
            textAccentColor = "UKRAINE",
            heightDp = 110,
            isActive = true,
            durationUnit = AdDurationUnit.UNLIMITED.name
        )
    )
)

@Composable
fun UkrainianAdNetworksCard(
    language: PortalLanguage,
    onCreatePresetAd: (AdPlacementEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val networks = remember { ukrainianAdNetworks() }
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, UkraineBlue.copy(alpha = 0.45f)),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("ukrainian_ad_networks_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = UkraineBlue
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = UkraineGold,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Українські рекламні мережі (поки вимкнений Google Ads)",
                                de = "Ukrainische Werbenetzwerke (solange Google Ads aus ist)",
                                en = "Ukrainian Ad Networks (While Google Ads Is Off)",
                                he = "רשתות פרסום אוקראיניות (חלופה זמנית ל-Google Ads)",
                                fr = "Réseaux pub ukrainiens (en attendant Google Ads)",
                                ru = "Украинские рекламные сети (пока отключён Google Ads)"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Підключіть CPA/партнерки за 1 хв — банери оновляться у всіх через хмару без нового APK.",
                                de = "CPA-/Partnerlinks in 1 Min. verbinden — Live-Update für alle Nutzer per Cloud.",
                                en = "Connect CPA/affiliate links in 1 min — pushes live to all users via cloud OTA.",
                                he = "חברו קישורי שותפים בדקה — מתעדכן אוטומטית אצל כל המשתמשים.",
                                fr = "Connectez vos liens CPA en 1 min — mise à jour cloud instantanée.",
                                ru = "Подключите CPA/партнёрки за 1 минуту — баннеры обновятся у всех пользователей через облако."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_ua_ad_networks_button")
                ) {
                    Text(
                        text = if (expanded) {
                            PortalText.tr(language, "Згорнути", "Weniger", "Hide", "הסתר", "Masquer", "Свернуть")
                        } else {
                            PortalText.tr(language, "Обрати (${networks.size})", "Auswählen (${networks.size})", "Browse (${networks.size})", "בחר (${networks.size})", "Choisir (${networks.size})", "Выбрать (${networks.size})")
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = EmeraldSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Google AdSense (ca-pub-9602366387367665) підключено на сайті yahalyva.pp.ua (+ ads.txt). У Android-додатку веб-скрипти (<script>) не виконуються — для реклами Google у APK потрібен AdMob App ID, а зараз використовуйте прямі CPA-посилання нижче.",
                                    de = "Google AdSense (ca-pub-9602366387367665) ist auf yahalyva.pp.ua (+ ads.txt) aktiv. Web-<script>-Tags laufen nicht in Android — für die App ist AdMob erforderlich, bis dahin CPA-Links nutzen.",
                                    en = "Google AdSense (ca-pub-9602366387367665) is connected on yahalyva.pp.ua (+ ads.txt). Web <script> tags don't run inside native Android cards (requires AdMob App ID) — use direct CPA links below in the app.",
                                    he = "Google AdSense (ca-pub-9602366387367665) מחובר באתר yahalyva.pp.ua (+ ads.txt). באפליקציית אנדרואיד נדרש AdMob App ID — בינתיים השתמשו בקישורי CPA למטה.",
                                    fr = "Google AdSense (ca-pub-9602366387367665) est actif sur yahalyva.pp.ua (+ ads.txt). Dans Android natif, AdMob est requis — utilisez les liens CPA ci-dessous.",
                                    ru = "Google AdSense (ca-pub-9602366387367665) подключён на сайте yahalyva.pp.ua (+ ads.txt). В Android-приложении веб-скрипты (<script>) не выполняются — для Google-рекламы внутри APK нужен AdMob App ID, а пока используйте CPA-ссылки ниже."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    networks.forEachIndexed { index, network ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = network.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = UkraineBlue.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = network.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = UkraineBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            val description = when (language) {
                                PortalLanguage.UK -> network.summaryUk
                                PortalLanguage.DE -> network.summaryDe
                                PortalLanguage.EN, PortalLanguage.HE, PortalLanguage.FR -> network.summaryEn
                                PortalLanguage.RU -> network.summaryRu
                            }
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { openExternalUrlSafely(context, network.cabinetUrl) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("ua_network_site_${network.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = stringResource(R.string.cd_open_partner_cabinet),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = PortalText.tr(language, "Кабінет", "Webseite", "Website", "אתר", "Site", "Кабинет"),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                FilledTonalButton(
                                    onClick = { onCreatePresetAd(network.presetAd) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = CoralPrimary.copy(alpha = 0.14f),
                                        contentColor = CoralPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("ua_network_connect_${network.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddLink,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = PortalText.tr(language, "Підключити", "Verbinden", "Connect", "חבר", "Connecter", "Подключить"),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
