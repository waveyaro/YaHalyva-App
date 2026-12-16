package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.firebase.HunterArchetype
import com.example.firebase.HunterBadgeProfile
import com.example.firebase.HunterQuizCatalog
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.safeCreateCredentialManager
import com.example.ui.CloudStreamState
import com.example.ui.PortalText
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun HunterQuizScreen(
    language: PortalLanguage,
    isGoogleSignedIn: Boolean,
    googleDisplayName: String,
    badgesState: CloudStreamState<List<HunterBadgeProfile>>?,
    isSaving: Boolean,
    onSaveArchetype: (HunterArchetype) -> Unit,
    onEquipBadge: (String) -> Unit,
    onDeleteBadge: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }

    val questions = HunterQuizCatalog.questions
    var currentQuestionIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var completedArchetypeKey by rememberSaveable { mutableStateOf<String?>(null) }
    var savedThisRun by rememberSaveable { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }

    val completedArchetype = remember(completedArchetypeKey) {
        HunterArchetype.fromKey(completedArchetypeKey)
    }

    val earnedBadges = remember(badgesState) {
        when (badgesState) {
            is CloudStreamState.Success -> badgesState.data
            else -> emptyList()
        }
    }
    val earnedByKey = remember(earnedBadges) {
        earnedBadges.associateBy { it.archetypeKey }
    }

    LaunchedEffect(completedArchetype, isGoogleSignedIn, savedThisRun) {
        if (completedArchetype != null && isGoogleSignedIn && !savedThisRun) {
            savedThisRun = true
            onSaveArchetype(completedArchetype)
        }
    }

    fun startQuizOver() {
        selectedAnswers.clear()
        currentQuestionIndex = 0
        completedArchetypeKey = null
        savedThisRun = false
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hunter_quiz_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Тест мисливця за шарою",
                            de = "Schnäppchen-Typ Test",
                            en = "Halyava Hunter Quiz",
                            he = "חידון צייד ההנחות",
                            fr = "Quiz Chasseur de Promos",
                            ru = "Тест охотника за халявой"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = AmberGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, AmberGold)
                ) {
                    Text(
                        text = "${earnedBadges.size}/${HunterArchetype.entries.size} 🏆",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "quiz_hero_banner") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            CoralPrimary.copy(alpha = 0.16f),
                                            AmberGold.copy(alpha = 0.14f)
                                        )
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = stringResource(R.string.cd_hunter_quiz),
                                        tint = CoralPrimary
                                    )
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Хто ти у світі німецьких знижок? 🇩🇪🦊",
                                            de = "Welcher deutsche Spar-Typ bist du? 🇩🇪🦊",
                                            en = "Which German Discount Hunter Are You? 🇩🇪🦊",
                                            he = "איזה סוג של צייד הנחות גרמני אתה? 🇩🇪🦊",
                                            fr = "Quel chasseur de promos allemand es-tu ? 🇩🇪🦊",
                                            ru = "Кто ты в мире немецких скидок? 🇩🇪🦊"
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Відповідай на 5 веселих запитань, отримай жартівливий німецький титул та збери всі 5 значків у Firestore!",
                                        de = "Beantworte 5 witzige Fragen, hol dir deinen Titel & sammle alle 5 Abzeichen in Firestore!",
                                        en = "Answer 5 playful questions to unlock your funny German discount-hunter title and save badges in Firestore!",
                                        he = "ענו על 5 שאלות משעשעות, קבלו תואר גרמני מצחיק ושמרו את כל 5 התגים ב-Firestore!",
                                        fr = "Réponds à 5 questions amusantes pour débloquer ton titre allemand et tes badges Firestore !",
                                        ru = "Ответь на 5 весёлых вопросов, получи шуточный немецкий титул и собери все 5 значков в Firestore!"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (!isGoogleSignedIn) {
                    item(key = "quiz_auth_gate") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = CoralPrimary
                                    )
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Увійдіть через Google, щоб зберегти свої значки в хмарі",
                                            de = "Mit Google anmelden, um Abzeichen in Firestore zu speichern",
                                            en = "Sign in with Google to save your titles & badges to Firestore",
                                            he = "התחברו עם Google כדי לשמור תארים ותגים ב-Firestore",
                                            fr = "Connectez-vous avec Google pour sauvegarder vos badges",
                                            ru = "Войдите через Google, чтобы сохранять титулы и значки в Firestore"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (!isSigningIn) {
                                            isSigningIn = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                onAuthSuccess = {
                                                    isSigningIn = false
                                                    onShowMessage(
                                                        PortalText.tr(
                                                            language,
                                                            uk = "Google-акаунт підключено! Значки зберігатимуться в Firestore.",
                                                            de = "Google-Konto verbunden!",
                                                            en = "Google account connected! Badges will save to Firestore.",
                                                            he = "חשבון Google חובר! התגים יישמרו ב-Firestore.",
                                                            fr = "Compte Google connecté !",
                                                            ru = "Google-аккаунт подключён! Значки сохраняются в Firestore."
                                                        )
                                                    )
                                                },
                                                onAuthError = { msg ->
                                                    isSigningIn = false
                                                    onShowMessage(msg)
                                                },
                                                onAuthCancelled = {
                                                    isSigningIn = false
                                                }
                                            )
                                        }
                                    },
                                    enabled = !isSigningIn,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("hunter_quiz_google_signin")
                                ) {
                                    if (isSigningIn) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Увійти з Google і зберігати значки",
                                                de = "Mit Google anmelden & Abzeichen sichern",
                                                en = "Sign in with Google to Save Badges",
                                                he = "התחברות עם Google לשמירת תגים",
                                                fr = "Se connecter avec Google",
                                                ru = "Войти через Google и сохранять значки"
                                            ),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "quiz_interactive_stage") {
                    AnimatedContent(
                        targetState = completedArchetype,
                        label = "quiz_stage"
                    ) { resultArchetype ->
                        if (resultArchetype == null) {
                            val question = questions[currentQuestionIndex.coerceIn(0, questions.lastIndex)]
                            val progressTarget = (currentQuestionIndex + 1).toFloat() / questions.size.toFloat()
                            val animatedProgress by animateFloatAsState(
                                targetValue = progressTarget,
                                label = "quiz_progress"
                            )

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_question_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Питання ${currentQuestionIndex + 1} з ${questions.size}",
                                                de = "Frage ${currentQuestionIndex + 1} von ${questions.size}",
                                                en = "Question ${currentQuestionIndex + 1} of ${questions.size}",
                                                he = "שאלה ${currentQuestionIndex + 1} מתוך ${questions.size}",
                                                fr = "Question ${currentQuestionIndex + 1} sur ${questions.size}",
                                                ru = "Вопрос ${currentQuestionIndex + 1} из ${questions.size}"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = CoralPrimary
                                        )
                                        if (currentQuestionIndex > 0) {
                                            TextButton(
                                                onClick = { currentQuestionIndex -= 1 },
                                                modifier = Modifier.testTag("quiz_prev_question")
                                            ) {
                                                Text(
                                                    PortalText.tr(
                                                        language,
                                                        uk = "← Назад",
                                                        de = "← Zurück",
                                                        en = "← Back",
                                                        he = "חזרה →",
                                                        fr = "← Retour",
                                                        ru = "← Назад"
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    LinearProgressIndicator(
                                        progress = { animatedProgress },
                                        color = CoralPrimary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                    )

                                    Text(
                                        text = question.prompt(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )

                                    question.options.forEachIndexed { optionIndex, option ->
                                        val isSelected = selectedAnswers[question.id] == optionIndex
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            },
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) CoralPrimary else MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    selectedAnswers[question.id] = optionIndex
                                                    if (currentQuestionIndex < questions.lastIndex) {
                                                        currentQuestionIndex += 1
                                                    } else {
                                                        val computed = HunterQuizCatalog.computeResult(selectedAnswers)
                                                        savedThisRun = false
                                                        completedArchetypeKey = computed.key
                                                    }
                                                }
                                                .testTag("quiz_option_${option.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    text = option.emoji,
                                                    fontSize = 22.sp
                                                )
                                                Text(
                                                    text = option.label(language),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(2.dp, AmberGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_result_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        AmberGold.copy(alpha = 0.35f),
                                                        CoralPrimary.copy(alpha = 0.15f)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = resultArchetype.emoji,
                                            fontSize = 44.sp
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = EmeraldSecondary.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, EmeraldSecondary)
                                    ) {
                                        Text(
                                            text = "🇩🇪 ${resultArchetype.badgeLabel}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmeraldSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }

                                    Text(
                                        text = resultArchetype.germanTitle,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        color = CoralPrimary
                                    )

                                    Text(
                                        text = resultArchetype.localizedSubtitle(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "„${resultArchetype.germanMotto}“",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }

                                    Text(
                                        text = resultArchetype.localizedPlayfulAnalysis(language),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )

                                    if (isSaving) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Зберігаємо значок у Firestore...",
                                                    de = "Abzeichen wird in Firestore gespeichert...",
                                                    en = "Saving badge to Firestore...",
                                                    he = "שומר את התג ב-Firestore...",
                                                    fr = "Sauvegarde dans Firestore...",
                                                    ru = "Сохраняем значок в Firestore..."
                                                ),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    } else if (isGoogleSignedIn) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = EmeraldSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Значок збережено та активовано для ${googleDisplayName.ifBlank { "профілю" }}!",
                                                    de = "Abzeichen in Firestore gespeichert & aktiviert!",
                                                    en = "Badge saved & equipped in Firestore!",
                                                    he = "התג נשמר והופעל ב-Firestore!",
                                                    fr = "Badge sauvegardé et équipé dans Firestore !",
                                                    ru = "Значок сохранён и надет в Firestore!"
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val shareMsg = PortalText.tr(
                                                    language,
                                                    uk = "Я пройшов тест YaHalyava і отримав німецький титул «${resultArchetype.germanTitle}» ${resultArchetype.emoji}! А який мисливець за шарою ти?",
                                                    de = "Mein YaHalyava-Ergebnis: „${resultArchetype.germanTitle}“ ${resultArchetype.emoji}! Welcher Spar-Typ bist du?",
                                                    en = "My YaHalyava Quiz title is \"${resultArchetype.germanTitle}\" ${resultArchetype.emoji}! Which German discount hunter are you?",
                                                    he = "התואר שלי בחידון YaHalyava הוא \"${resultArchetype.germanTitle}\" ${resultArchetype.emoji}!",
                                                    fr = "Mon titre YaHalyava : « ${resultArchetype.germanTitle} » ${resultArchetype.emoji} !",
                                                    ru = "Я прошёл тест YaHalyava и получил титул «${resultArchetype.germanTitle}» ${resultArchetype.emoji}! А кто ты?"
                                                )
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareMsg)
                                                }
                                                try {
                                                    context.startActivity(Intent.createChooser(intent, null))
                                                } catch (_: ActivityNotFoundException) {
                                                    onShowMessage(shareMsg)
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("quiz_share_result_button")
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                PortalText.tr(language, "Поділитись", "Teilen", "Share", "שתף", "Partager", "Поделиться")
                                            )
                                        }

                                        Button(
                                            onClick = { startQuizOver() },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("quiz_retake_button")
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = PortalText.tr(language, "Ще раз", "Nochmal", "Retake", "שוב", "Rejouer", "Ещё раз"),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "badges_shelf_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = AmberGold
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Мої німецькі титули і значки",
                                    de = "Meine Schnäppchen-Abzeichen",
                                    en = "My German Hunter Badges",
                                    he = "התארים והתגים הגרמניים שלי",
                                    fr = "Mes Badges Chasseur Allemands",
                                    ru = "Мои немецкие титулы и значки"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                if (isGoogleSignedIn && badgesState is CloudStreamState.Loading) {
                    item(key = "badges_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (isGoogleSignedIn && badgesState is CloudStreamState.Error) {
                    item(key = "badges_error") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = badgesState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                items(HunterArchetype.entries, key = { "badge_${it.key}" }) { archetype ->
                    val unlocked = earnedByKey[archetype.key]
                    val isEquipped = unlocked?.equipped == true
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isEquipped -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            unlocked != null -> MaterialTheme.colorScheme.surface
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        },
                        border = BorderStroke(
                            width = if (isEquipped) 1.5.dp else 1.dp,
                            color = if (isEquipped) EmeraldSecondary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_badge_card_${archetype.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (unlocked != null) {
                                    AmberGold.copy(alpha = 0.2f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (unlocked != null) archetype.emoji else "🔒",
                                        fontSize = 22.sp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = archetype.germanTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (unlocked != null) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = if (unlocked != null) {
                                        "${archetype.badgeLabel} • ×${unlocked.timesEarned}"
                                    } else {
                                        PortalText.tr(
                                            language,
                                            uk = "Пройди тест із іншими відповідями, щоб відкрити!",
                                            de = "Noch gesperrt — mach das Quiz erneut!",
                                            en = "Locked — retake quiz with different choices to unlock!",
                                            he = "נעול — שחקו שוב עם תשובות אחרות לפתיחה!",
                                            fr = "Verrouillé — rejoue avec d'autres choix !",
                                            ru = "Закрыт — пройди тест с другими ответами, чтобы открыть!"
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (unlocked != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isEquipped) {
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = EmeraldSecondary
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = PortalText.tr(language, "Активний", "Aktiv", "Equipped", "פעיל", "Équipé", "Надет"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { onEquipBadge(archetype.key) },
                                            enabled = !isSaving,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quiz_equip_${archetype.key}")
                                        ) {
                                            Text(
                                                PortalText.tr(language, "Одягти", "Wählen", "Equip", "ענוד", "Équiper", "Надеть")
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteBadge(archetype.key) },
                                        enabled = !isSaving,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("quiz_delete_${archetype.key}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = stringResource(R.string.cd_delete_item),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "quiz_footer") {
                    YarovoyStudioFooter(language = language)
                }
            }
        }
    }
}
