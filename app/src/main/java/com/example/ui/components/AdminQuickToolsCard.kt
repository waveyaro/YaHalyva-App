package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText

private data class AdminQuickToolLink(
    val key: String,
    val emoji: String,
    val label: String,
    val url: String
)

private val ADMIN_QUICK_TOOLS = listOf(
    AdminQuickToolLink("canva", "\uD83C\uDFA8", "Canva", "https://www.canva.com/"),
    AdminQuickToolLink("capcut", "\uD83C\uDFAC", "CapCut", "https://www.capcut.com/"),
    AdminQuickToolLink("squoosh", "\u26A1", "Squoosh", "https://squoosh.app/"),
    AdminQuickToolLink("removebg", "\u2702\uFE0F", "Remove.bg", "https://www.remove.bg/"),
    AdminQuickToolLink("virustotal", "\uD83D\uDEE1\uFE0F", "VirusTotal", "https://www.virustotal.com/"),
    AdminQuickToolLink("urlscan", "\uD83D\uDD0D", "URLScan.io", "https://urlscan.io/"),
    AdminQuickToolLink("search_console", "\uD83D\uDD0E", "Search Console", "https://search.google.com/search-console"),
    AdminQuickToolLink("bing_webmaster", "\uD83C\uDF10", "Bing Webmaster", "https://www.bing.com/webmasters"),
    AdminQuickToolLink("uptimerobot", "\uD83D\uDFE2", "UptimeRobot", "https://dashboard.uptimerobot.com/monitors"),
    // Microsoft Clarity (rollback 13-52)
    AdminQuickToolLink("clarity_web", "\uD83D\uDCCA", "Clarity Web", "https://clarity.microsoft.com/projects/view/zx1a2awawi/"),
    AdminQuickToolLink("clarity_app", "\uD83D\uDCF1", "Clarity App", "https://clarity.microsoft.com/projects/view/zx1p995pms/"),
    AdminQuickToolLink("rss", "\uD83D\uDCE1", "RSS", "https://yahalyva.pp.ua/rss.xml"),
    AdminQuickToolLink("telegram", "\u2708\uFE0F", "@yahalyavaua", "https://t.me/yahalyavaua")
)

/**
 * Compact Admin-only shortcuts card for free design, SEO, monitoring, and Telegram tools.
 * Completely isolated and visible only inside the authenticated Admin Settings tab.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminQuickToolsCard(
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_quick_tools_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = PortalText.tr(
                    language,
                    uk = "\uD83E\uDDF0 Інструменти адміна",
                    de = "\uD83E\uDDF0 Admin-Werkzeuge",
                    en = "\uD83E\uDDF0 Admin Tools",
                    he = "\uD83E\uDDF0 כלי מנהל",
                    fr = "\uD83E\uDDF0 Outils admin",
                    ru = "\uD83E\uDDF0 Инструменты админа"
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = PortalText.tr(
                    language,
                    uk = "Бажаний розмір банера: 1200×630 (JPG / WebP до 300 КБ). Видно лише адміну.",
                    de = "Empfohlene Bannergröße: 1200×630 (JPG / WebP bis 300 KB). Nur für Admins.",
                    en = "Recommended banner size: 1200×630 (JPG / WebP up to 300 KB). Admin-only.",
                    he = "גודל באנר מומלץ: 1200×630 (עד 300 KB). למנהל בלבד.",
                    fr = "Format recommandé : 1200×630 (JPG / WebP, max 300 Ko). Admin uniquement.",
                    ru = "Рекомендуемый размер баннера: 1200×630 (JPG / WebP до 300 КБ). Видно только админу."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ADMIN_QUICK_TOOLS.forEach { tool ->
                    OutlinedButton(
                        onClick = { openExternalUrlSafely(context, tool.url) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_tool_${tool.key}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = tool.emoji, fontSize = 14.sp)
                            Text(
                                text = tool.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.size(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = tool.url,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
