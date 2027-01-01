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
import org.json.JSONArray
import org.json.JSONObject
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
    val extraMethodsJson: String = "[]",
    val updatedAtMillis: Long = 0L
)

data class ExtraPaymentMethod(
    val id: String = "",
    val name: String = "",
    val url: String = "",
    val details: String = "",
    val note: String = "",
    val enabled: Boolean = true
)

data class SupportDonationRecord(
    val docId: String = "",
    val amountUah: Double = 0.0,
    val currency: String = "₴",
    val provider: String = "PayPal",
    val donorLabel: String = "",
    val note: String = "",
    val createdAtMillis: Long = 0L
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
    private const val DONATIONS_COLLECTION = "support_donations"

    val ACQUIRING_PRESETS: List<Pair<String, String>> = listOf(
        "Приват24 Конверт" to "Швидкий переказ по Україні",
        "LiqPay" to "Visa / Mastercard / Apple Pay / GPay",
        "WayForPay" to "Еквайринг картками по всьому світу",
        "Donatello" to "Підтримка українських авторів",
        "Buy Me a Coffee" to "На каву єноту",
        "Patreon" to "Щомісячна підтримка проєкту",
        "Ko-fi" to "Разова або регулярна кава",
        "Stripe" to "Міжнародні картки",
        "Portmone" to "Переказ карткою",
        "Fondy" to "Онлайн-оплата",
        "Revolut" to "Європа / світ",
        "Wise" to "Міжнародні перекази",
        "BTC / TON" to "Криптопереказ"
    )

    val PROVIDER_OPTIONS: List<String> = listOf(
        "PayPal", "Monobank", "Приват24", "LiqPay", "WayForPay",
        "Donatello", "Buy Me a Coffee", "Patreon", "Ko-fi", "Stripe",
        "Portmone", "Fondy", "Revolut", "Wise", "Crypto", "Картка", "Інше"
    )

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
                "extraMethodsJson" to clean.extraMethodsJson,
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
            extraMethodsJson = encodeExtraMethods(parseExtraMethods(draft.extraMethodsJson)).take(8000),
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
            extraMethodsJson = snap.getString("extraMethodsJson") ?: "[]",
            updatedAtMillis = runCatching { snap.getLong("updatedAtMillis") }.getOrNull() ?: 0L
        )
    }

    fun parseExtraMethods(rawJson: String): List<ExtraPaymentMethod> = runCatching {
        val arr = JSONArray(rawJson.ifBlank { "[]" })
        buildList {
            val count = min(arr.length(), 20)
            for (i in 0 until count) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim().take(80)
                if (name.isBlank()) continue
                add(
                    ExtraPaymentMethod(
                        id = obj.optString("id", "m_$i").take(40),
                        name = name,
                        url = safeHttpsOrMailtoUrl(obj.optString("url")).take(400),
                        details = obj.optString("details").trim().take(180),
                        note = obj.optString("note").trim().take(140),
                        enabled = if (obj.has("enabled")) obj.optBoolean("enabled", true) else true
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun encodeExtraMethods(list: List<ExtraPaymentMethod>): String {
        val arr = JSONArray()
        list.take(20).forEachIndexed { idx, m ->
            val cleanName = m.name.trim().take(80)
            if (cleanName.isBlank()) return@forEachIndexed
            val obj = JSONObject().apply {
                put("id", m.id.ifBlank { "m_$idx" }.take(40))
                put("name", cleanName)
                put("url", safeHttpsOrMailtoUrl(m.url).take(400))
                put("details", m.details.trim().take(180))
                put("note", m.note.trim().take(140))
                put("enabled", m.enabled)
            }
            arr.put(obj)
        }
        return arr.toString().take(8000)
    }

    suspend fun adminListDonations(context: Context): Result<List<SupportDonationRecord>> =
        withContext(Dispatchers.IO) {
            try {
                val snap = db(context.applicationContext)
                    .collection(DONATIONS_COLLECTION)
                    .limit(100)
                    .get()
                    .await()
                val items = snap.documents.map { doc ->
                    val amount = runCatching { doc.getDouble("amountUah") }.getOrNull()
                        ?: runCatching { doc.getLong("amountUah") }.getOrNull()?.toDouble()
                        ?: 0.0
                    SupportDonationRecord(
                        docId = doc.id,
                        amountUah = amount.coerceAtLeast(0.0),
                        currency = doc.getString("currency")?.ifBlank { "₴" } ?: "₴",
                        provider = doc.getString("provider")?.ifBlank { "Інше" } ?: "Інше",
                        donorLabel = doc.getString("donorLabel") ?: "",
                        note = doc.getString("note") ?: "",
                        createdAtMillis = runCatching { doc.getLong("createdAtMillis") }.getOrNull() ?: 0L
                    )
                }.sortedByDescending { it.createdAtMillis }
                Result.success(items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun adminSaveDonation(
        context: Context,
        existingDocId: String?,
        amountUah: Double,
        currency: String,
        provider: String,
        donorLabel: String,
        note: String,
        createdAtMillis: Long? = null
    ): Result<SupportDonationRecord> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            val safeCreated = (createdAtMillis ?: now).coerceAtLeast(0L)
            val safeAmount = roundMoney(amountUah.coerceIn(0.0, 100_000_000.0))
            val safeCur = currency.trim().take(12).ifBlank { "₴" }
            val safeProvider = provider.trim().take(80).ifBlank { "Інше" }
            val safeDonor = donorLabel.trim().take(120)
            val safeNote = note.trim().take(300)
            val docId = existingDocId?.takeIf { it.isNotBlank() }
                ?: "don_${now}_${(1000..9999).random()}"

            val payload = hashMapOf<String, Any>(
                "amountUah" to safeAmount,
                "currency" to safeCur,
                "provider" to safeProvider,
                "donorLabel" to safeDonor,
                "note" to safeNote,
                "createdAtMillis" to safeCreated,
                "updatedAtMillis" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db(context.applicationContext)
                .collection(DONATIONS_COLLECTION)
                .document(docId)
                .set(payload, SetOptions.merge())
                .await()
            Result.success(
                SupportDonationRecord(
                    docId = docId,
                    amountUah = safeAmount,
                    currency = safeCur,
                    provider = safeProvider,
                    donorLabel = safeDonor,
                    note = safeNote,
                    createdAtMillis = safeCreated
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminDeleteDonation(context: Context, docId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                db(context.applicationContext)
                    .collection(DONATIONS_COLLECTION)
                    .document(docId)
                    .delete()
                    .await()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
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
