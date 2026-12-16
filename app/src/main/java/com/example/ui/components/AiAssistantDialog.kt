package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.ui.AiChatMessage
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AiAssistantDialog(
    language: PortalLanguage,
    messages: List<AiChatMessage>,
    isBusy: Boolean,
    errorMessage: String?,
    onSend: (prompt: String, bitmap: Bitmap?) -> Unit,
    onResetChat: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedBitmap = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = false
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()
        }
    }

    val quickPrompts = remember(language) {
        listOf(
            PortalText.tr(
                language,
                uk = "Що зараз найвигідніше?",
                de = "Was lohnt sich heute am meisten?",
                en = "Best freebies today?",
                he = "מה הכי משתלם היום?",
                fr = "Meilleurs plans aujourd'hui ?",
                ru = "Что сейчас выгоднее всего?"
            ),
            PortalText.tr(
                language,
                uk = "Як розпізнати фейкову акцію?",
                de = "Wie erkenne ich Fake-Rabatte?",
                en = "How to spot a fake deal?",
                he = "איך לזהות מבצע מזויף?",
                fr = "Comment éviter les fausses promos ?",
                ru = "Как распознать фейковую скидку?"
            ),
            PortalText.tr(
                language,
                uk = "Жартівливий тост про економію",
                de = "Lustiger Spar-Spruch bitte!",
                en = "Funny toast about saving money",
                he = "משפט מצחיק על חיסכון",
                fr = "Blague sur les économies",
                ru = "Смешной совет по экономии"
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(min = 420.dp, max = 760.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_ai_assistant),
                            tint = EmeraldSecondary
                        )
                        Column {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "ІІ-Помічник YaHalyava",
                                    de = "YaHalyava KI-Assistent",
                                    en = "YaHalyava AI Copilot",
                                    he = "עוזר ה-AI של YaHalyava",
                                    fr = "Assistant IA YaHalyava",
                                    ru = "ИИ-Помощник YaHalyava"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Безкоштовний Gemini чат + аналіз фото",
                                    de = "Kostenloser Gemini-Chat + Foto-Check",
                                    en = "Free Gemini chat & photo deal check",
                                    he = "צ'אט Gemini חינם + בדיקת תמונה",
                                    fr = "Chat Gemini gratuit + analyse photo",
                                    ru = "Бесплатный чат Gemini + анализ фото"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onResetChat,
                            enabled = !isBusy,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ai_assistant_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = PortalText.tr(language, "Очистити чат", "Neu starten", "Reset chat", "אפס צ'אט", "Réinitialiser", "Сбросить чат")
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_ai_assistant_dialog")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                        }
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (messages.isEmpty()) {
                        item(key = "ai_welcome_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Привіт! Я твій кишеньковий мисливець за халявою. Запитай про акції, надішли фото цінника/флаєра або попроси перевірити умови!",
                                            de = "Hallo! Ich bin dein Spar-Assistent. Frag mich zu Deals, lade ein Foto hoch oder lass Bedingungen prüfen!",
                                            en = "Hey! I'm your pocket bargain copilot. Ask about deals, attach a flyer/receipt photo, or check for hidden catches!",
                                            he = "היי! אני העוזר החכם שלך למבצעים. שאל אותי על דילים או צרף תמונה לבדיקה!",
                                            fr = "Salut ! Je suis ton assistant bons plans. Pose une question ou envoie une photo de prospectus !",
                                            ru = "Привет! Я твой карманный охотник за выгодой. Спроси про акции, прикрепи фото чека/флаера или проверь условия!"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        quickPrompts.forEach { suggestion ->
                                            AssistChip(
                                                onClick = { onSend(suggestion, null) },
                                                label = { Text(suggestion, style = MaterialTheme.typography.labelMedium) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(messages, key = { it.id }) { msg ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (msg.isUser) {
                                        CoralPrimary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.widthIn(max = 320.dp)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                        if (msg.text.isBlank() && msg.isStreaming) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = EmeraldSecondary
                                                )
                                                Text(
                                                    text = PortalText.tr(language, "Думаю...", "Schreibe...", "Thinking...", "חושב...", "Réflexion...", "Думаю..."),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        item(key = "ai_chat_error") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                selectedBitmap?.let { bmp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_pick_image),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        OutlinedButton(
                            onClick = { selectedBitmap = null },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(PortalText.tr(language, "Прибрати фото", "Foto entfernen", "Remove photo", "הסר תמונה", "Retirer", "Убрать фото"))
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_chat_pick_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = stringResource(R.string.cd_pick_image),
                            tint = EmeraldSecondary
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Запитайте про шару або акції...",
                                    de = "Frage zu Deals stellen...",
                                    en = "Ask about deals or savings...",
                                    he = "שאלו על מבצעים...",
                                    fr = "Posez une question...",
                                    ru = "Спросите про скидки и акции..."
                                )
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input")
                    )

                    FilledIconButton(
                        onClick = {
                            val toSend = inputText
                            val img = selectedBitmap
                            if (toSend.isNotBlank() || img != null) {
                                inputText = ""
                                selectedBitmap = null
                                onSend(toSend, img)
                            }
                        },
                        enabled = !isBusy && (inputText.isNotBlank() || selectedBitmap != null),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_chat_send_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = PortalText.tr(language, "Надіслати", "Senden", "Send", "שלח", "Envoyer", "Отправить"),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
