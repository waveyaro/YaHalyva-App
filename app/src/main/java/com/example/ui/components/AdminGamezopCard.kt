package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PortalLanguage
import com.example.data.model.YaGameConfig
import com.example.ui.PortalText

@Composable
fun AdminGamezopCard(
    config: YaGameConfig,
    language: PortalLanguage,
    onSaveConfig: (YaGameConfig) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(config.gamezopEnabled) }
    var urlInput by remember { mutableStateOf(config.gamezopUrl) }
    var titleInput by remember { mutableStateOf(config.gamezopTitle) }

    LaunchedEffect(config) {
        enabled = config.gamezopEnabled
        urlInput = config.gamezopUrl
        titleInput = config.gamezopTitle
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "YaGame / Gamezop (прихований слот)",
                        de = "YaGame / Gamezop (versteckter Slot)",
                        en = "YaGame / Gamezop (hidden partner slot)",
                        he = "YaGame / Gamezop (משבצת שותפים מוסתרת)",
                        fr = "YaGame / Gamezop (bloc partenaire masqué)",
                        ru = "YaGame / Gamezop (скрытый слот)"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Поки заявка Gamezop на перевірці, тримайте перемикач вимкненим — користувачі бачитимуть лише вашу гру. Після схвалення вставте партнерське HTTPS-посилання та увімкніть.",
                    de = "Solange Gamezop geprüft wird, Schalter auslassen. Nach Genehmigung HTTPS-Link einfügen und aktivieren.",
                    en = "Keep disabled while Gamezop reviews your application. After approval, paste your HTTPS partner URL and toggle on.",
                    he = "השאירו כבוי בזמן הבדיקה. לאחר אישור הדביקו קישור HTTPS והפעילו.",
                    fr = "Laissez désactivé pendant la validation Gamezop. Après accord, collez l'URL HTTPS et activez.",
                    ru = "Пока заявка Gamezop на проверке, держите тумблер выключенным — пользователи видят только вашу игру. После одобрения вставьте HTTPS-ссылку и включите."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Показувати каталог Gamezop",
                        de = "Gamezop-Katalog anzeigen",
                        en = "Show Gamezop catalog",
                        he = "הצג קטלוג Gamezop",
                        fr = "Afficher le catalogue Gamezop",
                        ru = "Показывать каталог Gamezop"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    modifier = Modifier.testTag("admin_gamezop_toggle")
                )
            }

            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                singleLine = true,
                label = { Text("https://xxxx.play.gamezop.com/") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_gamezop_url_input")
            )

            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it.take(80) },
                singleLine = true,
                label = {
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Назва картки (необов'язково)",
                            de = "Kartentitel (optional)",
                            en = "Card title (optional)",
                            he = "כותרת הכרטיס (אופציונלי)",
                            fr = "Titre de la carte (optionnel)",
                            ru = "Название карточки (необязательно)"
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_gamezop_title_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val trimmed = urlInput.trim()
                        if (trimmed.isNotEmpty() && !YaGameConfig.isSafeHttpsUrl(trimmed)) {
                            onShowMessage(
                                PortalText.tr(
                                    language,
                                    uk = "Посилання має починатися з https://",
                                    de = "Link muss mit https:// beginnen",
                                    en = "URL must start with https://",
                                    he = "הקישור חייב להתחיל ב-https://",
                                    fr = "Le lien doit commencer par https://",
                                    ru = "Ссылка должна начинаться с https://"
                                )
                            )
                            return@Button
                        }
                        val next = YaGameConfig(
                            gamezopEnabled = enabled,
                            gamezopUrl = trimmed,
                            gamezopTitle = titleInput.trim()
                        ).normalized()
                        onSaveConfig(next)
                        onShowMessage(
                            if (next.isGamezopVisible) {
                                PortalText.tr(
                                    language,
                                    uk = "Gamezop увімкнено у YaGame!",
                                    de = "Gamezop in YaGame aktiviert!",
                                    en = "Gamezop enabled in YaGame!",
                                    he = "Gamezop הופעל ב-YaGame!",
                                    fr = "Gamezop activé dans YaGame !",
                                    ru = "Gamezop включён в YaGame!"
                                )
                            } else {
                                PortalText.tr(
                                    language,
                                    uk = "Збережено (Gamezop приховано).",
                                    de = "Gespeichert (Gamezop ausgeblendet).",
                                    en = "Saved (Gamezop hidden).",
                                    he = "נשמר (Gamezop מוסתר).",
                                    fr = "Enregistré (Gamezop masqué).",
                                    ru = "Сохранено (Gamezop скрыт)."
                                )
                            }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_gamezop_save_button")
                ) {
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Зберегти",
                            de = "Speichern",
                            en = "Save",
                            he = "שמור",
                            fr = "Enregistrer",
                            ru = "Сохранить"
                        )
                    )
                }

                OutlinedButton(
                    onClick = {
                        val trimmed = urlInput.trim()
                        if (!YaGameConfig.isSafeHttpsUrl(trimmed)) {
                            onShowMessage(
                                PortalText.tr(
                                    language,
                                    uk = "Спочатку вставте HTTPS-посилання",
                                    de = "Bitte zuerst HTTPS-Link eingeben",
                                    en = "Enter a valid HTTPS URL first",
                                    he = "הזינו קישור HTTPS תקין תחילה",
                                    fr = "Saisissez d'abord un lien HTTPS",
                                    ru = "Сначала вставьте HTTPS-ссылку"
                                )
                            )
                            return@OutlinedButton
                        }
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)))
                        }.onFailure {
                            onShowMessage("Не вдалося відкрити посилання")
                        }
                    },
                    modifier = Modifier.testTag("admin_gamezop_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null
                    )
                }
            }
        }
    }
}
