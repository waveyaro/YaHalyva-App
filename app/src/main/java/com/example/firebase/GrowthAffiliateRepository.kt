package com.example.firebase

import android.content.Context
import android.content.Intent
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.random.Random

@Keep
@IgnoreExtraProperties
data class AffiliateConfig(
    val enabled: Boolean = false,
    val defaultPercent: Double = 0.0,
    val attributionDays: Int = 30,
    val payoutNote: String = "",
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AffiliatePartner(
    val userId: String = "",
    val refCode: String = "",
    val partnerEnabled: Boolean = true,
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val payoutContact: String = "",
    val useCustomPercent: Boolean = false,
    val customPercent: Double? = null,
    val clicksCount: Long = 0L,
    val ordersCount: Long = 0L,
    val pendingUah: Double = 0.0,
    val approvedUah: Double = 0.0,
    val paidOutUah: Double = 0.0,
    val totalEarnedUah: Double = 0.0,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AffiliateSale(
    val saleId: String = "",
    val partnerUid: String = "",
    val refCode: String = "",
    val itemTitle: String = "",
    val brandName: String = "",
    val categoryId: String = "",
    val sku: String = "",
    val orderAmountUah: Double = 0.0,
    val commissionPercent: Double = 0.0,
    val commissionAmountUah: Double = 0.0,
    val status: String = "PENDING",
    val buyerNote: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class RetentionState(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalCheckIns: Int = 0,
    val lastCheckInDay: String = "",
    val freezeCharges: Int = 0,
    val bonusPoints: Int = 0,
    val totalSavedUah: Double = 0.0,
    val watchTags: String = "",
    val referredByCode: String = "",
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class DealVoteStats(
    val dealKey: String = "",
    val dealTitle: String = "",
    val worksCount: Long = 0L,
    val expiredCount: Long = 0L,
    val updatedAtMillis: Long = 0L
)

object GrowthAffiliateRepository {
    private const val SITE_URL = "https://yahalyva.pp.ua"
    private const val ADMIN_EMAIL = "waveyaro@gmail.com"
    private const val PREFS_NAME = "yahalyava_growth_prefs"
    private const val KEY_ACTIVE_REF = "active_ref_code"
    private const val KEY_ACTIVE_REF_TS = "active_ref_ts"
    private const val KEY_LOCAL_STREAK = "local_streak"
    private const val KEY_LOCAL_LONGEST = "local_longest"
    private const val KEY_LOCAL_CHECKINS = "local_checkins"
    private const val KEY_LOCAL_LAST_DAY = "local_last_day"
    private const val KEY_LOCAL_FREEZES = "local_freezes"
    private const val KEY_LOCAL_POINTS = "local_points"
    private const val KEY_LOCAL_SAVED = "local_saved_uah"
    private const val KEY_LOCAL_TAGS = "local_watch_tags"
    private const val KEY_LOCAL_REFERRED_BY = "local_referred_by"
    private const val KEY_LOCAL_VOTES_PREFIX = "vote_"

    val REWARD_LADDER = listOf(10, 15, 20, 25, 30, 40, 100)
    private val REF_REGEX = Regex("^[A-Z0-9-]{4,24}$")

    @Volatile
    private var cachedConfig: AffiliateConfig? = null

    private fun db(context: Context): FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    private fun currentUser() = runCatching { Firebase.auth.currentUser }.getOrNull()

    private fun isVerifiedAdmin(): Boolean {
        val u = currentUser() ?: return false
        return u.isEmailVerified && u.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    fun isValidRefCode(code: String?): Boolean =
        !code.isNullOrBlank() && REF_REGEX.matches(code.trim().uppercase(Locale.US))

    fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(100).ifBlank { "item" }

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getDefault()
        return sdf.format(Date())
    }

    private fun daysBetweenIso(fromIso: String, toIso: String): Int {
        if (fromIso.isBlank() || toIso.isBlank()) return 999
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val a = sdf.parse(fromIso)?.time ?: return 999
            val b = sdf.parse(toIso)?.time ?: return 999
            ((b - a) / 86_400_000L).toInt()
        }.getOrDefault(999)
    }

    fun roundMoney(v: Double): Double = (v * 100.0).roundToLong() / 100.0

    fun formatUah(amount: Double): String {
        val rounded = roundMoney(amount)
        return if (rounded % 1.0 == 0.0) {
            "${rounded.toLong()} ₴"
        } else {
            String.format(Locale.US, "%.2f ₴", rounded)
        }
    }

    fun effectiveRate(partner: AffiliatePartner?, config: AffiliateConfig?): Double {
        if (partner != null && !partner.partnerEnabled) return 0.0
        val raw = if (partner != null && partner.useCustomPercent && partner.customPercent != null) {
            partner.customPercent
        } else {
            config?.defaultPercent ?: 0.0
        }
        return raw.coerceIn(0.0, 100.0)
    }

    fun buildPartnerLink(scope: String, refValue: String, refCode: String): String {
        val code = refCode.trim().uppercase(Locale.US)
        if (!isValidRefCode(code)) return SITE_URL
        val encCode = java.net.URLEncoder.encode(code, "UTF-8")
        val encVal = java.net.URLEncoder.encode(refValue.trim(), "UTF-8")
        return when (scope) {
            "YATECH_CATALOG" -> "$SITE_URL/?ref=$encCode#yatech"
            "YATECH_BRAND" -> "$SITE_URL/?ref=$encCode&brand=$encVal#yatech"
            "YATECH_PRODUCT" -> "$SITE_URL/?ref=$encCode&product=$encVal#yatech"
            else -> "$SITE_URL/?ref=$encCode"
        }
    }

    fun getActiveRefCode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString(KEY_ACTIVE_REF, "").orEmpty()
        val ts = prefs.getLong(KEY_ACTIVE_REF_TS, 0L)
        if (!isValidRefCode(code) || ts <= 0L) return ""
        val maxDays = (cachedConfig?.attributionDays ?: 30).coerceIn(1, 90)
        if (System.currentTimeMillis() - ts > maxDays * 86_400_000L) {
            prefs.edit().remove(KEY_ACTIVE_REF).remove(KEY_ACTIVE_REF_TS).apply()
            return ""
        }
        return code
    }

    fun appendRefToTelegramMessage(context: Context, message: String): String {
        val ref = getActiveRefCode(context)
        return if (ref.isNotBlank() && !message.contains("Ref:", ignoreCase = true)) {
            "$message\nRef: $ref"
        } else {
            message
        }
    }

    suspend fun captureIncomingRefCode(
        context: Context,
        rawCode: String?,
        scope: String = "PORTAL",
        itemRef: String = ""
    ) = withContext(Dispatchers.IO) {
        val code = rawCode?.trim()?.uppercase(Locale.US).orEmpty()
        if (!isValidRefCode(code)) return@withContext
        try {
            val lookup = db(context).collection("ref_codes").document(code).get().await()
            if (!lookup.exists()) return@withContext
            if (lookup.getBoolean("active") == false) return@withContext
            val ownerUid = lookup.getString("partnerUid").orEmpty()
            val myUid = currentUser()?.uid.orEmpty()
            if (myUid.isNotBlank() && myUid == ownerUid) return@withContext

            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString(KEY_ACTIVE_REF, code)
                .putLong(KEY_ACTIVE_REF_TS, System.currentTimeMillis())
                .apply()

            val cid = "clk_${System.currentTimeMillis()}_${Random.nextInt(10000, 99999)}"
            val payload = hashMapOf<String, Any>(
                "clickId" to cid,
                "refCode" to code,
                "platform" to "ANDROID",
                "scope" to when (scope) {
                    "YATECH_CATALOG", "YATECH_BRAND", "YATECH_PRODUCT" -> scope
                    else -> "PORTAL"
                },
                "itemRef" to itemRef.take(140),
                "createdAtMillis" to System.currentTimeMillis()
            )
            db(context).collection("affiliate_clicks").document(cid).set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-blocking attribution failure
        }
    }

    /* ── Retention (Daily Check-in Streak, Freeze, Watch Tags, Savings) ── */
    fun loadLocalRetention(context: Context): RetentionState {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return RetentionState(
            currentStreak = p.getInt(KEY_LOCAL_STREAK, 0),
            longestStreak = p.getInt(KEY_LOCAL_LONGEST, 0),
            totalCheckIns = p.getInt(KEY_LOCAL_CHECKINS, 0),
            lastCheckInDay = p.getString(KEY_LOCAL_LAST_DAY, "").orEmpty(),
            freezeCharges = p.getInt(KEY_LOCAL_FREEZES, 0),
            bonusPoints = p.getInt(KEY_LOCAL_POINTS, 0),
            totalSavedUah = p.getString(KEY_LOCAL_SAVED, "0")?.toDoubleOrNull() ?: 0.0,
            watchTags = p.getString(KEY_LOCAL_TAGS, "").orEmpty(),
            referredByCode = p.getString(KEY_LOCAL_REFERRED_BY, "").orEmpty(),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    private fun saveLocalRetention(context: Context, st: RetentionState) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_LOCAL_STREAK, st.currentStreak)
            .putInt(KEY_LOCAL_LONGEST, st.longestStreak)
            .putInt(KEY_LOCAL_CHECKINS, st.totalCheckIns)
            .putString(KEY_LOCAL_LAST_DAY, st.lastCheckInDay)
            .putInt(KEY_LOCAL_FREEZES, st.freezeCharges)
            .putInt(KEY_LOCAL_POINTS, st.bonusPoints)
            .putString(KEY_LOCAL_SAVED, roundMoney(st.totalSavedUah).toString())
            .putString(KEY_LOCAL_TAGS, st.watchTags.take(320))
            .putString(KEY_LOCAL_REFERRED_BY, st.referredByCode.take(24))
            .apply()
    }

    suspend fun loadRetentionState(context: Context): RetentionState = withContext(Dispatchers.IO) {
        val local = loadLocalRetention(context)
        val uid = currentUser()?.uid ?: return@withContext local
        try {
            val snap = db(context).collection("users").document(uid)
                .collection("retention").document("state").get().await()
            if (!snap.exists()) return@withContext local
            val merged = RetentionState(
                currentStreak = max(local.currentStreak, (snap.getLong("currentStreak") ?: 0L).toInt()),
                longestStreak = max(local.longestStreak, (snap.getLong("longestStreak") ?: 0L).toInt()),
                totalCheckIns = max(local.totalCheckIns, (snap.getLong("totalCheckIns") ?: 0L).toInt()),
                lastCheckInDay = snap.getString("lastCheckInDay").orEmpty().ifBlank { local.lastCheckInDay },
                freezeCharges = (snap.getLong("freezeCharges") ?: local.freezeCharges.toLong()).toInt(),
                bonusPoints = max(local.bonusPoints, (snap.getLong("bonusPoints") ?: 0L).toInt()),
                totalSavedUah = max(local.totalSavedUah, snap.getDouble("totalSavedUah") ?: 0.0),
                watchTags = snap.getString("watchTags").orEmpty().ifBlank { local.watchTags },
                referredByCode = snap.getString("referredByCode").orEmpty().ifBlank { local.referredByCode },
                updatedAtMillis = System.currentTimeMillis()
            )
            saveLocalRetention(context, merged)
            merged
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            local
        }
    }

    private suspend fun persistRetention(context: Context, st: RetentionState): RetentionState {
        val safe = st.copy(
            currentStreak = st.currentStreak.coerceIn(0, 36500),
            longestStreak = max(st.longestStreak, st.currentStreak).coerceIn(0, 36500),
            totalCheckIns = st.totalCheckIns.coerceIn(0, 100000),
            freezeCharges = st.freezeCharges.coerceIn(0, 50),
            bonusPoints = st.bonusPoints.coerceIn(0, 5_000_000),
            totalSavedUah = roundMoney(st.totalSavedUah.coerceIn(0.0, 100_000_000.0)),
            watchTags = st.watchTags.take(320),
            updatedAtMillis = System.currentTimeMillis()
        )
        saveLocalRetention(context, safe)
        val uid = currentUser()?.uid ?: return safe
        try {
            val map = hashMapOf<String, Any>(
                "userId" to uid,
                "currentStreak" to safe.currentStreak,
                "longestStreak" to safe.longestStreak,
                "totalCheckIns" to safe.totalCheckIns,
                "lastCheckInDay" to safe.lastCheckInDay,
                "freezeCharges" to safe.freezeCharges,
                "bonusPoints" to safe.bonusPoints,
                "totalSavedUah" to safe.totalSavedUah,
                "watchTags" to safe.watchTags,
                "updatedAtMillis" to safe.updatedAtMillis
            )
            val refToSet = safe.referredByCode.ifBlank { getActiveRefCode(context) }
            if (isValidRefCode(refToSet)) {
                map["referredByCode"] = refToSet
            }
            db(context).collection("users").document(uid)
                .collection("retention").document("state")
                .set(map, SetOptions.merge()).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Local fallback already persisted
        }
        return safe
    }

    suspend fun claimDailyCheckIn(context: Context): Pair<RetentionState, String> = withContext(Dispatchers.IO) {
        val st = loadRetentionState(context)
        val today = todayIso()
        if (st.lastCheckInDay == today) {
            return@withContext st to "Сьогодні бонус вже отримано! Повертайтесь завтра."
        }
        val diff = daysBetweenIso(st.lastCheckInDay, today)
        var nextStreak = 1
        var freezes = st.freezeCharges
        var usedFreeze = false
        when {
            diff == 1 -> nextStreak = st.currentStreak + 1
            diff == 2 && freezes > 0 -> {
                nextStreak = st.currentStreak + 1
                freezes -= 1
                usedFreeze = true
            }
            else -> nextStreak = 1
        }
        val dayIdx = (nextStreak - 1) % REWARD_LADDER.size
        val reward = REWARD_LADDER[dayIdx]
        var gotFreeze = false
        if (nextStreak % 7 == 0 && freezes < 5) {
            freezes += 1
            gotFreeze = true
        }
        val updated = persistRetention(
            context,
            st.copy(
                currentStreak = nextStreak,
                longestStreak = max(st.longestStreak, nextStreak),
                totalCheckIns = st.totalCheckIns + 1,
                lastCheckInDay = today,
                freezeCharges = freezes,
                bonusPoints = st.bonusPoints + reward
            )
        )
        val note = buildString {
            append("+$reward балів! Серія: день $nextStreak")
            if (usedFreeze) append(" (спрацювала заморозка!)")
            if (gotFreeze) append(" +1 заморозка серії!")
        }
        updated to note
    }

    suspend fun saveWatchTags(context: Context, rawTags: String): RetentionState = withContext(Dispatchers.IO) {
        val clean = rawTags.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(15)
            .joinToString(", ")
        val st = loadRetentionState(context)
        persistRetention(context, st.copy(watchTags = clean))
    }

    suspend fun addSavedAmount(context: Context, deltaUah: Double): RetentionState = withContext(Dispatchers.IO) {
        val st = loadRetentionState(context)
        persistRetention(context, st.copy(totalSavedUah = st.totalSavedUah + max(0.0, deltaUah)))
    }

    /* ── Deal Freshness Voting ── */
    fun getLocalVote(context: Context, dealKey: String): String {
        val key = KEY_LOCAL_VOTES_PREFIX + sanitizeId(dealKey)
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(key, "").orEmpty()
    }

    private fun setLocalVote(context: Context, dealKey: String, vote: String) {
        val key = KEY_LOCAL_VOTES_PREFIX + sanitizeId(dealKey)
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (vote.isBlank()) editor.remove(key) else editor.putString(key, vote)
        editor.apply()
    }

    suspend fun fetchVoteStats(context: Context, dealKey: String): DealVoteStats = withContext(Dispatchers.IO) {
        val key = sanitizeId(dealKey)
        try {
            val snap = db(context).collection("deal_vote_stats").document(key).get().await()
            if (!snap.exists()) return@withContext DealVoteStats(dealKey = key)
            DealVoteStats(
                dealKey = key,
                dealTitle = snap.getString("dealTitle").orEmpty(),
                worksCount = snap.getLong("worksCount") ?: 0L,
                expiredCount = snap.getLong("expiredCount") ?: 0L,
                updatedAtMillis = snap.getLong("updatedAtMillis") ?: 0L
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            DealVoteStats(dealKey = key)
        }
    }

    suspend fun fetchAllVoteStats(context: Context): List<DealVoteStats> = withContext(Dispatchers.IO) {
        try {
            val snap = db(context).collection("deal_vote_stats").get().await()
            snap.documents.mapNotNull { doc ->
                val dk = doc.getString("dealKey") ?: doc.id
                DealVoteStats(
                    dealKey = dk,
                    dealTitle = doc.getString("dealTitle").orEmpty(),
                    worksCount = doc.getLong("worksCount") ?: 0L,
                    expiredCount = doc.getLong("expiredCount") ?: 0L,
                    updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L
                )
            }.sortedByDescending { it.expiredCount }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun castDealVote(
        context: Context,
        dealKey: String,
        dealTitle: String,
        vote: String
    ): Result<DealVoteStats> = withContext(Dispatchers.IO) {
        val u = currentUser() ?: return@withContext Result.failure(IllegalStateException("SIGN_IN_REQUIRED"))
        val key = sanitizeId(dealKey)
        val prev = getLocalVote(context, key)
        val nextVote = if (prev == vote) "" else vote
        val now = System.currentTimeMillis()
        try {
            val cur = fetchVoteStats(context, key)
            var works = cur.worksCount
            var expired = cur.expiredCount
            if (prev == "WORKS") works = max(0L, works - 1L)
            if (prev == "EXPIRED") expired = max(0L, expired - 1L)
            if (nextVote == "WORKS") works += 1L
            if (nextVote == "EXPIRED") expired += 1L

            val voteDocId = "${sanitizeId(u.uid)}_$key".take(120)
            val voteRef = db(context).collection("deal_votes").document(voteDocId)
            if (nextVote.isBlank()) {
                runCatching { voteRef.delete().await() }
            } else {
                voteRef.set(
                    hashMapOf(
                        "userId" to u.uid,
                        "dealKey" to key,
                        "dealTitle" to dealTitle.take(180),
                        "vote" to nextVote,
                        "updatedAtMillis" to now
                    )
                ).await()
            }
            val updated = DealVoteStats(
                dealKey = key,
                dealTitle = dealTitle.take(180),
                worksCount = works,
                expiredCount = expired,
                updatedAtMillis = now
            )
            db(context).collection("deal_vote_stats").document(key).set(
                hashMapOf(
                    "dealKey" to key,
                    "dealTitle" to updated.dealTitle,
                    "worksCount" to updated.worksCount,
                    "expiredCount" to updated.expiredCount,
                    "updatedAtMillis" to now
                )
            ).await()
            setLocalVote(context, key, nextVote)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /* ── Affiliate Config & Partner Cabinet ── */
    suspend fun fetchAffiliateConfig(context: Context, force: Boolean = false): AffiliateConfig = withContext(Dispatchers.IO) {
        if (!force && cachedConfig != null) return@withContext cachedConfig!!
        try {
            val snap = db(context).collection("affiliate_config").document("global").get().await()
            val cfg = if (!snap.exists()) {
                AffiliateConfig()
            } else {
                AffiliateConfig(
                    enabled = snap.getBoolean("enabled") ?: false,
                    defaultPercent = (snap.getDouble("defaultPercent") ?: 0.0).coerceIn(0.0, 100.0),
                    attributionDays = (snap.getLong("attributionDays") ?: 30L).toInt().coerceIn(1, 90),
                    payoutNote = snap.getString("payoutNote").orEmpty(),
                    updatedAtMillis = snap.getLong("updatedAtMillis") ?: 0L
                )
            }
            cachedConfig = cfg
            cfg
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            cachedConfig ?: AffiliateConfig()
        }
    }

    private fun generateRefCode(seed: String): String {
        val clean = seed.uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(3).padEnd(3, 'X')
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = buildString {
            repeat(4) { append(chars[Random.nextInt(chars.length)]) }
        }
        return "YH-$clean$suffix".take(12)
    }

    private fun parsePartner(doc: com.google.firebase.firestore.DocumentSnapshot): AffiliatePartner =
        AffiliatePartner(
            userId = doc.getString("userId") ?: doc.id,
            refCode = doc.getString("refCode").orEmpty(),
            partnerEnabled = doc.getBoolean("partnerEnabled") ?: true,
            displayName = doc.getString("displayName").orEmpty(),
            email = doc.getString("email").orEmpty(),
            phone = doc.getString("phone").orEmpty(),
            payoutContact = doc.getString("payoutContact").orEmpty(),
            useCustomPercent = doc.getBoolean("useCustomPercent") ?: false,
            customPercent = doc.getDouble("customPercent"),
            clicksCount = doc.getLong("clicksCount") ?: 0L,
            ordersCount = doc.getLong("ordersCount") ?: 0L,
            pendingUah = doc.getDouble("pendingUah") ?: 0.0,
            approvedUah = doc.getDouble("approvedUah") ?: 0.0,
            paidOutUah = doc.getDouble("paidOutUah") ?: 0.0,
            totalEarnedUah = doc.getDouble("totalEarnedUah") ?: 0.0,
            createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
            updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L
        )

    private fun parseSale(doc: com.google.firebase.firestore.DocumentSnapshot): AffiliateSale =
        AffiliateSale(
            saleId = doc.getString("saleId") ?: doc.id,
            partnerUid = doc.getString("partnerUid").orEmpty(),
            refCode = doc.getString("refCode").orEmpty(),
            itemTitle = doc.getString("itemTitle").orEmpty(),
            brandName = doc.getString("brandName").orEmpty(),
            categoryId = doc.getString("categoryId").orEmpty(),
            sku = doc.getString("sku").orEmpty(),
            orderAmountUah = doc.getDouble("orderAmountUah") ?: 0.0,
            commissionPercent = doc.getDouble("commissionPercent") ?: 0.0,
            commissionAmountUah = doc.getDouble("commissionAmountUah") ?: 0.0,
            status = doc.getString("status").orEmpty().ifBlank { "PENDING" },
            buyerNote = doc.getString("buyerNote").orEmpty(),
            createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
            updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L
        )

    suspend fun loadOrEnrollPartner(context: Context): Result<AffiliatePartner> = withContext(Dispatchers.IO) {
        val u = currentUser() ?: return@withContext Result.failure(IllegalStateException("SIGN_IN_REQUIRED"))
        try {
            val docRef = db(context).collection("affiliate_partners").document(u.uid)
            val snap = docRef.get().await()
            if (snap.exists()) return@withContext Result.success(parsePartner(snap))

            val seed = u.displayName?.takeIf { it.isNotBlank() } ?: u.email?.substringBefore("@") ?: "USR"
            val code = generateRefCode(seed)
            val now = System.currentTimeMillis()
            val payload = hashMapOf<String, Any>(
                "userId" to u.uid,
                "refCode" to code,
                "partnerEnabled" to true,
                "displayName" to (u.displayName ?: u.email ?: "Партнер").take(120),
                "email" to (u.email ?: "").take(180),
                "payoutContact" to "",
                "clicksCount" to 0L,
                "ordersCount" to 0L,
                "pendingUah" to 0.0,
                "approvedUah" to 0.0,
                "paidOutUah" to 0.0,
                "totalEarnedUah" to 0.0,
                "createdAtMillis" to now,
                "updatedAtMillis" to now
            )
            docRef.set(payload).await()
            db(context).collection("ref_codes").document(code).set(
                hashMapOf(
                    "refCode" to code,
                    "partnerUid" to u.uid,
                    "active" to true,
                    "createdAtMillis" to now
                )
            ).await()
            Result.success(
                AffiliatePartner(
                    userId = u.uid,
                    refCode = code,
                    partnerEnabled = true,
                    displayName = payload["displayName"] as String,
                    email = payload["email"] as String,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePayoutContact(context: Context, contact: String): Result<Unit> = withContext(Dispatchers.IO) {
        val u = currentUser() ?: return@withContext Result.failure(IllegalStateException("SIGN_IN_REQUIRED"))
        try {
            db(context).collection("affiliate_partners").document(u.uid).update(
                mapOf(
                    "payoutContact" to contact.trim().take(200),
                    "updatedAtMillis" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchMySales(context: Context): List<AffiliateSale> = withContext(Dispatchers.IO) {
        val u = currentUser() ?: return@withContext emptyList()
        try {
            val snap = db(context).collection("affiliate_sales")
                .whereEqualTo("partnerUid", u.uid)
                .get().await()
            snap.documents.map(::parseSale).sortedByDescending { it.createdAtMillis }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    /* ── Admin Methods (strictly verified admin) ── */
    suspend fun adminSaveAffiliateConfig(
        context: Context,
        enabled: Boolean,
        defaultPercent: Double,
        attributionDays: Int,
        payoutNote: String
    ): Result<AffiliateConfig> = withContext(Dispatchers.IO) {
        if (!isVerifiedAdmin()) return@withContext Result.failure(SecurityException("ADMIN_ONLY"))
        try {
            val cfg = AffiliateConfig(
                enabled = enabled,
                defaultPercent = roundMoney(defaultPercent.coerceIn(0.0, 100.0)),
                attributionDays = attributionDays.coerceIn(1, 90),
                payoutNote = payoutNote.trim().take(360),
                updatedAtMillis = System.currentTimeMillis()
            )
            db(context).collection("affiliate_config").document("global").set(
                hashMapOf(
                    "enabled" to cfg.enabled,
                    "defaultPercent" to cfg.defaultPercent,
                    "attributionDays" to cfg.attributionDays,
                    "payoutNote" to cfg.payoutNote,
                    "updatedAtMillis" to cfg.updatedAtMillis
                )
            ).await()
            cachedConfig = cfg
            logAffiliateAudit(context, "AFFILIATE_CONFIG_UPDATE", "global", "enabled=${cfg.enabled}; default=${cfg.defaultPercent}%; days=${cfg.attributionDays}")
            Result.success(cfg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminListPartners(context: Context): Result<List<AffiliatePartner>> = withContext(Dispatchers.IO) {
        if (!isVerifiedAdmin()) return@withContext Result.failure(SecurityException("ADMIN_ONLY"))
        try {
            val snap = db(context).collection("affiliate_partners").get().await()
            val list = snap.documents.map(::parsePartner).sortedByDescending { it.totalEarnedUah }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminListSales(context: Context): Result<List<AffiliateSale>> = withContext(Dispatchers.IO) {
        if (!isVerifiedAdmin()) return@withContext Result.failure(SecurityException("ADMIN_ONLY"))
        try {
            val snap = db(context).collection("affiliate_sales").get().await()
            val list = snap.documents.map(::parseSale).sortedByDescending { it.createdAtMillis }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminListClicksByRef(context: Context): Map<String, Long> = withContext(Dispatchers.IO) {
        if (!isVerifiedAdmin()) return@withContext emptyMap()
        try {
            val snap = db(context).collection("affiliate_clicks").get().await()
            val counts = mutableMapOf<String, Long>()
            snap.documents.forEach { d ->
                val rc = d.getString("refCode").orEmpty()
                if (rc.isNotBlank()) counts[rc] = (counts[rc] ?: 0L) + 1L
            }
            counts
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun adminUpdatePartnerRate(
        context: Context,
        partner: AffiliatePartner,
        useCustomPercent: Boolean,
        customPercent: Double?,
        partnerEnabled: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isVerifiedAdmin()) return@withContext Result.failure(SecurityException("ADMIN_ONLY"))
        try {
            val now = System.currentTimeMillis()
            val safePct = roundMoney((customPercent ?: 0.0).coerceIn(0.0, 100.0))
            val data = hashMapOf<String, Any>(
                "userId" to partner.userId,
                "refCode" to partner.refCode,
                "partnerEnabled" to partnerEnabled,
                "useCustomPercent" to useCustomPercent,
                "customPercent" to safePct,
                "clicksCount" to partner.clicksCount,
                "ordersCount" to partner.ordersCount,
                "pendingUah" to partner.pendingUah,
                "approvedUah" to partner.approvedUah,
                "paidOutUah" to partner.paidOutUah,
                "totalEarnedUah" to partner.totalEarnedUah,
                "updatedAtMillis" to now
            )
            db(context).collection("affiliate_partners").document(partner.userId)
                .set(data, SetOptions.merge()).await()
            runCatching {
                db(context).collection("ref_codes").document(partner.refCode)
                    .update("active", partnerEnabled).await()
            }
            logAffiliateAudit(
                context,
                "AFFILIATE_RATE_UPDATE",
                partner.refCode,
                "enabled=$partnerEnabled; custom=${if (useCustomPercent) "$safePct%" else "DEFAULT"}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun adminRecomputePartnerBalances(context: Context, partnerUid: String) {
        val salesSnap = db(context).collection("affiliate_sales")
            .whereEqualTo("partnerUid", partnerUid).get().await()
        var pending = 0.0
        var approved = 0.0
        var paidOut = 0.0
        var orders = 0L
        salesSnap.documents.forEach { d ->
            val st = d.getString("status").orEmpty()
            val amt = d.getDouble("commissionAmountUah") ?: 0.0
            if (st != "CANCELLED") orders += 1L
            when (st) {
                "PENDING" -> pending += amt
                "APPROVED" -> approved += amt
                "PAID" -> paidOut += amt
            }
        }
        val total = pending + approved + paidOut
        db(context).collection("affiliate_partners").document(partnerUid).update(
            mapOf(
                "ordersCount" to orders,
                "pendingUah" to roundMoney(pending),
                "approvedUah" to roundMoney(approved),
                "paidOutUah" to roundMoney(paidOut),
                "totalEarnedUah" to roundMoney(total),
                "updatedAtMillis" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun adminCreateSale(
        context: Context,
        partner: AffiliatePartner,
        itemTitle: String,
        brandName: String,
        sku: String,
        orderAmountUah: Double,
        commissionPercent: Double,
        status: String,
        buyerNote: String
    ): Result<AffiliateSale> = withContext(Dispatchers.IO) {
        if (!isVerifiedAdmin()) return@withContext Result.failure(SecurityException("ADMIN_ONLY"))
        try {
            val now = System.currentTimeMillis()
            val safeOrder = roundMoney(orderAmountUah.coerceIn(0.0, 100_000_000.0))
            val safePct = roundMoney(commissionPercent.coerceIn(0.0, 100.0))
            val commAmt = roundMoney(safeOrder * safePct / 100.0)
            val safeStatus = if (status in listOf("PENDING", "APPROVED", "PAID", "CANCELLED")) status else "PENDING"
            val saleId = "sale_${now}_${Random.nextInt(1000, 9999)}"
            val sale = AffiliateSale(
                saleId = saleId,
                partnerUid = partner.userId,
                refCode = partner.refCode,
                itemTitle = itemTitle.trim().take(180).ifBlank { "YaTech товар" },
                brandName = brandName.trim().take(80),
                sku = sku.trim().take(64),
                orderAmountUah = safeOrder,
                commissionPercent = safePct,
                commissionAmountUah = commAmt,
                status = safeStatus,
                buyerNote = buyerNote.trim().take(300),
                createdAtMillis = now,
                updatedAtMillis = now
            )
            db(context).collection("affiliate_sales").document(saleId).set(
                hashMapOf(
                    "saleId" to sale.saleId,
                    "partnerUid" to sale.partnerUid,
                    "refCode" to sale.refCode,
                    "itemTitle" to sale.itemTitle,
                    "brandName" to sale.brandName,
                    "sku" to sale.sku,
                    "orderAmountUah" to sale.orderAmountUah,
                    "commissionPercent" to sale.commissionPercent,
                    "commissionAmountUah" to sale.commissionAmountUah,
                    "status" to sale.status,
                    "buyerNote" to sale.buyerNote,
                    "createdAtMillis" to now,
                    "updatedAtMillis" to now
                )
            ).await()
            adminRecomputePartnerBalances(context, partner.userId)
            logAffiliateAudit(
                context,
                "AFFILIATE_SALE_ADD",
                partner.refCode,
                "${sale.itemTitle} ${safeOrder}UAH @${safePct}%=${commAmt}UAH [$safeStatus]"
            )
            Result.success(sale)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminUpdateSaleStatus(
        context: Context,
        sale: AffiliateSale,
        nextStatus: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isVerifiedAdmin()) return@withContext Result.failure(SecurityException("ADMIN_ONLY"))
        try {
            val safeStatus = if (nextStatus in listOf("PENDING", "APPROVED", "PAID", "CANCELLED")) nextStatus else return@withContext Result.failure(IllegalArgumentException("BAD_STATUS"))
            db(context).collection("affiliate_sales").document(sale.saleId).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAtMillis" to System.currentTimeMillis()
                )
            ).await()
            adminRecomputePartnerBalances(context, sale.partnerUid)
            logAffiliateAudit(context, "AFFILIATE_SALE_STATUS", sale.saleId, "${sale.refCode} -> $safeStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun logAffiliateAudit(context: Context, action: String, target: String, details: String) {
        val u = currentUser() ?: return
        runCatching {
            val eid = "aud_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
            db(context).collection("security_audit").document(eid).set(
                hashMapOf(
                    "eventId" to eid,
                    "action" to action,
                    "actorEmail" to (u.email ?: ""),
                    "actorUid" to u.uid,
                    "target" to target.take(180),
                    "details" to details.take(500),
                    "platform" to "ANDROID",
                    "createdAtMillis" to System.currentTimeMillis()
                )
            ).await()
        }
    }

    fun sharePartnerCsvReport(
        context: Context,
        partners: List<AffiliatePartner>,
        sales: List<AffiliateSale>
    ) {
        val sb = StringBuilder()
        sb.appendLine("TYPE,ID,REF_CODE,NAME_OR_ITEM,ORDER_UAH,PERCENT,COMMISSION_UAH,STATUS,EXTRA")
        partners.forEach { p ->
            val name = p.displayName.replace("\"", "\"\"")
            val rate = if (p.useCustomPercent && p.customPercent != null) p.customPercent.toString() else "DEFAULT"
            sb.appendLine("PARTNER,${p.userId},${p.refCode},\"$name\",,$rate,${p.totalEarnedUah},${if (p.partnerEnabled) "ACTIVE" else "PAUSED"},avail=${p.approvedUah};paid=${p.paidOutUah}")
        }
        sales.forEach { s ->
            val title = s.itemTitle.replace("\"", "\"\"")
            val note = s.buyerNote.replace("\"", "\"\"")
            sb.appendLine("SALE,${s.saleId},${s.refCode},\"$title\",${s.orderAmountUah},${s.commissionPercent},${s.commissionAmountUah},${s.status},\"$note\"")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "YaTech Partner Report ${todayIso()}")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        context.startActivity(Intent.createChooser(intent, "Експорт партнерського звіту"))
    }
}
