package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SecurityUpdateGood
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.ApkAutoUpdater
import com.example.data.local.ApkDownloadStatus
import com.example.data.local.ApkInstallFailureReason
import com.example.data.local.GitHubAnnouncement
import com.example.data.local.GitHubReleaseInfo
import com.example.data.local.GitHubSyncUiState
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GitHubLiveAnnouncementBanner(
    announcement: GitHubAnnouncement,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (announcement.targetUrl.isNotBlank()) {
                    Modifier.clickable { openExternalUrlSafely(context, announcement.targetUrl) }
                } else {
                    Modifier
                }
            )
            .testTag("github_announcement_banner")
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Campaign,
                contentDescription = null,
                tint = EmeraldSecondary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                if (announcement.title.isNotBlank()) {
                    Text(
                        text = announcement.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (announcement.message.isNotBlank()) {
                    Text(
                        text = announcement.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dismiss_github_announcement_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_dismiss_banner),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun GitHubAppUpdateBanner(
    release: GitHubReleaseInfo,
    syncState: GitHubSyncUiState,
    language: PortalLanguage,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit,
    isAutoUpdateEnabled: Boolean = true,
    onToggleAutoUpdate: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val status = syncState.apkDownloadStatus
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("github_update_banner")
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 12.dp, end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = when (status) {
                        ApkDownloadStatus.READY_TO_INSTALL,
                        ApkDownloadStatus.INSTALLER_OPENED -> Icons.Rounded.DownloadDone
                        ApkDownloadStatus.NEEDS_INSTALL_PERMISSION -> Icons.Rounded.SecurityUpdateGood
                        else -> Icons.Rounded.SystemUpdate
                    },
                    contentDescription = null,
                    tint = CoralPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (status) {
                            ApkDownloadStatus.DOWNLOADING -> PortalText.tr(
                                language,
                                uk = "Автозавантаження YaHalyava v${release.versionName} (${syncState.apkDownloadProgress}%)",
                                de = "Lade Update v${release.versionName} (${syncState.apkDownloadProgress}%)",
                                en = "Downloading YaHalyava v${release.versionName} (${syncState.apkDownloadProgress}%)",
                                he = "מוריד עדכון v${release.versionName} (${syncState.apkDownloadProgress}%)",
                                fr = "Téléchargement v${release.versionName} (${syncState.apkDownloadProgress}%)",
                                ru = "Автозагрузка YaHalyava v${release.versionName} (${syncState.apkDownloadProgress}%)"
                            )
                            ApkDownloadStatus.INSTALLING -> PortalText.tr(
                                language,
                                uk = "Підготовка встановлення v${release.versionName}...",
                                de = "Installation von v${release.versionName} wird vorbereitet...",
                                en = "Preparing update v${release.versionName}...",
                                he = "מכין התקנה v${release.versionName}...",
                                fr = "Préparation de v${release.versionName}...",
                                ru = "Подготовка установки v${release.versionName}..."
                            )
                            ApkDownloadStatus.READY_TO_INSTALL,
                            ApkDownloadStatus.INSTALLER_OPENED -> PortalText.tr(
                                language,
                                uk = "Оновлення v${release.versionName} завантажено і готове!",
                                de = "Update v${release.versionName} bereit zur Installation!",
                                en = "Update v${release.versionName} downloaded & ready!",
                                he = "עדכון v${release.versionName} ירד ומוכן להתקנה!",
                                fr = "Mise à jour v${release.versionName} prête !",
                                ru = "Обновление v${release.versionName} скачано и готово!"
                            )
                            ApkDownloadStatus.NEEDS_INSTALL_PERMISSION -> PortalText.tr(
                                language,
                                uk = "Потрібен дозвіл для автооновлення v${release.versionName}",
                                de = "Installationsberechtigung für v${release.versionName} nötig",
                                en = "Allow install permission for v${release.versionName}",
                                he = "נדרש אישור התקנה עבור v${release.versionName}",
                                fr = "Autorisation requise pour v${release.versionName}",
                                ru = "Нужно разрешение для автообновления v${release.versionName}"
                            )
                            ApkDownloadStatus.SIGNATURE_MISMATCH -> PortalText.tr(
                                language,
                                uk = "Потрібна разова переустановка для v${release.versionName}",
                                de = "Einmalige Neuinstallation für v${release.versionName} nötig",
                                en = "One-time reinstall required for v${release.versionName}",
                                he = "נדרשת התקנה מחדש חד-פעמית עבור v${release.versionName}",
                                fr = "Réinstallation unique requise pour v${release.versionName}",
                                ru = "Нужна разовая переустановка для v${release.versionName}"
                            )
                            else -> PortalText.tr(
                                language,
                                uk = "Доступне оновлення YaHalyava v${release.versionName}",
                                de = "Update verfügbar: YaHalyava v${release.versionName}",
                                en = "Update Available: YaHalyava v${release.versionName}",
                                he = "עדכון זמין: YaHalyava v${release.versionName}",
                                fr = "Mise à jour disponible : v${release.versionName}",
                                ru = "Доступно обновление YaHalyava v${release.versionName}"
                            )
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = when (status) {
                            ApkDownloadStatus.INSTALLING -> PortalText.tr(
                                language,
                                uk = "Зараз відкриється системне вікно — натисніть «Оновити». Видаляти додаток не потрібно.",
                                de = "Das Systemfenster öffnet sich gleich – tippen Sie auf „Aktualisieren“.",
                                en = "The system prompt will appear shortly — tap Update. No uninstall needed.",
                                he = "חלון המערכת ייפתח מיד — לחצו עדכן. אין צורך להסיר.",
                                fr = "La fenêtre système va s'ouvrir — appuyez sur Mettre à jour.",
                                ru = "Сейчас откроется системное окно — нажмите «Обновить». Удалять приложение не нужно."
                            )
                            ApkDownloadStatus.NEEDS_INSTALL_PERMISSION -> PortalText.tr(
                                language,
                                uk = "Увімкніть одноразовий дозвіл «Встановлення з цього джерела», і інсталятор запуститься автоматично.",
                                de = "Aktivieren Sie „Unbekannte Apps installieren“ einmalig für automatische Updates.",
                                en = "Enable 'Install unknown apps' once and the update installer will launch automatically.",
                                he = "אפשרו התקנה ממקור זה פעם אחת וההתקנה תיפתח אוטומטית.",
                                fr = "Activez l'autorisation une fois pour lancer l'installation automatique.",
                                ru = "Включите разовое разрешение на установку из этого источника, и обновление запустится само."
                            )
                            ApkDownloadStatus.SIGNATURE_MISMATCH -> PortalText.tr(
                                language,
                                uk = "Ця збірка підписана іншим ключем, ніж встановлена. 1) Завантажте APK, 2) видаліть стару версію та відкрийте файл. Надалі оновлення ставитимуться самі.",
                                de = "Andere Signatur als die installierte Version. 1) APK laden, 2) alte App deinstallieren und APK öffnen. Danach laufen Updates direkt.",
                                en = "This build has a different signing key. 1) Download APK, 2) uninstall the old app, then open the APK. Future updates will install in place.",
                                he = "חתימת הבנייה שונה. 1) הורידו APK, 2) הסירו את הישנה והתקינו. עדכונים עתידיים יותקנו אוטומטית.",
                                fr = "Signature différente de la version installée. 1) Téléchargez l'APK, 2) désinstallez l'ancienne version puis ouvrez l'APK.",
                                ru = "У этой сборки другая подпись, чем у установленной. 1) Скачайте APK, 2) удалите старую версию и откройте файл. Дальше обновления будут ставиться прямо из приложения."
                            )
                            ApkDownloadStatus.FAILED -> formatApkFailureMessage(
                                language = language,
                                reason = syncState.apkInstallFailureReason,
                                rawError = syncState.apkDownloadError
                            )
                            else -> release.releaseNotes.ifBlank {
                                PortalText.tr(
                                    language,
                                    uk = "Оновлення автоматично завантажується з GitHub Releases.",
                                    de = "Update wird automatisch von GitHub Releases geladen.",
                                    en = "Update downloads automatically from GitHub Releases.",
                                    he = "העדכון יורד אוטומטית מ-GitHub Releases.",
                                    fr = "Téléchargement automatique depuis GitHub Releases.",
                                    ru = "Обновление автоматически скачивается с GitHub Releases."
                                )
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        maxLines = if (status == ApkDownloadStatus.SIGNATURE_MISMATCH || status == ApkDownloadStatus.FAILED) 4 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dismiss_github_update_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_dismiss_banner),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (status == ApkDownloadStatus.DOWNLOADING) {
                LinearProgressIndicator(
                    progress = { (syncState.apkDownloadProgress.coerceIn(0, 100)) / 100f },
                    color = CoralPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                )
            } else if (status == ApkDownloadStatus.INSTALLING) {
                LinearProgressIndicator(
                    color = CoralPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                )
            } else if (status == ApkDownloadStatus.SIGNATURE_MISMATCH) {
                Button(
                    onClick = { openExternalUrlSafely(context, release.apkUrl) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("download_mismatched_apk_button")
                ) {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "1. Завантажити APK v${release.versionName}",
                            de = "1. APK v${release.versionName} laden",
                            en = "1. Download APK v${release.versionName}",
                            he = "1. הורד APK v${release.versionName}",
                            fr = "1. Télécharger APK v${release.versionName}",
                            ru = "1. Скачать APK v${release.versionName}"
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = { ApkAutoUpdater.openUninstallAppDialog(context) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("uninstall_old_apk_button")
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "2. Видалити стару версію",
                            de = "2. Alte Version entfernen",
                            en = "2. Uninstall old version",
                            he = "2. הסר גרסה ישנה",
                            fr = "2. Désinstaller l'ancienne version",
                            ru = "2. Удалить старую версию"
                        ),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Button(
                    onClick = onInstallNow,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("install_github_update_button")
                ) {
                    Icon(
                        imageVector = if (status == ApkDownloadStatus.NEEDS_INSTALL_PERMISSION) {
                            Icons.Rounded.SecurityUpdateGood
                        } else {
                            Icons.Rounded.SystemUpdate
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (status) {
                            ApkDownloadStatus.NEEDS_INSTALL_PERMISSION -> PortalText.tr(
                                language,
                                uk = "Дозволити та встановити v${release.versionName}",
                                de = "Erlauben & v${release.versionName} installieren",
                                en = "Allow & Install v${release.versionName}",
                                he = "אשר והתקן v${release.versionName}",
                                fr = "Autoriser & Installer v${release.versionName}",
                                ru = "Разрешить и установить v${release.versionName}"
                            )
                            ApkDownloadStatus.FAILED -> PortalText.tr(
                                language,
                                uk = "Повторити завантаження v${release.versionName}",
                                de = "Download v${release.versionName} wiederholen",
                                en = "Retry Download v${release.versionName}",
                                he = "נסה שוב v${release.versionName}",
                                fr = "Réessayer v${release.versionName}",
                                ru = "Повторить загрузку v${release.versionName}"
                            )
                            else -> PortalText.tr(
                                language,
                                uk = "Встановити оновлення v${release.versionName}",
                                de = "Update v${release.versionName} installieren",
                                en = "Install Update v${release.versionName}",
                                he = "התקן עדכון v${release.versionName}",
                                fr = "Installer v${release.versionName}",
                                ru = "Установить обновление v${release.versionName}"
                            )
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (status == ApkDownloadStatus.FAILED) {
                    OutlinedButton(
                        onClick = { openExternalUrlSafely(context, release.apkUrl) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp)
                            .testTag("open_github_update_browser_button")
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Або завантажити через браузер",
                                de = "Oder im Browser laden",
                                en = "Or download in browser",
                                he = "או הורד בדפדפן",
                                fr = "Ou ouvrir dans le navigateur",
                                ru = "Или скачать через браузер"
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Режим:",
                        de = "Modus:",
                        en = "Mode:",
                        he = "מצב:",
                        fr = "Mode :",
                        ru = "Режим:"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
                FilterChip(
                    selected = isAutoUpdateEnabled,
                    onClick = { onToggleAutoUpdate(true) },
                    label = {
                        Text(
                            PortalText.tr(language, "Авто", "Auto", "Auto", "אוטומטי", "Auto", "Авто"),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoralPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("update_mode_auto_chip")
                )
                FilterChip(
                    selected = !isAutoUpdateEnabled,
                    onClick = { onToggleAutoUpdate(false) },
                    label = {
                        Text(
                            PortalText.tr(language, "Вручну", "Manuell", "Manual", "ידני", "Manuel", "Вручную"),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoralPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("update_mode_manual_chip")
                )
            }
        }
    }
}

internal fun formatApkFailureMessage(
    language: PortalLanguage,
    reason: ApkInstallFailureReason?,
    rawError: String?
): String = when (reason) {
    ApkInstallFailureReason.SIGNATURE_MISMATCH -> PortalText.tr(
        language,
        uk = "Інший ключ підпису — потрібна разова переустановка.",
        de = "Andere Signatur – einmalige Neuinstallation nötig.",
        en = "Different signing key — one-time reinstall required.",
        he = "חתימה שונה — נדרשת התקנה מחדש חד-פעמית.",
        fr = "Signature différente — réinstallation unique requise.",
        ru = "Другой ключ подписи — нужна разовая переустановка."
    )
    ApkInstallFailureReason.VERSION_DOWNGRADE -> PortalText.tr(
        language,
        uk = "Файл APK старіший за встановлену версію (${rawError.orEmpty()}).",
        de = "Die APK ist älter als die installierte Version.",
        en = "Downloaded APK is older than the installed version.",
        he = "קובץ ה-APK ישן מהגרסה המותקנת.",
        fr = "L'APK est plus ancien que la version installée.",
        ru = "Файл APK старее установленной версии (${rawError.orEmpty()})."
    )
    ApkInstallFailureReason.INVALID_APK -> PortalText.tr(
        language,
        uk = "Файл оновлення пошкоджено або недовантажено. Натисніть «Повторити».",
        de = "Update-Datei beschädigt. Bitte erneut versuchen.",
        en = "Update file is incomplete or corrupted. Tap Retry.",
        he = "קובץ העדכון פגום. נסו שוב.",
        fr = "Fichier corrompu ou incomplet. Réessayez.",
        ru = "Файл обновления повреждён или скачан не полностью. Нажмите «Повторить»."
    )
    ApkInstallFailureReason.INSUFFICIENT_STORAGE -> PortalText.tr(
        language,
        uk = "Недостатньо пам'яті на пристрої для встановлення оновлення.",
        de = "Nicht genug Speicherplatz für das Update.",
        en = "Not enough storage space to install the update.",
        he = "אין מספיק מקום אחסון להתקנת העדכון.",
        fr = "Espace de stockage insuffisant.",
        ru = "Недостаточно памяти на устройстве для установки обновления."
    )
    else -> PortalText.tr(
        language,
        uk = "Помилка оновлення (${rawError ?: "мережа"}). Натисніть «Повторити» або відкрийте у браузері.",
        de = "Update-Fehler (${rawError ?: "Netz"}). Erneut versuchen oder im Browser öffnen.",
        en = "Update failed (${rawError ?: "network"}). Retry or open in browser.",
        he = "שגיאה בעדכון (${rawError ?: "רשת"}). נסו שוב או פתחו בדפדפן.",
        fr = "Échec (${rawError ?: "réseau"}). Réessayez ou ouvrez dans le navigateur.",
        ru = "Ошибка обновления (${rawError ?: "сеть"}). Повторите или откройте в браузере."
    )
}

@Composable
fun AdminGitHubAutoSyncCard(
    syncState: GitHubSyncUiState,
    language: PortalLanguage,
    onSyncNow: () -> Unit,
    onInstallUpdateNow: () -> Unit = {},
    onPublishCloudOta: () -> Unit = {},
    onCopyPortalFeedJson: () -> Unit = {},
    onSaveGitHubToken: (String) -> Unit = {},
    onClearGitHubToken: () -> Unit = {},
    onSetGitHubAutoPublish: (Boolean) -> Unit = {},
    onPublishGitHubNow: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var tokenInput by remember { mutableStateOf("") }
    val formattedSyncTime = if (syncState.lastSyncMillis > 0L) {
        SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(syncState.lastSyncMillis))
    } else {
        PortalText.tr(language, "ще не виконувалась", "noch nicht", "never yet", "טרם בוצע", "jamais", "ещё не выполнялась")
    }
    val formattedCloudTime = if (syncState.lastCloudSyncMillis > 0L) {
        SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(syncState.lastCloudSyncMillis))
    } else {
        PortalText.tr(language, "очікує підключення", "wartet", "pending", "ממתין", "en attente", "ожидает")
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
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
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = EmeraldSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Живі OTA-оновлення контенту і матеріалів (без APK)",
                            de = "Live OTA-Updates (Inhalte & Infos ohne APK)",
                            en = "Zero-APK Live Content & Material Updates",
                            he = "עדכוני תוכן וחומרים חיים (ללא APK)",
                            fr = "Mises à jour OTA de contenu (sans APK)",
                            ru = "Автообновление публикаций и материалов (без APK)"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Версія додатку: v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE}) • Стрічка GitHub: v${syncState.lastFeedVersion}",
                            de = "App-Version: v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE}) • Feed: v${syncState.lastFeedVersion}",
                            en = "Installed: v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE}) • Feed: v${syncState.lastFeedVersion}",
                            he = "גרסה מותקנת: v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE}) • פיד: v${syncState.lastFeedVersion}",
                            fr = "Installée : v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE}) • Flux : v${syncState.lastFeedVersion}",
                            ru = "Версия приложения: v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE}) • Лента: v${syncState.lastFeedVersion}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = PortalText.tr(
                    language,
                    uk = "GitHub ($formattedSyncTime): акцій ${syncState.syncedDealsCount}, банерів ${syncState.syncedAdsCount}, розіграшів ${syncState.syncedGiveawaysCount}, матеріалів ${syncState.syncedMenuItemsCount}",
                    de = "GitHub ($formattedSyncTime): ${syncState.syncedDealsCount} Deals, ${syncState.syncedAdsCount} Ads, ${syncState.syncedMenuItemsCount} Infos",
                    en = "GitHub ($formattedSyncTime): ${syncState.syncedDealsCount} deals, ${syncState.syncedAdsCount} ads, ${syncState.syncedGiveawaysCount} giveaways, ${syncState.syncedMenuItemsCount} materials",
                    he = "GitHub ($formattedSyncTime): ${syncState.syncedDealsCount} מבצעים, ${syncState.syncedMenuItemsCount} תכנים",
                    fr = "GitHub ($formattedSyncTime) : ${syncState.syncedDealsCount} offres, ${syncState.syncedMenuItemsCount} infos",
                    ru = "GitHub ($formattedSyncTime): акций ${syncState.syncedDealsCount}, баннеров ${syncState.syncedAdsCount}, розыгрышей ${syncState.syncedGiveawaysCount}, материалов ${syncState.syncedMenuItemsCount}"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Хмарна OTA-стрічка Firestore ($formattedCloudTime): активних записів — ${syncState.cloudSyncedCount}",
                    de = "Firestore Live-Feed ($formattedCloudTime): ${syncState.cloudSyncedCount} aktive Einträge",
                    en = "Firestore Real-Time Feed ($formattedCloudTime): ${syncState.cloudSyncedCount} live items",
                    he = "פיד ענן בזמן אמת ($formattedCloudTime): ${syncState.cloudSyncedCount} פריטים",
                    fr = "Flux temps réel Firestore ($formattedCloudTime) : ${syncState.cloudSyncedCount} éléments",
                    ru = "Облачная лента Firestore ($formattedCloudTime): живых записей — ${syncState.cloudSyncedCount}"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldSecondary
            )

            if (syncState.lastError != null) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Помилка мережі: ${syncState.lastError}",
                        de = "Netzwerkfehler: ${syncState.lastError}",
                        en = "Sync status: ${syncState.lastError}",
                        he = "שגיאת סנכרון: ${syncState.lastError}",
                        fr = "Erreur sync : ${syncState.lastError}",
                        ru = "Ошибка синхронизации: ${syncState.lastError}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            val pendingRelease = syncState.availableUpdate
            if (pendingRelease != null) {
                if (syncState.apkDownloadStatus == ApkDownloadStatus.DOWNLOADING) {
                    LinearProgressIndicator(
                        progress = { syncState.apkDownloadProgress.coerceIn(0, 100) / 100f },
                        color = CoralPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (syncState.apkDownloadStatus == ApkDownloadStatus.INSTALLING) {
                    LinearProgressIndicator(
                        color = CoralPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (syncState.apkDownloadStatus == ApkDownloadStatus.SIGNATURE_MISMATCH) {
                    val adminContext = LocalContext.current
                    Text(
                        text = formatApkFailureMessage(language, ApkInstallFailureReason.SIGNATURE_MISMATCH, null),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(
                        onClick = { openExternalUrlSafely(adminContext, pendingRelease.apkUrl) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = PortalText.tr(language, "1. Завантажити APK v${pendingRelease.versionName}", "1. APK v${pendingRelease.versionName} laden", "1. Download APK v${pendingRelease.versionName}", "1. הורד APK v${pendingRelease.versionName}", "1. Télécharger APK v${pendingRelease.versionName}", "1. Скачать APK v${pendingRelease.versionName}"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { ApkAutoUpdater.openUninstallAppDialog(adminContext) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            PortalText.tr(language, "2. Видалити стару версію", "2. Alte Version entfernen", "2. Uninstall old version", "2. הסר גרסה ישנה", "2. Désinstaller l'ancienne", "2. Удалить старую версию")
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onInstallUpdateNow,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Встановити новий APK v${pendingRelease.versionName}",
                                de = "Neues APK v${pendingRelease.versionName} installieren",
                                en = "Install New APK v${pendingRelease.versionName}",
                                he = "התקן APK חדש v${pendingRelease.versionName}",
                                fr = "Installer APK v${pendingRelease.versionName}",
                                ru = "Установить новый APK v${pendingRelease.versionName}"
                            )
                        )
                    }
                }
            } else if (syncState.releaseError != null && syncState.lastError == null) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Реліз APK не знайдено: ${syncState.releaseError}",
                        de = "Kein APK-Release gefunden: ${syncState.releaseError}",
                        en = "APK release check failed: ${syncState.releaseError}",
                        he = "לא נמצא APK: ${syncState.releaseError}",
                        fr = "Aucun APK trouvé : ${syncState.releaseError}",
                        ru = "Релиз APK не найден: ${syncState.releaseError}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else if (syncState.latestCheckedVersionName != null) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Встановлена остання версія APK (v${BuildConfig.VERSION_NAME})",
                        de = "Aktuellste APK-Version installiert (v${BuildConfig.VERSION_NAME})",
                        en = "Latest APK version installed (v${BuildConfig.VERSION_NAME})",
                        he = "הגרסה העדכנית מותקנת (v${BuildConfig.VERSION_NAME})",
                        fr = "Dernière version APK installée (v${BuildConfig.VERSION_NAME})",
                        ru = "Установлена последняя версия APK (v${BuildConfig.VERSION_NAME})"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldSecondary
                )
            }

            Button(
                onClick = onPublishCloudOta,
                enabled = !syncState.isPublishingCloudOta,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_publish_cloud_ota_button")
            ) {
                if (syncState.isPublishingCloudOta) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = PortalText.tr(
                        language,
                        uk = if (syncState.isPublishingCloudOta) "Публікація в хмару..." else "Опублікувати контент усім (без APK)",
                        de = if (syncState.isPublishingCloudOta) "Veröffentliche..." else "Inhalte live für alle pushen (ohne APK)",
                        en = if (syncState.isPublishingCloudOta) "Publishing Live..." else "Push Content Live to All Users (No APK)",
                        he = if (syncState.isPublishingCloudOta) "מפרסם לענן..." else "פרסם תוכן לכולם (ללא APK)",
                        fr = if (syncState.isPublishingCloudOta) "Publication..." else "Publier en direct sans APK",
                        ru = if (syncState.isPublishingCloudOta) "Публикация в облако..." else "Обновить контент у всех (без APK)"
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onSyncNow,
                enabled = !syncState.isSyncing,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_sync_github_button")
            ) {
                if (syncState.isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = PortalText.tr(
                        language,
                        uk = if (syncState.isSyncing) "Синхронізація..." else "Перевірити оновлення на GitHub",
                        de = if (syncState.isSyncing) "Synchronisiere..." else "Auf GitHub prüfen",
                        en = if (syncState.isSyncing) "Syncing..." else "Check GitHub Updates Now",
                        he = if (syncState.isSyncing) "מסנכרן..." else "בדוק עדכונים מ-GitHub",
                        fr = if (syncState.isSyncing) "Synchronisation..." else "Vérifier les mises à jour GitHub",
                        ru = if (syncState.isSyncing) "Синхронизация..." else "Проверить обновления на GitHub"
                    ),
                    color = Color.White
                )
            }

            OutlinedButton(
                onClick = onCopyPortalFeedJson,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_copy_portal_feed_button")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Скопіювати portal-feed.json для GitHub",
                        de = "portal-feed.json für GitHub kopieren",
                        en = "Copy portal-feed.json for GitHub",
                        he = "העתק portal-feed.json ל-GitHub",
                        fr = "Copier portal-feed.json pour GitHub",
                        ru = "Скопировать portal-feed.json для GitHub"
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Двостороння авто-синхронізація (Додаток ↔ Сайт)",
                    de = "Zwei-Wege Auto-Sync (App ↔ Website)",
                    en = "Two-Way Auto-Sync (App ↔ Website)",
                    he = "סנכרון אוטומטי דו-כיווני (אפליקציה ↔ אתר)",
                    fr = "Sync auto bidirectionnelle (App ↔ Site)",
                    ru = "Двусторонняя авто-синхронизация (Приложение ↔ Сайт)"
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = PortalText.tr(
                    language,
                    uk = if (syncState.hasGitHubToken) {
                        "Токен зашифровано збережено на цьому телефоні. Правки автоматично йдуть на GitHub і сайт."
                    } else {
                        "Введіть GitHub Token (право Contents: Read and write), щоб правки з додатку самі з'являлися на сайті."
                    },
                    de = if (syncState.hasGitHubToken) {
                        "Token verschlüsselt gespeichert. Änderungen werden automatisch auf GitHub veröffentlicht."
                    } else {
                        "GitHub-Token (Contents: Read and write) eingeben für automatische Sync zur Website."
                    },
                    en = if (syncState.hasGitHubToken) {
                        "Token stored encrypted on this device. Edits auto-publish to GitHub & website."
                    } else {
                        "Enter a GitHub Token (Contents: Read and write) so app edits appear automatically on the website."
                    },
                    he = if (syncState.hasGitHubToken) {
                        "הטוקן שמור מוצפן במכשיר. העריכות מתפרסמות אוטומטית."
                    } else {
                        "הזינו GitHub Token (Contents: Read and write) לסנכרון אוטומטי לאתר."
                    },
                    fr = if (syncState.hasGitHubToken) {
                        "Jeton chiffré enregistré. Les modifications sont publiées automatiquement."
                    } else {
                        "Saisissez un jeton GitHub (Contents: Read and write) pour synchroniser le site."
                    },
                    ru = if (syncState.hasGitHubToken) {
                        "Токен зашифрован и сохранён на этом телефоне. Правки автоматически уходят на GitHub и сайт."
                    } else {
                        "Введите GitHub Token (право Contents: Read and write), чтобы правки из приложения сами появлялись на сайте."
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = if (syncState.hasGitHubToken) EmeraldSecondary else MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = tokenInput,
                onValueChange = { tokenInput = it },
                label = {
                    Text(
                        PortalText.tr(
                            language,
                            uk = if (syncState.hasGitHubToken) "Новий GitHub Token (за бажанням)" else "GitHub Token",
                            de = "GitHub-Token",
                            en = "GitHub Token",
                            he = "GitHub Token",
                            fr = "Jeton GitHub",
                            ru = if (syncState.hasGitHubToken) "Новый GitHub Token (если нужно заменить)" else "GitHub Token"
                        )
                    )
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_github_token_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val cleaned = tokenInput.trim()
                        if (cleaned.isNotEmpty()) {
                            onSaveGitHubToken(cleaned)
                            tokenInput = ""
                        }
                    },
                    enabled = tokenInput.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_save_github_token_button")
                ) {
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Зберегти токен",
                            de = "Token speichern",
                            en = "Save Token",
                            he = "שמור טוקן",
                            fr = "Enregistrer",
                            ru = "Сохранить токен"
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (syncState.hasGitHubToken) {
                    OutlinedButton(
                        onClick = onClearGitHubToken,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_clear_github_token_button")
                    ) {
                        Text(
                            PortalText.tr(language, "Видалити", "Löschen", "Clear", "נקה", "Effacer", "Удалить"),
                            maxLines = 1
                        )
                    }
                }
            }

            if (syncState.hasGitHubToken) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Автоматично публікувати правки",
                            de = "Änderungen automatisch veröffentlichen",
                            en = "Auto-publish edits to GitHub",
                            he = "פרסום אוטומטי של עריכות",
                            fr = "Publier automatiquement les modifications",
                            ru = "Автоматически отправлять правки"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = syncState.gitHubAutoPublishEnabled,
                        onCheckedChange = onSetGitHubAutoPublish,
                        modifier = Modifier.testTag("admin_github_autopublish_switch")
                    )
                }

                Button(
                    onClick = onPublishGitHubNow,
                    enabled = !syncState.isPublishingGitHub,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_publish_github_now_button")
                ) {
                    if (syncState.isPublishingGitHub) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = if (syncState.isPublishingGitHub) "Публікація в GitHub..." else "Опублікувати в GitHub зараз",
                            de = if (syncState.isPublishingGitHub) "Veröffentliche..." else "Jetzt auf GitHub veröffentlichen",
                            en = if (syncState.isPublishingGitHub) "Publishing to GitHub..." else "Publish to GitHub Now",
                            he = if (syncState.isPublishingGitHub) "מפרסם ל-GitHub..." else "פרסם ל-GitHub עכשיו",
                            fr = if (syncState.isPublishingGitHub) "Publication..." else "Publier sur GitHub maintenant",
                            ru = if (syncState.isPublishingGitHub) "Публикация в GitHub..." else "Опубликовать в GitHub сейчас"
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            syncState.gitHubPublishMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldSecondary
                )
            }
            syncState.gitHubPublishError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
