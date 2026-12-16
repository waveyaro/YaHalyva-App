package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.UserAccountEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface DealAiHelperState {
    data object Idle : DealAiHelperState
    data object Loading : DealAiHelperState
    data class Success(val mode: DealAiHelperMode, val text: String) : DealAiHelperState
    data class Error(val message: String) : DealAiHelperState
}

enum class DealAiHelperMode {
    CATCH_AND_TIPS,
    FUNNY_SHARE_POST
}

sealed interface AdminAiDraftState {
    data object Idle : AdminAiDraftState
    data object Loading : AdminAiDraftState
    data class Ready(val summary: String, val description: String) : AdminAiDraftState
    data class Error(val message: String) : AdminAiDraftState
}

class AiAssistantViewModel : ViewModel() {

    private fun textConfig(level: ThinkingLevel, maxTokens: Int = 2048) = generationConfig {
        temperature = 0.7f
        maxOutputTokens = maxTokens
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun chatModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = textConfig(level, maxTokens = 2048),
            systemInstruction = content { text(systemPrompt) }
        )
    }

    private val helperPrimaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = textConfig(ThinkingLevel.LOW, maxTokens = 2048)
        )
    }

    private val helperFallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = textConfig(ThinkingLevel.MINIMAL, maxTokens = 2048)
        )
    }

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _isChatBusy = MutableStateFlow(false)
    val isChatBusy: StateFlow<Boolean> = _isChatBusy.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _dealHelperState = MutableStateFlow<DealAiHelperState>(DealAiHelperState.Idle)
    val dealHelperState: StateFlow<DealAiHelperState> = _dealHelperState.asStateFlow()

    private val _adminDraftState = MutableStateFlow<AdminAiDraftState>(AdminAiDraftState.Idle)
    val adminDraftState: StateFlow<AdminAiDraftState> = _adminDraftState.asStateFlow()

    private var activeChatSession: Chat? = null
    private var activeChatLanguageCode: String? = null
    private var chatMessageCounter = 0L

    fun resetChat(language: PortalLanguage) {
        activeChatSession = null
        activeChatLanguageCode = language.code
        _messages.value = emptyList()
        _chatError.value = null
    }

    fun sendChatMessage(
        promptText: String,
        imageBitmap: Bitmap?,
        catalog: List<DealEntity>,
        language: PortalLanguage,
        currentUser: UserAccountEntity?
    ) {
        val trimmed = promptText.trim()
        if (trimmed.isEmpty() && imageBitmap == null) return
        if (_isChatBusy.value) return

        val displayUserText = if (trimmed.isNotBlank()) trimmed else "📷 [Photo]"
        val userMsgId = "u_${++chatMessageCounter}"
        val aiMsgId = "a_${++chatMessageCounter}"

        _messages.value = _messages.value +
            AiChatMessage(id = userMsgId, isUser = true, text = displayUserText) +
            AiChatMessage(id = aiMsgId, isUser = false, text = "", isStreaming = true)
        _chatError.value = null

        val catalogSummary = catalog.take(25).joinToString("\n") { d ->
            "- ${d.title} (${d.brandName}) | ${d.summary} | Promo: ${d.promoCode.ifBlank { "none" }} | ${d.expiresAtLabel}"
        }
        val systemInstruction = buildString {
            appendLine("You are 'YaHalyava AI Copilot' — a friendly, witty bargain-hunting assistant inside the YaHalyava Android portal.")
            appendLine("Always reply in language code '${language.code}' (${language.nativeName}) with warm humor and practical money-saving clarity.")
            appendLine("Never invent fake promo codes or fake URLs. Reference deals from the live catalog below when relevant, and warn users to check expiry/delivery rules.")
            if (currentUser != null) {
                appendLine("Member context: name='${currentUser.fullName}', points=${currentUser.bonusPoints}, preferences='${currentUser.giftPreferences}'.")
            }
            if (catalogSummary.isNotBlank()) {
                appendLine("Live active catalog snapshot:")
                appendLine(catalogSummary)
            }
        }

        val scaledBitmap = imageBitmap?.let { scaleDownBitmap(it, 1024) }
        val userTurn = content("user") {
            if (scaledBitmap != null) {
                image(scaledBitmap)
            }
            text(trimmed.ifBlank { "Analyze this photo: what product/offer is it and how can I save money or spot a catch?" })
        }

        viewModelScope.launch {
            _isChatBusy.value = true
            try {
                if (activeChatSession == null || activeChatLanguageCode != language.code) {
                    val existingHistory: List<Content> = _messages.value
                        .dropLast(2)
                        .filter { it.text.isNotBlank() }
                        .map { msg ->
                            content(if (msg.isUser) "user" else "model") { text(msg.text) }
                        }
                    activeChatSession = chatModel(
                        modelName = "gemini-4-hydrogen",
                        level = ThinkingLevel.LOW,
                        systemPrompt = systemInstruction
                    ).startChat(history = existingHistory)
                    activeChatLanguageCode = language.code
                }

                val streamedText = try {
                    streamFromChat(activeChatSession!!, userTurn, aiMsgId, PRIMARY_TIMEOUT_MS)
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Chat primary timed out, switching to fallback model", e)
                    fallbackChatStream(systemInstruction, userTurn, aiMsgId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (!isTransientAiFailure(e)) throw e
                    Log.w(TAG, "Chat primary transient error, switching to fallback model", e)
                    fallbackChatStream(systemInstruction, userTurn, aiMsgId)
                }

                updateStreamingMessage(
                    aiMsgId,
                    streamedText.ifBlank { "..." },
                    isStreaming = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _messages.value = _messages.value.filterNot { it.id == aiMsgId && it.text.isBlank() }
                _chatError.value = e.localizedMessage ?: "AI chat failed. Please try again."
            } finally {
                _isChatBusy.value = false
            }
        }
    }

    private suspend fun fallbackChatStream(
        systemInstruction: String,
        userTurn: Content,
        aiMsgId: String
    ): String {
        val history: List<Content> = _messages.value
            .dropLast(2)
            .filter { it.text.isNotBlank() }
            .map { msg -> content(if (msg.isUser) "user" else "model") { text(msg.text) } }
        val fallbackChat = chatModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            systemPrompt = systemInstruction
        ).startChat(history = history)
        activeChatSession = fallbackChat
        return streamFromChat(fallbackChat, userTurn, aiMsgId, FALLBACK_TIMEOUT_MS)
    }

    private suspend fun streamFromChat(
        chat: Chat,
        userTurn: Content,
        aiMsgId: String,
        timeoutMs: Long
    ): String {
        return withTimeout(timeoutMs) {
            val buffer = StringBuilder()
            updateStreamingMessage(aiMsgId, "", isStreaming = true)
            chat.sendMessageStream(userTurn).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    updateStreamingMessage(aiMsgId, buffer.toString(), isStreaming = true)
                }
            }
            buffer.toString()
        }
    }

    private fun updateStreamingMessage(id: String, text: String, isStreaming: Boolean) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == id) msg.copy(text = text, isStreaming = isStreaming) else msg
        }
    }

    fun resetDealHelper() {
        _dealHelperState.value = DealAiHelperState.Idle
    }

    fun runDealHelper(
        deal: DealEntity,
        mode: DealAiHelperMode,
        language: PortalLanguage
    ) {
        val prompt = when (mode) {
            DealAiHelperMode.CATCH_AND_TIPS -> buildString {
                appendLine("Analyze this deal for a YaHalyava user. Respond strictly in language code '${language.code}' (${language.nativeName}).")
                appendLine("Give 3 concise bullet points: (1) Real benefit & who it fits best, (2) Possible catches/hidden conditions to verify (shipping, min order, expiration, auto-renewal), (3) Smart tip to claim safely.")
                appendLine("Keep it under 120 words, friendly and clear.")
                appendLine("Title: ${deal.title}")
                appendLine("Brand: ${deal.brandName}")
                appendLine("Summary: ${deal.summary}")
                appendLine("Details: ${deal.description}")
                appendLine("Promo code: ${deal.promoCode.ifBlank { "None" }}")
                appendLine("Expires: ${deal.expiresAtLabel.ifBlank { "Unspecified" }}")
            }
            DealAiHelperMode.FUNNY_SHARE_POST -> buildString {
                appendLine("Write a short, witty, ready-to-share messenger post (Telegram/WhatsApp/Viber) about this YaHalyava deal.")
                appendLine("Respond strictly in language code '${language.code}' (${language.nativeName}).")
                appendLine("Keep it under 75 words, playful humor, include emojis and mention the promo code if present (${deal.promoCode.ifBlank { "none" }}) and link (${deal.targetUrl.ifBlank { "YaHalyava app" }}).")
                appendLine("Title: ${deal.title}")
                appendLine("Brand: ${deal.brandName}")
                appendLine("Summary: ${deal.summary}")
            }
        }

        viewModelScope.launch {
            _dealHelperState.value = DealAiHelperState.Loading
            try {
                val reply = generateTextWithFallback(prompt)
                if (reply.isBlank()) {
                    _dealHelperState.value = DealAiHelperState.Error("Empty AI response.")
                } else {
                    _dealHelperState.value = DealAiHelperState.Success(mode, reply.trim())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Deal AI helper failed", e)
                _dealHelperState.value = DealAiHelperState.Error(
                    e.localizedMessage ?: "Failed to generate AI tip."
                )
            }
        }
    }

    fun resetAdminDraft() {
        _adminDraftState.value = AdminAiDraftState.Idle
    }

    fun generateAdminDealCopy(
        title: String,
        brand: String,
        url: String,
        promoCode: String,
        language: PortalLanguage
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            _adminDraftState.value = AdminAiDraftState.Error(
                PortalText.tr(
                    language,
                    uk = "Спочатку введіть заголовок акції.",
                    de = "Bitte zuerst einen Titel eingeben.",
                    en = "Enter a deal title first.",
                    he = "הזינו כותרת קודם.",
                    fr = "Saisissez d'abord un titre.",
                    ru = "Сначала введите заголовок акции."
                )
            )
            return
        }

        val prompt = buildString {
            appendLine("You are the creative copywriter for YaHalyava (freebies & discounts portal).")
            appendLine("Write witty, energetic copy in language code '${language.code}' (${language.nativeName}) with light humor.")
            appendLine("Return EXACTLY two sections using these exact markers:")
            appendLine("SUMMARY:")
            appendLine("(1-2 punchy sentences under 180 chars)")
            appendLine("DESCRIPTION:")
            appendLine("(3-4 short steps/details with light YaHalyava humor, mentioning promo code if given)")
            appendLine("Title: $cleanTitle")
            appendLine("Brand: ${brand.ifBlank { "YaHalyava Partner" }}")
            appendLine("Promo code: ${promoCode.ifBlank { "none" }}")
            appendLine("URL: ${url.ifBlank { "none" }}")
        }

        viewModelScope.launch {
            _adminDraftState.value = AdminAiDraftState.Loading
            try {
                val raw = generateTextWithFallback(prompt)
                val parsed = parseSummaryAndDescription(raw)
                if (parsed.first.isBlank() && parsed.second.isBlank()) {
                    _adminDraftState.value = AdminAiDraftState.Error("AI draft returned empty text.")
                } else {
                    _adminDraftState.value = AdminAiDraftState.Ready(
                        summary = parsed.first.ifBlank { cleanTitle },
                        description = parsed.second.ifBlank { parsed.first }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Admin AI copywriter failed", e)
                _adminDraftState.value = AdminAiDraftState.Error(
                    e.localizedMessage ?: "Failed to generate copy."
                )
            }
        }
    }

    private fun parseSummaryAndDescription(raw: String): Pair<String, String> {
        val summaryIdx = raw.indexOf("SUMMARY:", ignoreCase = true)
        val descIdx = raw.indexOf("DESCRIPTION:", ignoreCase = true)
        return if (summaryIdx >= 0 && descIdx > summaryIdx) {
            val summary = raw.substring(summaryIdx + "SUMMARY:".length, descIdx).trim()
            val desc = raw.substring(descIdx + "DESCRIPTION:".length).trim()
            summary to desc
        } else {
            val lines = raw.trim().lines().filter { it.isNotBlank() }
            val first = lines.firstOrNull().orEmpty().take(200)
            val rest = lines.drop(1).joinToString("\n").ifBlank { first }
            first to rest
        }
    }

    private suspend fun generateTextWithFallback(promptText: String): String {
        val prompt = content { text(promptText) }
        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val buffer = StringBuilder()
                helperPrimaryModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) buffer.append(delta)
                }
                buffer.toString()
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Helper primary timed out; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val buffer = StringBuilder()
                helperFallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) buffer.append(delta)
                }
                buffer.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Helper primary transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val buffer = StringBuilder()
                helperFallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) buffer.append(delta)
                }
                buffer.toString()
            }
        }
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
        const val TAG = "AiAssistantVM"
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
