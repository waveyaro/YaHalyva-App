package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.UserAccountEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class SmartDealMatch(
    val deal: DealEntity,
    val matchReason: String,
    val scorePercent: Int
)

data class SmartSearchResult(
    val summary: String,
    val giftSuggestion: String,
    val matches: List<SmartDealMatch>
)

sealed interface SmartSearchUiState {
    data object Idle : SmartSearchUiState
    data object Loading : SmartSearchUiState
    data class Success(val result: SmartSearchResult) : SmartSearchUiState
    data class Error(val message: String) : SmartSearchUiState
}

class SmartSearchViewModel : ViewModel() {

    private val matchSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Brief helpful summary explaining why these deals match the query or photo."),
            "giftSuggestion" to Schema.string(description = "A concise personalized gift or savings tip tailored to the user's request."),
            "matches" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dealId" to Schema.integer(description = "Exact numeric id of the matched deal from the catalog."),
                        "reason" to Schema.string(description = "Why this deal fits the semantic intent or uploaded image."),
                        "scorePercent" to Schema.integer(description = "Relevance score from 1 to 100.")
                    )
                ),
                description = "Top matching deals ordered by relevance."
            )
        ),
        optionalProperties = listOf("giftSuggestion")
    )

    private fun matchConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = matchSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = matchConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = matchConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val _uiState = MutableStateFlow<SmartSearchUiState>(SmartSearchUiState.Idle)
    val uiState: StateFlow<SmartSearchUiState> = _uiState.asStateFlow()

    fun resetState() {
        _uiState.value = SmartSearchUiState.Idle
    }

    fun runSmartSearch(
        query: String,
        imageBitmap: Bitmap?,
        catalog: List<DealEntity>,
        language: PortalLanguage,
        currentUser: UserAccountEntity?
    ) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty() && imageBitmap == null) {
            _uiState.value = SmartSearchUiState.Error(
                PortalText.tr(
                    language,
                    uk = "Введіть запит або оберіть фото для розумного підбору.",
                    de = "Bitte Suchtext eingeben oder ein Foto wählen.",
                    en = "Enter a query or pick an image for smart matching.",
                    he = "הזינו שאילתה או בחרו תמונה להתאמה חכמה.",
                    fr = "Saisissez une requête ou choisissez une image.",
                    ru = "Введите запрос или выберите фото для умного подбора."
                )
            )
            return
        }
        if (catalog.isEmpty()) {
            _uiState.value = SmartSearchUiState.Error("No active deals in catalog to match.")
            return
        }

        val catalogIndex = catalog.take(35).joinToString("\n") { deal ->
            "ID=${deal.id} | Title=${deal.title} | Category=${deal.category} | Brand=${deal.brandName} | Summary=${deal.summary} | Promo=${deal.promoCode}"
        }
        val userContext = if (currentUser != null) {
            "User preferences: giftInterests='${currentUser.giftPreferences}', birthday='${currentUser.birthdayDayMonth}'."
        } else {
            "Guest user."
        }
        val instructionText = buildString {
            appendLine("You are the Smart Search & Match engine for YaHalyava deals & gifts portal.")
            appendLine("Respond strictly in language code '${language.code}' (${language.nativeName}).")
            appendLine(userContext)
            appendLine("User query: ${trimmedQuery.ifBlank { "Find deals and gift matches similar to the attached image." }}")
            appendLine("Match against this live catalog (return up to 5 best dealId matches; only use IDs that exist in the catalog):")
            appendLine(catalogIndex)
        }

        val scaledBitmap = imageBitmap?.let { scaleDownBitmap(it, 1024) }

        viewModelScope.launch {
            _uiState.value = SmartSearchUiState.Loading
            try {
                val promptContent = content {
                    if (scaledBitmap != null) {
                        image(scaledBitmap)
                    }
                    text(instructionText)
                }
                val jsonString = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(promptContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }

                if (jsonString.isBlank()) {
                    _uiState.value = SmartSearchUiState.Error("Smart search returned an empty response.")
                    return@launch
                }

                val json = JSONObject(jsonString)
                val summary = json.optString("summary", "")
                val giftSuggestion = json.optString("giftSuggestion", "")
                val matchesArray = json.optJSONArray("matches")
                val dealMap = catalog.associateBy { it.id }
                val resolvedMatches = mutableListOf<SmartDealMatch>()

                if (matchesArray != null) {
                    for (i in 0 until matchesArray.length()) {
                        val item = matchesArray.optJSONObject(i) ?: continue
                        val dealId = item.optLong("dealId", -1L)
                        val deal = dealMap[dealId] ?: continue
                        if (resolvedMatches.any { it.deal.id == deal.id }) continue
                        val reason = item.optString("reason", "")
                        val score = item.optInt("scorePercent", 80).coerceIn(1, 100)
                        resolvedMatches.add(
                            SmartDealMatch(
                                deal = deal,
                                matchReason = reason,
                                scorePercent = score
                            )
                        )
                    }
                }

                _uiState.value = SmartSearchUiState.Success(
                    SmartSearchResult(
                        summary = summary,
                        giftSuggestion = giftSuggestion,
                        matches = resolvedMatches
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Smart search timed out after fallback attempt", e)
                _uiState.value = SmartSearchUiState.Error("Smart search timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Smart search failed", e)
                _uiState.value = SmartSearchUiState.Error(
                    e.localizedMessage ?: "Smart search failed."
                )
            }
        }
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun scaleDownBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap
        val ratio = width.toFloat() / height.toFloat()
        val (targetW, targetH) = if (width >= height) {
            maxDimension to (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            (maxDimension * ratio).toInt().coerceAtLeast(1) to maxDimension
        }
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private companion object {
        const val TAG = "SmartSearchVM"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded",
        )
    }
}
