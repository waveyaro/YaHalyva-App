package com.example.firebase

import android.content.Context
import android.content.Intent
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
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Keep
@IgnoreExtraProperties
data class SupportConfig(
    val enabled: Boolean = true,
    val heroBannerEnabled: Boolean = true,
    val feedCardEnabled: Boolean = true,
    val title: String = "Підтримай YaHalyava та Україну",
    val subtitle: String = "Ми збираємо акції, промокоди й пробники так, щоб ваш гаманець посміхався, а не плакав у куточку. Якщо єнот уже зекономив вам на каву — можна пригостити проєкт на хостинг, світло й добру справу!",
    val goalLabel: String = "На сервери, каву єноту та допомогу Україні",
    val goalAmountUah: Double = 10000.0,
    val raisedAmountUah: Double = 0.0,
    val currencyLabel: String = "₴",
    val paypalEmail: String = "family-radio@ua.fm",
    val paypalUrl: String = "",
    val monobankUrl: String = "",
    val cardNumber: String = "",
    val cardHolder: String = "Yarovoy Studio",
    val cryptoLabel: String = "USDT TRC20",
    val cryptoAddress: String = "",
    val updatedAtMillis: Long = 0L
)

data class SupportProgressInfo(
    val goal: Double,
    val raised: Double,
    val percent: Int,
    val barFraction: Float,
    val joke: String
)

object SupportConfigRepository {
    private const val COLLECTION = "support_config"
    private const val DOC_ID = "global"

    private val _config = MutableStateFlow(SupportConfig())
    val config: StateFlow<SupportConfig> = _config.asStateFlow()

    @Volatile
    private var listenerRegistration: ListenerRegistration? = null

    val RACCOON_JOKES = listOf(
        "Єнот перевірив: знижка 100% на усмішку діє цілодобово!",
        "Поки конкуренти думають, наш єнот уже знайшов халяву й сховав у скарбничку.",
        "Гаманець каже дякую, коли ти заходиш у YaHalyava перед покупкою!",
        "Одне натискання на єнота додає +10 до удачі в розіграшах (але це не точно)."
    )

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

    suspend fun refreshOnce(context: Context): SupportConfig = withContext(Dispatchers.IO) {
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
        draft: SupportConfig
    ): Result<SupportConfig> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            val clean = sanitize(draft, now)
            val payload = hashMapOf<String, Any>(
                "enabled" to clean.enabled,
                "heroBannerEnabled" to clean.heroBannerEnabled,
                "feedCardEnabled" to clean.feedCardEnabled,
                "title" to clean.title,
                "subtitle" to clean.subtitle,
                "goalLabel" to clean.goalLabel,
                "goalAmountUah" to clean.goalAmountUah,
                "raisedAmountUah" to clean.raisedAmountUah,
                "currencyLabel" to clean.currencyLabel,
                "paypalEmail" to clean.paypalEmail,
                "paypalUrl" to clean.paypalUrl,
                "monobankUrl" to clean.monobankUrl,
                "cardNumber" to clean.cardNumber,
                "cardHolder" to clean.cardHolder,
                "cryptoLabel" to clean.cryptoLabel,
                "cryptoAddress" to clean.cryptoAddress,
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

    private fun sanitize(draft: SupportConfig, nowMillis: Long): SupportConfig {
        val defaults = SupportConfig()
        val safeTitle = draft.title.trim().take(140).ifBlank { defaults.title }
        val safeGoal = draft.goalAmountUah.coerceIn(0.0, 100_000_000.0)
        val safeRaised = draft.raisedAmountUah.coerceIn(0.0, 100_000_000.0)
        return draft.copy(
            title = safeTitle,
            subtitle = draft.subtitle.trim().take(600),
            goalLabel = draft.goalLabel.trim().take(180),
            goalAmountUah = roundMoney(safeGoal),
            raisedAmountUah = roundMoney(safeRaised),
            currencyLabel = draft.currencyLabel.trim().take(12).ifBlank { "₴" },
            paypalEmail = draft.paypalEmail.trim().take(160),
            paypalUrl = safeHttpsOrMailtoUrl(draft.paypalUrl).take(400),
            monobankUrl = safeHttpsOrMailtoUrl(draft.monobankUrl).take(400),
            cardNumber = draft.cardNumber.trim().take(64),
            cardHolder = draft.cardHolder.trim().take(120),
            cryptoLabel = draft.cryptoLabel.trim().take(60),
            cryptoAddress = draft.cryptoAddress.trim().take(160),
            updatedAtMillis = nowMillis.coerceAtLeast(0L)
        )
    }

    private fun parseSnapshot(snap: DocumentSnapshot): SupportConfig {
        val d = SupportConfig()
        fun readDouble(key: String, fallback: Double): Double {
            val dbl = runCatching { snap.getDouble(key) }.getOrNull()
            if (dbl != null && dbl.isFinite()) return dbl
            val lng = runCatching { snap.getLong(key) }.getOrNull()
            if (lng != null) return lng.toDouble()
            return fallback
        }
        return SupportConfig(
            enabled = snap.getBoolean("enabled") ?: d.enabled,
            heroBannerEnabled = snap.getBoolean("heroBannerEnabled") ?: d.heroBannerEnabled,
            feedCardEnabled = snap.getBoolean("feedCardEnabled") ?: d.feedCardEnabled,
            title = snap.getString("title")?.takeIf { it.isNotBlank() } ?: d.title,
            subtitle = snap.getString("subtitle") ?: d.subtitle,
            goalLabel = snap.getString("goalLabel") ?: d.goalLabel,
            goalAmountUah = readDouble("goalAmountUah", d.goalAmountUah).coerceIn(0.0, 100_000_000.0),
            raisedAmountUah = readDouble("raisedAmountUah", d.raisedAmountUah).coerceIn(0.0, 100_000_000.0),
            currencyLabel = snap.getString("currencyLabel")?.takeIf { it.isNotBlank() } ?: d.currencyLabel,
            paypalEmail = snap.getString("paypalEmail") ?: d.paypalEmail,
            paypalUrl = snap.getString("paypalUrl") ?: d.paypalUrl,
            monobankUrl = snap.getString("monobankUrl") ?: d.monobankUrl,
            cardNumber = snap.getString("cardNumber") ?: d.cardNumber,
            cardHolder = snap.getString("cardHolder") ?: d.cardHolder,
            cryptoLabel = snap.getString("cryptoLabel") ?: d.cryptoLabel,
            cryptoAddress = snap.getString("cryptoAddress") ?: d.cryptoAddress,
            updatedAtMillis = runCatching { snap.getLong("updatedAtMillis") }.getOrNull() ?: 0L
        )
    }

    fun progressInfo(cfg: SupportConfig): SupportProgressInfo {
        val goal = max(0.0, cfg.goalAmountUah)
        val raised = max(0.0, cfg.raisedAmountUah)
        val pct = if (goal > 0.0) ((raised / goal) * 100.0).roundToInt() else 0
        val frac = min(1f, max(0f, pct / 100f))
        val joke = when {
            goal <= 0.0 -> "Ціль ще росте, а добра справа працює щодня!"
            pct >= 100 -> "Ціль узято! Єнот уже танцює — резерв піде на нові плюшки!"
            pct >= 75 -> "Ще трошки — і хостинг заспіває від радості!"
            pct >= 50 -> "Екватор пройдено! Гаманець проєкту вже усміхається."
            pct >= 25 -> "На першу пачку кави й патч-корд уже є!"
            pct > 0 -> "Перший почин є — єнот шанобливо знімає капелюх!"
            else -> "Єнот ще тільки розкладає шапку — станьте першим добродієм!"
        }
        return SupportProgressInfo(goal, raised, pct, frac, joke)
    }

    fun formatMoney(amount: Double, currency: String = "₴"): String {
        val rounded = roundMoney(amount)
        val nf = NumberFormat.getNumberInstance(Locale("uk", "UA")).apply {
            maximumFractionDigits = if (rounded % 1.0 == 0.0) 0 else 2
        }
        return "${nf.format(rounded)} ${currency.ifBlank { "₴" }}"
    }

    fun roundMoney(amount: Double): Double = (amount * 100.0).roundToLong() / 100.0

    fun safeHttpsOrMailtoUrl(raw: String): String {
        val trimmed = raw.trim()
        val lower = trimmed.lowercase(Locale.ROOT)
        return if (lower.startsWith("https://") || lower.startsWith("mailto:")) trimmed else ""
    }

    fun shareProject(context: Context, title: String) {
        val shareText = "$title — світ халяви, знижок і гумору в Україні: https://yahalyva.pp.ua"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "YaHalyava")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Поділитися YaHalyava"))
        }
    }
}
