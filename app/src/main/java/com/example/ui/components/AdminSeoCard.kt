package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText

private val SeoTeal = Color(0xFF00897B)
private const val SITEMAP_URL = "https://yahalyva.pp.ua/sitemap.xml"
private const val MERCHANT_FEED_URL = "https://yahalyva.pp.ua/yatech-google-feed.xml"
private const val TECH_CATALOG_URL = "https://yahalyva.pp.ua/tech/index.html"
private const val ROBOTS_URL = "https://yahalyva.pp.ua/robots.txt"
private const val MERCHANT_CENTER_URL = "https://merchants.google.com/"
private const val GSC_SITEMAPS_URL = "https://search.google.com/search-console/sitemaps"
private const val RICH_RESULTS_URL = "https://search.google.com/test/rich-results?url=https%3A%2F%2Fyahalyva.pp.ua%2F"
private const val BING_URL = "https://www.bing.com/webmasters"

@Composable
fun AdminSeoCard(
    language: PortalLanguage,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.yahalyava_og_cover_1798686853633)
    } else {
        null
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_seo_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, SeoTeal.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = SeoTeal,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = PortalText.tr(
                        language,
                        "SEO та індексація Google",
                        "SEO & Google-Indexierung",
                        "SEO & Google Indexing",
                        "SEO ואינדוקס Google",
                        "SEO & indexation Google",
                        "SEO и индексация Google"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            AsyncImage(
                model = R.drawable.yahalyava_og_cover_1798686853633,
                contentDescription = PortalText.tr(
                    language,
                    "Обкладинка YaHalyava для Google і соцмереж",
                    "YaHalyava-Vorschaubild für Google",
                    "YaHalyava preview banner for Google and social",
                    "תמונת תצוגה מקדימה של YaHalyava",
                    "Bannière d'aperçu YaHalyava pour Google",
                    "Обложка YaHalyava для Google и соцсетей"
                ),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1200f / 630f)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(
                text = PortalText.tr(
                    language,
                    "Авто-sitemap.xml (кожні 4 год), Schema.org (Акції, YaTech, Допомога, YaGame), og:image 1200×630 та Android App Links.",
                    "Auto-Sitemap (alle 4 Std.), Schema.org (Deals, YaTech, Hilfe, YaGame), og:image 1200×630 & App Links.",
                    "Auto sitemap.xml (every 4h), Schema.org (Deals, YaTech, Aid, YaGame), og:image 1200×630 & Android App Links.",
                    "מפת אתר אוטומטית (כל 4 שעות), Schema.org, תמונת og:image 1200×630 וקישורי אפליקציה.",
                    "Sitemap auto (toutes les 4h), Schema.org, og:image 1200×630 et App Links.",
                    "Авто-sitemap.xml (каждые 4 ч), Schema.org (Акции, YaTech, Допомога, YaGame), og:image 1200×630 и Android App Links."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeoStatusBadge("sitemap.xml")
                SeoStatusBadge("Merchant XML")
                SeoStatusBadge("/tech/ SEO")
                SeoStatusBadge("Schema.org")
                SeoStatusBadge("og:image")
                SeoStatusBadge("App Links")
                SeoStatusBadge("IndexNow")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        copyText(context, "YaHalyava Sitemap", SITEMAP_URL)
                        onShowMessage(
                            PortalText.tr(
                                language,
                                "Скопійовано sitemap.xml",
                                "sitemap.xml kopiert",
                                "Copied sitemap.xml",
                                "sitemap.xml הועתק",
                                "sitemap.xml copié",
                                "Скопировано sitemap.xml"
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeoTeal),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("seo_copy_sitemap_btn")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("sitemap.xml")
                }

                OutlinedButton(
                    onClick = {
                        copyText(context, "YaTech Merchant XML", MERCHANT_FEED_URL)
                        onShowMessage(
                            PortalText.tr(
                                language,
                                "Скопійовано yatech-google-feed.xml",
                                "yatech-google-feed.xml kopiert",
                                "Copied yatech-google-feed.xml",
                                "yatech-google-feed.xml הועתק",
                                "yatech-google-feed.xml copié",
                                "Скопировано yatech-google-feed.xml"
                            )
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("seo_copy_merchant_btn")
                ) {
                    Text("Merchant XML")
                }

                OutlinedButton(
                    onClick = {
                        copyText(context, "YaHalyava Robots", ROBOTS_URL)
                        onShowMessage(
                            PortalText.tr(
                                language,
                                "Скопійовано robots.txt",
                                "robots.txt kopiert",
                                "Copied robots.txt",
                                "robots.txt הועתק",
                                "robots.txt copié",
                                "Скопировано robots.txt"
                            )
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("seo_copy_robots_btn")
                ) {
                    Text("robots.txt")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeoExternalButton(
                    label = "Merchant Center",
                    url = MERCHANT_CENTER_URL,
                    testTag = "seo_open_merchant_btn",
                    context = context
                )
                SeoExternalButton(
                    label = "YaTech /tech/",
                    url = TECH_CATALOG_URL,
                    testTag = "seo_open_tech_seo_btn",
                    context = context
                )
                SeoExternalButton(
                    label = "Search Console",
                    url = GSC_SITEMAPS_URL,
                    testTag = "seo_open_gsc_btn",
                    context = context
                )
                SeoExternalButton(
                    label = "Rich Results",
                    url = RICH_RESULTS_URL,
                    testTag = "seo_open_rich_btn",
                    context = context
                )
                SeoExternalButton(
                    label = "Bing Webmaster",
                    url = BING_URL,
                    testTag = "seo_open_bing_btn",
                    context = context
                )
            }

            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun SeoStatusBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SeoTeal.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = SeoTeal,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = SeoTeal
            )
        }
    }
}

@Composable
private fun SeoExternalButton(
    label: String,
    url: String,
    testTag: String,
    context: Context
) {
    OutlinedButton(
        onClick = {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        },
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(label)
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}
