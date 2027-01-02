package com.example.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.min

data class BannerSlide(
    val id: String = "",
    val title: String = "",
    val imageKey: String = "",
    val imageUrl: String = "",
    val actionType: String = "SUPPORT",
    val targetUrl: String = "",
    val showInHero: Boolean = true,
    val showInFeed: Boolean = true,
    val enabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class BannerConfig(
    val autoPlay: Boolean = true,
    val rotationSeconds: Int = 7,
    val heroCarouselEnabled: Boolean = true,
    val feedCarouselEnabled: Boolean = true,
    val feedAfterCard: Int = 2,
    val adGuardEnabled: Boolean = true,
    val slidesJson: String = BannerCarouselRepository.DEFAULT_SLIDES_JSON,
    val updatedAtMillis: Long = 0L
)

object BannerCarouselRepository {
    private const val COLLECTION = "banner_config"
    private const val DOC_ID = "global"

    val VALID_ACTIONS = listOf("HOTSPOTS", "SUPPORT", "URL", "YATECH", "YAGAME", "AID", "JOKE")

    val BUILTIN_DRAWABLES: Map<String, Int> = mapOf(
        "dark_hub" to R.drawable.yh_hero_banner,
        "light_hub" to R.drawable.yh_banner_light,
        "phone_raccoon" to R.drawable.yh_banner_phone,
        "chest_raccoon" to R.drawable.yh_banner_chest,
        "yarprint_robot" to R.drawable.yh_banner_yarprint
    )

    val DEFAULT_SLIDES: List<BannerSlide> = listOf(
        BannerSlide(
            id = "dark_hub",
            title = "Головний інтерактивний (темний)",
            imageKey = "dark_hub",
            actionType = "HOTSPOTS"
        ),
        BannerSlide(
            id = "light_hub",
            title = "Інтерактивний банер (світлий)",
            imageKey = "light_hub",
            actionType = "HOTSPOTS"
        ),
        BannerSlide(
            id = "phone_raccoon",
            title = "Єнот зі смартфоном — акції й промокоди",
            imageKey = "phone_raccoon",
            actionType = "SUPPORT"
        ),
        BannerSlide(
            id = "chest_raccoon",
            title = "Єнот у кріслі зі скринею знижок",
            imageKey = "chest_raccoon",
            actionType = "SUPPORT"
        ),
        BannerSlide(
            id = "yarprint_robot",
            title = "YarPrint — ваш стиль у нас",
            imageKey = "yarprint_robot",
            actionType = "URL",
            targetUrl = "https://yarprint.pp.ua"
        )
    )

    val DEFAULT_SLIDES_JSON: String by lazy { encodeSlides(DEFAULT_SLIDES) }

    private val _config = MutableStateFlow(BannerConfig())
    val config: StateFlow<BannerConfig> = _config.asStateFlow()

    @Volatile
    private var listenerRegistration: ListenerRegistration? = null

    private fun db(context: Context): FirebaseFirestore {
        val dbId = context.getString(R.string.firestore_database_id)
        return FirebaseFirestore.getInstance(dbId)
    }

    fun startListening(context: Context) {
        if (listenerRegistration != null) return
        val appCtx = context.applicationContext
        runCatching {
            listenerRegistration = db(appCtx)
                .collection(COLLECTION)
                .document(DOC_ID)
                .addSnapshotListener { snap, error ->
                    if (error != null || snap == null || !snap.exists()) return@addSnapshotListener
                    _config.value = parseSnapshot(snap)
                }
        }
    }

    suspend fun refreshOnce(context: Context): BannerConfig = withContext(Dispatchers.IO) {
        try {
            val snap = db(context.applicationContext)
                .collection(COLLECTION)
                .document(DOC_ID)
                .get()
                .await()
            if (snap.exists()) {
                val parsed = parseSnapshot(snap)
                _config.value = parsed
                parsed
            } else {
                _config.value
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _config.value
        }
    }

    suspend fun saveConfig(
        context: Context,
        draft: BannerConfig
    ): Result<BannerConfig> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            val cleanSlides = parseSlides(draft.slidesJson)
            val encoded = encodeSlides(cleanSlides).take(12000)
            val clean = draft.copy(
                rotationSeconds = draft.rotationSeconds.coerceIn(3, 60),
                feedAfterCard = draft.feedAfterCard.coerceIn(1, 20),
                slidesJson = if (encoded.length >= 2) encoded else DEFAULT_SLIDES_JSON,
                updatedAtMillis = now
            )
            val payload = hashMapOf<String, Any>(
                "autoPlay" to clean.autoPlay,
                "rotationSeconds" to clean.rotationSeconds,
                "heroCarouselEnabled" to clean.heroCarouselEnabled,
                "feedCarouselEnabled" to clean.feedCarouselEnabled,
                "feedAfterCard" to clean.feedAfterCard,
                "adGuardEnabled" to clean.adGuardEnabled,
                "slidesJson" to clean.slidesJson,
                "updatedAtMillis" to clean.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db(context.applicationContext)
                .collection(COLLECTION)
                .document(DOC_ID)
                .set(payload, SetOptions.merge())
                .await()
            _config.value = clean
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseSnapshot(snap: DocumentSnapshot): BannerConfig {
        val d = BannerConfig()
        val secs = runCatching { snap.getLong("rotationSeconds") }.getOrNull()?.toInt() ?: d.rotationSeconds
        val pos = runCatching { snap.getLong("feedAfterCard") }.getOrNull()?.toInt() ?: d.feedAfterCard
        return BannerConfig(
            autoPlay = snap.getBoolean("autoPlay") ?: d.autoPlay,
            rotationSeconds = secs.coerceIn(3, 60),
            heroCarouselEnabled = snap.getBoolean("heroCarouselEnabled") ?: d.heroCarouselEnabled,
            feedCarouselEnabled = snap.getBoolean("feedCarouselEnabled") ?: d.feedCarouselEnabled,
            feedAfterCard = pos.coerceIn(1, 20),
            adGuardEnabled = snap.getBoolean("adGuardEnabled") ?: d.adGuardEnabled,
            slidesJson = snap.getString("slidesJson")?.takeIf { it.length >= 2 } ?: DEFAULT_SLIDES_JSON,
            updatedAtMillis = runCatching { snap.getLong("updatedAtMillis") }.getOrNull() ?: 0L
        )
    }

    fun parseSlides(rawJson: String): List<BannerSlide> = runCatching {
        val arr = JSONArray(rawJson.ifBlank { "[]" })
        val list = buildList {
            val count = min(arr.length(), 15)
            for (i in 0 until count) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("imageKey").trim()
                val safeKey = if (BUILTIN_DRAWABLES.containsKey(key)) key else ""
                val safeImgUrl = safeHttpsImageUrl(obj.optString("imageUrl")).take(400)
                if (safeKey.isBlank() && safeImgUrl.isBlank()) continue
                val rawAction = obj.optString("actionType", "SUPPORT").uppercase(Locale.ROOT)
                val safeAction = if (VALID_ACTIONS.contains(rawAction)) rawAction else "SUPPORT"
                add(
                    BannerSlide(
                        id = obj.optString("id", "s_$i").take(40),
                        title = obj.optString("title", "Банер #${i + 1}").trim().take(100),
                        imageKey = safeKey,
                        imageUrl = safeImgUrl,
                        actionType = safeAction,
                        targetUrl = safeHttpsOrMailtoUrl(obj.optString("targetUrl")).take(400),
                        showInHero = if (obj.has("showInHero")) obj.optBoolean("showInHero", true) else true,
                        showInFeed = if (obj.has("showInFeed")) obj.optBoolean("showInFeed", true) else true,
                        enabled = if (obj.has("enabled")) obj.optBoolean("enabled", true) else true
                    )
                )
            }
        }
        list.ifEmpty { DEFAULT_SLIDES }
    }.getOrDefault(DEFAULT_SLIDES)

    fun encodeSlides(slides: List<BannerSlide>): String {
        val arr = JSONArray()
        slides.take(15).forEachIndexed { idx, s ->
            val safeKey = if (BUILTIN_DRAWABLES.containsKey(s.imageKey)) s.imageKey else ""
            val safeImgUrl = safeHttpsImageUrl(s.imageUrl).take(400)
            if (safeKey.isBlank() && safeImgUrl.isBlank()) return@forEachIndexed
            val safeAction = if (VALID_ACTIONS.contains(s.actionType.uppercase(Locale.ROOT))) {
                s.actionType.uppercase(Locale.ROOT)
            } else "SUPPORT"
            val obj = JSONObject().apply {
                put("id", s.id.ifBlank { "s_$idx" }.take(40))
                put("title", s.title.trim().ifBlank { "Банер #${idx + 1}" }.take(100))
                put("imageKey", safeKey)
                put("imageUrl", safeImgUrl)
                put("actionType", safeAction)
                put("targetUrl", safeHttpsOrMailtoUrl(s.targetUrl).take(400))
                put("showInHero", s.showInHero)
                put("showInFeed", s.showInFeed)
                put("enabled", s.enabled)
            }
            arr.put(obj)
        }
        return arr.toString().take(12000)
    }

    /**
     * Ad-Guard placement helper: picks a 0-based feed row index that does NOT
     * sit on or immediately adjacent to any AdMob / OwnAd row when adGuardEnabled is true.
     */
    fun pickSafeFeedRowIndex(
        rowCount: Int,
        adRowIndices: Set<Int>,
        desiredAfterCard: Int,
        feedColumns: Int,
        adGuardEnabled: Boolean
    ): Int {
        if (rowCount <= 0) return -1
        val cols = feedColumns.coerceAtLeast(1)
        val desiredRow = ((desiredAfterCard - 1) / cols).coerceIn(0, rowCount - 1)
        if (!adGuardEnabled || adRowIndices.isEmpty()) return desiredRow

        fun isSafe(r: Int): Boolean =
            r in 0 until rowCount &&
                r !in adRowIndices &&
                (r - 1) !in adRowIndices &&
                (r + 1) !in adRowIndices

        if (isSafe(desiredRow)) return desiredRow
        for (offset in 1..rowCount) {
            if (isSafe(desiredRow + offset)) return desiredRow + offset
            if (isSafe(desiredRow - offset)) return desiredRow - offset
        }
        return (0 until rowCount).firstOrNull { it !in adRowIndices } ?: -1
    }

    fun safeHttpsImageUrl(raw: String): String {
        val t = raw.trim()
        return if (t.lowercase(Locale.ROOT).startsWith("https://")) t else ""
    }

    fun safeHttpsOrMailtoUrl(raw: String): String {
        val t = raw.trim()
        val l = t.lowercase(Locale.ROOT)
        return if (l.startsWith("https://") || l.startsWith("mailto:")) t else ""
    }
}
