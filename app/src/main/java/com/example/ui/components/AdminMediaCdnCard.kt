package com.example.ui.components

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
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.firebase.MediaCdnConfig
import com.example.firebase.MediaConfigRepository
import com.example.ui.theme.EmeraldSecondary
import kotlinx.coroutines.launch

private val CdnBlue = Color(0xFF0070BA)

@Composable
fun AdminMediaCdnCard(
    config: MediaCdnConfig,
    onConfigSaved: (MediaCdnConfig) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var provider by remember(config.provider, config.updatedAtMillis) { mutableStateOf(config.provider) }
    var cloudName by remember(config.cloudinaryCloudName, config.updatedAtMillis) { mutableStateOf(config.cloudinaryCloudName) }
    var preset by remember(config.cloudinaryUploadPreset, config.updatedAtMillis) { mutableStateOf(config.cloudinaryUploadPreset) }
    var imagekit by remember(config.imagekitEndpoint, config.updatedAtMillis) { mutableStateOf(config.imagekitEndpoint) }
    var maxWidthText by remember(config.defaultMaxWidth, config.updatedAtMillis) { mutableStateOf(config.defaultMaxWidth.toString()) }
    var autoOptimize by remember(config.autoOptimize, config.updatedAtMillis) { mutableStateOf(config.autoOptimize) }
    var saving by remember { mutableStateOf(false) }

    val isReady = provider == "CLOUDINARY" &&
        MediaConfigRepository.cleanCloudName(cloudName).isNotEmpty() &&
        MediaConfigRepository.cleanPreset(preset).isNotEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_media_cdn_card"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, CdnBlue.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.CloudUpload,
                        contentDescription = null,
                        tint = CdnBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "Хмарні зображення (CDN)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isReady) EmeraldSecondary.copy(alpha = 0.16f) else Color(0xFFFF9800).copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (isReady) "Cloudinary" else "GitHub",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isReady) EmeraldSecondary else Color(0xFFE65100),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = if (isReady) {
                    "Завантаження йдуть у Cloudinary (ліміти GitHub не витрачаються, WebP/AVIF автоматично)."
                } else {
                    "Безкоштовний Cloudinary (cloudinary.com): створіть Unsigned upload preset і впишіть Cloud Name нижче — фото перестануть витрачати ліміти GitHub."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "CLOUDINARY" to "Cloudinary CDN",
                    "GITHUB" to "GitHub",
                    "URL_ONLY" to "Лише https://"
                ).forEach { (code, label) ->
                    FilterChip(
                        selected = provider == code,
                        onClick = { provider = code },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = cloudName,
                onValueChange = { cloudName = it.take(64) },
                label = { Text("Cloudinary Cloud Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cdn_cloud_name_input")
            )
            OutlinedTextField(
                value = preset,
                onValueChange = { preset = it.take(80) },
                label = { Text("Unsigned Upload Preset") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cdn_upload_preset_input")
            )
            OutlinedTextField(
                value = imagekit,
                onValueChange = { imagekit = it.take(200) },
                label = { Text("ImageKit Endpoint (необов'язково)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = maxWidthText,
                onValueChange = { maxWidthText = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text("Макс. ширина фото (640–1920 px)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Авто-оптимізація (WebP/AVIF)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = autoOptimize, onCheckedChange = { autoOptimize = it })
            }

            OutlinedButton(
                onClick = {
                    if (saving) return@OutlinedButton
                    saving = true
                    scope.launch {
                        val draft = MediaCdnConfig(
                            provider = provider,
                            cloudinaryCloudName = cloudName,
                            cloudinaryUploadPreset = preset,
                            imagekitEndpoint = imagekit,
                            autoOptimize = autoOptimize,
                            defaultMaxWidth = (maxWidthText.toIntOrNull() ?: 1280).coerceIn(640, 1920)
                        )
                        MediaConfigRepository.saveConfig(context, draft)
                            .onSuccess {
                                onConfigSaved(it)
                                onShowMessage("Налаштування CDN збережено!")
                            }
                            .onFailure {
                                onShowMessage("Помилка збереження CDN (потрібен вхід адміна)")
                            }
                        saving = false
                    }
                },
                enabled = !saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_save_cdn_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (saving) "Збереження…" else "Зберегти CDN")
            }
        }
    }
}
