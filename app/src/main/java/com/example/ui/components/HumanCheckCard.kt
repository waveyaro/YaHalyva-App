package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.EmeraldSecondary
import java.security.SecureRandom

data class HumanChallenge(
    val left: Int,
    val right: Int,
    val isAddition: Boolean
) {
    val prompt: String
        get() = if (isAddition) "$left + $right = ?" else "$left - $right = ?"

    val expectedAnswer: Int
        get() = if (isAddition) left + right else left - right

    fun matches(input: String): Boolean {
        val parsed = input.trim().toIntOrNull() ?: return false
        return parsed == expectedAnswer
    }

    companion object {
        private val random = SecureRandom()

        fun generate(): HumanChallenge {
            val isAdd = random.nextBoolean()
            return if (isAdd) {
                HumanChallenge(
                    left = 2 + random.nextInt(14),
                    right = 1 + random.nextInt(9),
                    isAddition = true
                )
            } else {
                val a = 6 + random.nextInt(14)
                val b = 1 + random.nextInt(a - 2)
                HumanChallenge(
                    left = a,
                    right = b,
                    isAddition = false
                )
            }
        }
    }
}

fun humanCheckErrorMessage(language: PortalLanguage): String = PortalText.tr(
    language,
    uk = "Невірна відповідь на перевірку від ботів. Спробуйте новий приклад.",
    de = "Falsche Antwort bei der Sicherheitsprüfung. Bitte erneut versuchen.",
    en = "Incorrect human verification answer. Please solve the new challenge.",
    he = "תשובה שגויה באימות האנושי. נסו את התרגיל החדש.",
    fr = "Réponse incorrecte à la vérification anti-bot. Réessayez.",
    ru = "Неверный ответ на проверку от ботов. Решите новый пример."
)

@Composable
fun HumanCheckCard(
    language: PortalLanguage,
    challenge: HumanChallenge,
    answer: String,
    onAnswerChange: (String) -> Unit,
    onRefresh: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f),
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = EmeraldSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Перевірка: ви людина, а не бот *",
                        de = "Sicherheitsprüfung: Kein Bot *",
                        en = "Human Verification (Anti-Bot) *",
                        he = "אימות אנושי (נגד בוטים) *",
                        fr = "Vérification anti-bot *",
                        ru = "Проверка: вы человек, а не бот *"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = challenge.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("${testTagPrefix}_prompt")
                    )
                }

                OutlinedTextField(
                    value = answer,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() }.take(3)
                        onAnswerChange(filtered)
                    },
                    placeholder = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Відповідь",
                                de = "Antwort",
                                en = "Answer",
                                he = "תשובה",
                                fr = "Réponse",
                                ru = "Ответ"
                            )
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${testTagPrefix}_input")
                )

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_refresh")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_captcha)
                    )
                }
            }
        }
    }
}
