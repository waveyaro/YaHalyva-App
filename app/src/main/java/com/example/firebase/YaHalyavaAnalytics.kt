package com.example.firebase

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics

object YaHalyavaAnalytics {

    private fun analyticsOrNull(context: Context): FirebaseAnalytics? {
        return runCatching {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isEmpty()) return null
            FirebaseAnalytics.getInstance(appCtx)
        }.getOrNull()
    }

    fun logDealViewed(context: Context, dealId: Long, category: String, brand: String) {
        analyticsOrNull(context)?.logEvent(
            "deal_viewed",
            Bundle().apply {
                putLong("deal_id", dealId)
                putString("category", category.take(40))
                putString("brand", brand.take(60))
            }
        )
    }

    fun logBookmarkToggled(context: Context, dealId: Long, bookmarked: Boolean) {
        analyticsOrNull(context)?.logEvent(
            "deal_bookmark_toggled",
            Bundle().apply {
                putLong("deal_id", dealId)
                putString("action", if (bookmarked) "saved" else "removed")
            }
        )
    }

    fun logPromoCopied(context: Context, dealId: Long) {
        analyticsOrNull(context)?.logEvent(
            "promo_code_copied",
            Bundle().apply {
                putLong("deal_id", dealId)
            }
        )
    }

    fun logSmartSearchUsed(context: Context, hasPhoto: Boolean) {
        analyticsOrNull(context)?.logEvent(
            "smart_search_run",
            Bundle().apply {
                putString("mode", if (hasPhoto) "multimodal_photo" else "text")
            }
        )
    }

    fun logAiAssistantUsed(context: Context, action: String) {
        analyticsOrNull(context)?.logEvent(
            "ai_assistant_used",
            Bundle().apply {
                putString("action", action.take(40))
            }
        )
    }

    fun logHunterQuizCompleted(context: Context, archetypeKey: String) {
        analyticsOrNull(context)?.logEvent(
            "hunter_quiz_completed",
            Bundle().apply {
                putString("archetype", archetypeKey.take(40))
            }
        )
    }

    fun logFeedbackSubmitted(context: Context, feedbackType: String) {
        analyticsOrNull(context)?.logEvent(
            "feedback_submitted",
            Bundle().apply {
                putString("feedback_type", feedbackType.take(40))
            }
        )
    }
}
