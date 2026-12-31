package com.example.firebase

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

@Keep
@IgnoreExtraProperties
data class SecurityConfig(
    val loggingEnabled: Boolean = true,
    val countryBlockEnabled: Boolean = false,
    val fullScreenBlock: Boolean = true,
    val allowSearchBots: Boolean = true,
    val blockedCountries: String = "RU,BY",
    val blockMessage: String = "Доступ до додатка YaHalyava з вашого регіону або IP тимчасово обмежено адміністратором з міркувань безпеки.",
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class VisitorLogEntry(
    val visitId: String = "",
    val eventType: String = "VISIT",
    val platform: String = "ANDROID",
    val isRegistered: Boolean = false,
    val wasBlocked: Boolean = false,
    val isProxyHint: Boolean = false,
    val accountDocId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val ip: String = "",
    val countryCode: String = "",
    val countryName: String = "",
    val region: String = "",
    val city: String = "",
    val isp: String = "",
    val asn: String = "",
    val org: String = "",
    val userAgent: String = "",
    val deviceLabel: String = "",
    val deviceId: String = "",
    val screen: String = "",
    val language: String = "",
    val timezone: String = "",
    val referrer: String = "",
    val entryUrl: String = "",
    val blockReason: String = "",
    val createdAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class SecurityAuditEntry(
    val eventId: String = "",
    val action: String = "",
    val actorEmail: String = "",
    val actorUid: String = "",
    val target: String = "",
    val details: String = "",
    val platform: String = "ANDROID",
    val ip: String = "",
    val countryCode: String = "",
    val createdAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class ManualBanEntry(
    val hashId: String = "",
    val kind: String = "IP",
    val rawValue: String = "",
    val active: Boolean = true,
    val blockedUntilMillis: Long = 0L,
    val reason: String = "",
    val createdAtMillis: Long = 0L,
    val createdBy: String = ""
)

data class GeoSnapshot(
    val ip: String = "",
    val countryCode: String = "",
    val countryName: String = "",
    val region: String = "",
    val city: String = "",
    val isp: String = "",
    val asn: String = "",
    val org: String = "",
    val timezone: String = "",
    val isProxyHint: Boolean = false
)

data class FullBlockStatus(
    val isBlocked: Boolean = false,
    val kind: String = "",
    val reason: String = "",
    val message: String = "",
    val untilMillis: Long = 0L,
    val ip: String = "",
    val countryCode: String = "",
    val countryName: String = "",
    val incidentId: String = ""
)

object SecurityShieldRepository {
    private const val TAG = "SecurityShield"
    private const val ADMIN_EMAIL = "waveyaro@gmail.com"
    private const val PREFS_NAME = "yahalyava_security_prefs"
    private const val KEY_DEVICE_ID = "sec_device_id"
    private const val KEY_LAST_VISIT_SIG = "sec_last_visit_sig"

    @Volatile
    private var cachedGeo: GeoSnapshot? = null

    private fun db(context: Context): FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    private fun isVerifiedAdmin(): Boolean {
        val u = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return false
        return u.isEmailVerified && u.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    fun sha256Hex(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun normalizeCountries(raw: String): String =
        raw.uppercase(Locale.US)
            .split(Regex("[^A-Z]+"))
            .filter { it.length == 2 }
            .distinct()
            .joinToString(",")

    fun getDeviceId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty().take(24)
        val created = if (androidId.length >= 6) {
            "and_$androidId"
        } else {
            "and_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        }
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    fun getDeviceLabel(): String =
        "${Build.MANUFACTURER} ${Build.MODEL} / Android ${Build.VERSION.RELEASE}".trim().take(150)

    fun formatKyivTime(millis: Long): String {
        if (millis <= 0L) return "—"
        return runCatching {
            val fmt = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
            fmt.timeZone = TimeZone.getTimeZone("Europe/Kyiv")
            fmt.format(Date(millis)) + " (Kyiv)"
        }.getOrDefault("—")
    }

    fun formatUtcTime(millis: Long): String {
        if (millis <= 0L) return "—"
        return runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            fmt.format(Date(millis))
        }.getOrDefault("—")
    }

    private fun fetchJson(urlStr: String): JSONObject? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                JSONObject(text)
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun fetchGeoSnapshot(force: Boolean = false): GeoSnapshot = withContext(Dispatchers.IO) {
        if (!force) cachedGeo?.let { if (it.ip.isNotBlank()) return@withContext it }

        var snap: GeoSnapshot? = null
        fetchJson("https://ipwho.is/")?.let { w ->
            if (w.optBoolean("success", true) && w.optString("ip").isNotBlank()) {
                val conn = w.optJSONObject("connection")
                val sec = w.optJSONObject("security")
                val tz = w.optJSONObject("timezone")
                val asnNum = conn?.optString("asn").orEmpty().replace(Regex("^AS", RegexOption.IGNORE_CASE), "")
                snap = GeoSnapshot(
                    ip = w.optString("ip").take(60),
                    countryCode = w.optString("country_code").uppercase(Locale.US).take(4),
                    countryName = w.optString("country").take(80),
                    region = w.optString("region").take(80),
                    city = w.optString("city").take(80),
                    isp = (conn?.optString("isp").orEmpty().ifBlank { conn?.optString("org").orEmpty() }).take(140),
                    asn = if (asnNum.isNotBlank()) "AS$asnNum".take(40) else "",
                    org = conn?.optString("org").orEmpty().take(140),
                    timezone = tz?.optString("id").orEmpty().take(64),
                    isProxyHint = sec != null && (sec.optBoolean("proxy") || sec.optBoolean("vpn") || sec.optBoolean("tor") || sec.optBoolean("hosting"))
                )
            }
        }
        if (snap == null) {
            fetchJson("https://get.geojs.io/v1/ip/geo.json")?.let { g ->
                if (g.optString("ip").isNotBlank()) {
                    val asnRaw = g.optString("asn").replace(Regex("^AS", RegexOption.IGNORE_CASE), "")
                    snap = GeoSnapshot(
                        ip = g.optString("ip").take(60),
                        countryCode = g.optString("country_code").uppercase(Locale.US).take(4),
                        countryName = g.optString("country").take(80),
                        region = g.optString("region").take(80),
                        city = g.optString("city").take(80),
                        isp = g.optString("organization_name").ifBlank { g.optString("organization") }.take(140),
                        asn = if (asnRaw.isNotBlank()) "AS$asnRaw".take(40) else "",
                        org = g.optString("organization").take(140),
                        timezone = g.optString("timezone").take(64)
                    )
                }
            }
        }
        if (snap == null) {
            fetchJson("https://api.ipify.org?format=json")?.let { i ->
                if (i.optString("ip").isNotBlank()) {
                    snap = GeoSnapshot(ip = i.optString("ip").take(60))
                }
            }
        }
        val finalSnap = (snap ?: GeoSnapshot()).let {
            if (it.timezone.isBlank()) it.copy(timezone = TimeZone.getDefault().id.take(64)) else it
        }
        if (finalSnap.ip.isNotBlank()) cachedGeo = finalSnap
        finalSnap
    }

    suspend fun getConfig(context: Context): SecurityConfig {
        return try {
            val doc = db(context).collection("security_config").document("global").get().await()
            if (!doc.exists()) SecurityConfig()
            else SecurityConfig(
                loggingEnabled = doc.getBoolean("loggingEnabled") ?: true,
                countryBlockEnabled = doc.getBoolean("countryBlockEnabled") ?: false,
                fullScreenBlock = doc.getBoolean("fullScreenBlock") ?: true,
                allowSearchBots = doc.getBoolean("allowSearchBots") ?: true,
                blockedCountries = normalizeCountries(doc.getString("blockedCountries").orEmpty()),
                blockMessage = doc.getString("blockMessage").orEmpty().ifBlank { SecurityConfig().blockMessage },
                updatedAtMillis = (doc.get("updatedAtMillis") as? Number)?.toLong() ?: 0L
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "getConfig fallback: ${e.message}")
            SecurityConfig()
        }
    }

    suspend fun runStartupProtectionCheck(
        context: Context,
        email: String = "",
        phone: String = "",
        displayName: String = "",
        force: Boolean = false
    ): FullBlockStatus {
        val cfg = getConfig(context)
        val geo = fetchGeoSnapshot(force = force)
        val deviceId = getDeviceId(context)
        val isAdmin = isVerifiedAdmin()

        var blocked = false
        var kind = ""
        var reason = ""
        var untilMillis = 0L

        val candidates = mutableListOf("dev:$deviceId" to "DEVICE")
        if (geo.ip.isNotBlank()) candidates.add("ip:${geo.ip.lowercase(Locale.US)}" to "IP")
        if (email.isNotBlank()) candidates.add("acct:${email.trim().lowercase(Locale.US)}" to "ACCOUNT")
        if (phone.isNotBlank()) candidates.add("acct:${phone.replace(Regex("[^\\d+]"), "")}" to "ACCOUNT")

        for ((rawKey, label) in candidates) {
            try {
                val hash = sha256Hex(rawKey)
                val snap = db(context).collection("blocked_access").document(hash).get().await()
                if (snap.exists() && snap.getBoolean("active") == true) {
                    val until = (snap.get("blockedUntilMillis") as? Number)?.toLong() ?: 0L
                    if (until == 0L || until > System.currentTimeMillis()) {
                        blocked = true
                        kind = label
                        untilMillis = until
                        reason = snap.getString("reason").orEmpty().ifBlank { "Блокування $label" }
                        break
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
            }
        }

        if (!blocked && cfg.countryBlockEnabled && geo.countryCode.isNotBlank()) {
            val blockedList = normalizeCountries(cfg.blockedCountries).split(",").filter { it.isNotBlank() }
            if (blockedList.contains(geo.countryCode)) {
                blocked = true
                kind = "COUNTRY"
                reason = "Регіон заблоковано (${geo.countryCode})"
            }
        }

        val showOverlay = blocked && cfg.fullScreenBlock && !isAdmin
        val incidentId = if (showOverlay) "INC_${UUID.randomUUID().toString().take(8).uppercase(Locale.US)}" else ""

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sig = "${geo.ip}|${geo.countryCode}|${if (showOverlay) "BLK" else "OK"}|${if (email.isNotBlank()) "R" else "G"}"
        if (cfg.loggingEnabled && (force || prefs.getString(KEY_LAST_VISIT_SIG, "") != sig)) {
            prefs.edit().putString(KEY_LAST_VISIT_SIG, sig).apply()
            logVisitorEvent(
                context = context,
                eventType = if (showOverlay) "BLOCKED_HIT" else "VISIT",
                geo = geo,
                isRegistered = email.isNotBlank() || phone.isNotBlank(),
                displayName = displayName,
                email = email,
                phone = phone,
                wasBlocked = showOverlay,
                blockReason = reason
            )
        }

        val status = if (showOverlay) {
            FullBlockStatus(
                isBlocked = true,
                kind = kind,
                reason = reason,
                message = cfg.blockMessage,
                untilMillis = untilMillis,
                ip = geo.ip,
                countryCode = geo.countryCode,
                countryName = geo.countryName,
                incidentId = incidentId
            )
        } else {
            FullBlockStatus(isBlocked = false)
        }

        AccessGuardState.update(
            AccessCheckResult(
                blocked = blocked && !isAdmin,
                blockedUntilMillis = untilMillis,
                blockLinks = blocked && !isAdmin,
                reason = reason,
                kind = kind
            )
        )
        return status
    }

    suspend fun logVisitorEvent(
        context: Context,
        eventType: String,
        geo: GeoSnapshot? = null,
        isRegistered: Boolean = false,
        accountDocId: String = "",
        displayName: String = "",
        email: String = "",
        phone: String = "",
        wasBlocked: Boolean = false,
        blockReason: String = ""
    ): Result<Unit> = runCatching {
        val g = geo ?: fetchGeoSnapshot(false)
        val dm = context.resources.displayMetrics
        val visitId = "v_${System.currentTimeMillis()}_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val payload = hashMapOf<String, Any>(
            "visitId" to visitId,
            "eventType" to eventType,
            "platform" to "ANDROID",
            "isRegistered" to isRegistered,
            "wasBlocked" to wasBlocked,
            "isProxyHint" to g.isProxyHint,
            "accountDocId" to accountDocId.take(128),
            "displayName" to displayName.take(120),
            "email" to email.take(160),
            "phone" to phone.take(40),
            "ip" to g.ip.take(64),
            "countryCode" to g.countryCode.take(8),
            "countryName" to g.countryName.take(80),
            "region" to g.region.take(80),
            "city" to g.city.take(80),
            "isp" to g.isp.take(140),
            "asn" to g.asn.take(40),
            "org" to g.org.take(140),
            "userAgent" to "YaHalyava-Android/${Build.VERSION.RELEASE} (${Build.MANUFACTURER}; ${Build.MODEL})".take(350),
            "deviceLabel" to getDeviceLabel(),
            "deviceId" to getDeviceId(context).take(128),
            "screen" to "${dm.widthPixels}x${dm.heightPixels}".take(40),
            "language" to Locale.getDefault().toLanguageTag().take(32),
            "timezone" to g.timezone.take(64),
            "referrer" to "",
            "entryUrl" to "app://yahalyava",
            "blockReason" to blockReason.take(300),
            "createdAtMillis" to System.currentTimeMillis(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db(context).collection("visitor_logs").document(visitId).set(payload).await()
        Unit
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun saveConfig(context: Context, cfg: SecurityConfig): Result<SecurityConfig> = runCatching {
        check(isVerifiedAdmin()) { "Потрібен вхід адміністратора Google ($ADMIN_EMAIL)" }
        val clean = cfg.copy(
            blockedCountries = normalizeCountries(cfg.blockedCountries),
            blockMessage = cfg.blockMessage.trim().take(400),
            updatedAtMillis = System.currentTimeMillis()
        )
        val map = hashMapOf<String, Any>(
            "loggingEnabled" to clean.loggingEnabled,
            "countryBlockEnabled" to clean.countryBlockEnabled,
            "fullScreenBlock" to clean.fullScreenBlock,
            "allowSearchBots" to clean.allowSearchBots,
            "blockedCountries" to clean.blockedCountries,
            "blockMessage" to clean.blockMessage,
            "updatedAtMillis" to clean.updatedAtMillis,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db(context).collection("security_config").document("global").set(map, SetOptions.merge()).await()
        logAudit(context, "CONFIG_UPDATE", clean.blockedCountries.ifBlank { "—" },
            "log=${clean.loggingEnabled}, geo=${clean.countryBlockEnabled}, full=${clean.fullScreenBlock}, bots=${clean.allowSearchBots}")
        clean
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun listVisitorLogs(context: Context, limit: Long = 150): Result<List<VisitorLogEntry>> = runCatching {
        check(isVerifiedAdmin()) { "Потрібен вхід адміністратора Google ($ADMIN_EMAIL)" }
        val snap = db(context).collection("visitor_logs")
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .limit(limit)
            .get().await()
        snap.documents.mapNotNull { doc ->
            val d = doc.data ?: return@mapNotNull null
            VisitorLogEntry(
                visitId = (d["visitId"] as? String).orEmpty().ifBlank { doc.id },
                eventType = (d["eventType"] as? String).orEmpty(),
                platform = (d["platform"] as? String).orEmpty(),
                isRegistered = d["isRegistered"] as? Boolean ?: false,
                wasBlocked = d["wasBlocked"] as? Boolean ?: false,
                isProxyHint = d["isProxyHint"] as? Boolean ?: false,
                accountDocId = (d["accountDocId"] as? String).orEmpty(),
                displayName = (d["displayName"] as? String).orEmpty(),
                email = (d["email"] as? String).orEmpty(),
                phone = (d["phone"] as? String).orEmpty(),
                ip = (d["ip"] as? String).orEmpty(),
                countryCode = (d["countryCode"] as? String).orEmpty(),
                countryName = (d["countryName"] as? String).orEmpty(),
                region = (d["region"] as? String).orEmpty(),
                city = (d["city"] as? String).orEmpty(),
                isp = (d["isp"] as? String).orEmpty(),
                asn = (d["asn"] as? String).orEmpty(),
                org = (d["org"] as? String).orEmpty(),
                userAgent = (d["userAgent"] as? String).orEmpty(),
                deviceLabel = (d["deviceLabel"] as? String).orEmpty(),
                deviceId = (d["deviceId"] as? String).orEmpty(),
                screen = (d["screen"] as? String).orEmpty(),
                language = (d["language"] as? String).orEmpty(),
                timezone = (d["timezone"] as? String).orEmpty(),
                referrer = (d["referrer"] as? String).orEmpty(),
                entryUrl = (d["entryUrl"] as? String).orEmpty(),
                blockReason = (d["blockReason"] as? String).orEmpty(),
                createdAtMillis = (d["createdAtMillis"] as? Number)?.toLong() ?: 0L
            )
        }
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun listAudit(context: Context, limit: Long = 60): Result<List<SecurityAuditEntry>> = runCatching {
        check(isVerifiedAdmin()) { "Потрібен вхід адміністратора Google ($ADMIN_EMAIL)" }
        val snap = db(context).collection("security_audit")
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .limit(limit)
            .get().await()
        snap.documents.mapNotNull { doc ->
            val d = doc.data ?: return@mapNotNull null
            SecurityAuditEntry(
                eventId = (d["eventId"] as? String).orEmpty().ifBlank { doc.id },
                action = (d["action"] as? String).orEmpty(),
                actorEmail = (d["actorEmail"] as? String).orEmpty(),
                actorUid = (d["actorUid"] as? String).orEmpty(),
                target = (d["target"] as? String).orEmpty(),
                details = (d["details"] as? String).orEmpty(),
                platform = (d["platform"] as? String).orEmpty(),
                ip = (d["ip"] as? String).orEmpty(),
                countryCode = (d["countryCode"] as? String).orEmpty(),
                createdAtMillis = (d["createdAtMillis"] as? Number)?.toLong() ?: 0L
            )
        }
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun logAudit(context: Context, action: String, target: String, details: String) {
        if (!isVerifiedAdmin()) return
        runCatching {
            val u = Firebase.auth.currentUser
            val g = cachedGeo ?: fetchGeoSnapshot(false)
            val id = "aud_${System.currentTimeMillis()}_${UUID.randomUUID().toString().replace("-", "").take(8)}"
            db(context).collection("security_audit").document(id).set(
                hashMapOf<String, Any>(
                    "eventId" to id,
                    "action" to action,
                    "actorEmail" to u?.email.orEmpty().take(160),
                    "actorUid" to u?.uid.orEmpty().take(128),
                    "target" to target.take(180),
                    "details" to details.take(500),
                    "platform" to "ANDROID",
                    "ip" to g.ip.take(64),
                    "countryCode" to g.countryCode.take(8),
                    "createdAtMillis" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun listManualBans(context: Context): Result<List<ManualBanEntry>> = runCatching {
        check(isVerifiedAdmin()) { "Потрібен вхід адміністратора Google ($ADMIN_EMAIL)" }
        val snap = db(context).collection("manual_bans").get().await()
        snap.documents.mapNotNull { doc ->
            val d = doc.data ?: return@mapNotNull null
            ManualBanEntry(
                hashId = (d["hashId"] as? String).orEmpty().ifBlank { doc.id },
                kind = (d["kind"] as? String).orEmpty(),
                rawValue = (d["rawValue"] as? String).orEmpty(),
                active = d["active"] as? Boolean ?: true,
                blockedUntilMillis = (d["blockedUntilMillis"] as? Number)?.toLong() ?: 0L,
                reason = (d["reason"] as? String).orEmpty(),
                createdAtMillis = (d["createdAtMillis"] as? Number)?.toLong() ?: 0L,
                createdBy = (d["createdBy"] as? String).orEmpty()
            )
        }.sortedByDescending { it.createdAtMillis }
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun addManualBan(
        context: Context,
        kind: String,
        rawValue: String,
        blockedUntilMillis: Long,
        reason: String
    ): Result<ManualBanEntry> = runCatching {
        check(isVerifiedAdmin()) { "Потрібен вхід адміністратора Google ($ADMIN_EMAIL)" }
        val cleanKind = if (kind in listOf("IP", "DEVICE", "ACCOUNT")) kind else "IP"
        val cleanVal = rawValue.trim()
        require(cleanVal.isNotBlank()) { "Введіть IP або ID пристрою" }
        val prefix = when (cleanKind) {
            "IP" -> "ip:"
            "DEVICE" -> "dev:"
            else -> "acct:"
        }
        val normalized = if (cleanKind == "DEVICE") cleanVal else cleanVal.lowercase(Locale.US)
        val hashId = sha256Hex(prefix + normalized)
        val cleanReason = reason.trim().ifBlank { "Підозріла активність / бот" }.take(400)
        val u = Firebase.auth.currentUser

        db(context).collection("blocked_access").document(hashId).set(
            hashMapOf<String, Any>(
                "active" to true,
                "blockedUntilMillis" to blockedUntilMillis.coerceAtLeast(0L),
                "blockLinks" to true,
                "reason" to cleanReason,
                "kind" to cleanKind,
                "ownerDocId" to "manual"
            )
        ).await()

        val entry = ManualBanEntry(
            hashId = hashId,
            kind = cleanKind,
            rawValue = cleanVal.take(160),
            active = true,
            blockedUntilMillis = blockedUntilMillis.coerceAtLeast(0L),
            reason = cleanReason,
            createdAtMillis = System.currentTimeMillis(),
            createdBy = u?.email.orEmpty().take(160)
        )
        db(context).collection("manual_bans").document(hashId).set(
            hashMapOf<String, Any>(
                "hashId" to entry.hashId,
                "kind" to entry.kind,
                "rawValue" to entry.rawValue,
                "active" to entry.active,
                "blockedUntilMillis" to entry.blockedUntilMillis,
                "reason" to entry.reason,
                "createdAtMillis" to entry.createdAtMillis,
                "createdBy" to entry.createdBy
            )
        ).await()
        logAudit(context, "BAN_ADD", "$cleanKind:$cleanVal", cleanReason)
        entry
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun removeManualBan(context: Context, ban: ManualBanEntry): Result<Unit> = runCatching {
        check(isVerifiedAdmin()) { "Потрібен вхід адміністратора Google ($ADMIN_EMAIL)" }
        db(context).collection("blocked_access").document(ban.hashId).delete().await()
        db(context).collection("manual_bans").document(ban.hashId).delete().await()
        logAudit(context, "BAN_REMOVE", "${ban.kind}:${ban.rawValue}", "Manual unblock")
        Unit
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun purgeOldLogs(context: Context, daysOld: Int = 30): Result<Int> = runCatching {
        check(isVerifiedAdmin()) { "Потрібен вхід адміністратора Google ($ADMIN_EMAIL)" }
        val cutoff = System.currentTimeMillis() - daysOld.coerceAtLeast(1) * 86_400_000L
        val snap = db(context).collection("visitor_logs")
            .whereLessThan("createdAtMillis", cutoff)
            .limit(100)
            .get().await()
        var deleted = 0
        for (doc in snap.documents) {
            doc.reference.delete().await()
            deleted++
        }
        if (deleted > 0) logAudit(context, "LOGS_PURGE", "${daysOld}d", "Deleted $deleted records")
        deleted
    }.onFailure { if (it is CancellationException) throw it }

    fun shareCyberpoliceReport(context: Context, items: List<VisitorLogEntry>, asJson: Boolean = false) {
        val now = System.currentTimeMillis()
        val body = if (asJson) {
            val arr = JSONArray()
            items.forEach { x ->
                arr.put(
                    JSONObject().apply {
                        put("visitId", x.visitId)
                        put("timeKyiv", formatKyivTime(x.createdAtMillis))
                        put("timeUtc", formatUtcTime(x.createdAtMillis))
                        put("eventType", x.eventType)
                        put("platform", x.platform)
                        put("isRegistered", x.isRegistered)
                        put("wasBlocked", x.wasBlocked)
                        put("ip", x.ip)
                        put("countryCode", x.countryCode)
                        put("countryName", x.countryName)
                        put("city", x.city)
                        put("isp", x.isp)
                        put("asn", x.asn)
                        put("isProxyHint", x.isProxyHint)
                        put("deviceLabel", x.deviceLabel)
                        put("deviceId", x.deviceId)
                        put("userAgent", x.userAgent)
                        put("screen", x.screen)
                        put("language", x.language)
                        put("timezone", x.timezone)
                        put("email", x.email)
                        put("phone", x.phone)
                        put("blockReason", x.blockReason)
                    }
                )
            }
            val root = JSONObject().apply {
                put("report", "YaHalyava Cyberpolice Security Incident Export")
                put("site", "https://yahalyva.pp.ua")
                put("ownerContact", ADMIN_EMAIL)
                put("generatedAtKyiv", formatKyivTime(now))
                put("generatedAtUtc", formatUtcTime(now))
                put("recordCount", items.size)
                put("records", arr)
            }.toString(2)
            "$root\nSHA-256: ${sha256Hex(root)}"
        } else {
            val blocks = items.mapIndexed { idx, x ->
                buildString {
                    appendLine("--- ЗАПИС #${idx + 1} (${x.visitId}) ---")
                    appendLine("Час (Київ):    ${formatKyivTime(x.createdAtMillis)}")
                    appendLine("Час (UTC):     ${formatUtcTime(x.createdAtMillis)}")
                    appendLine("Подія:         ${x.eventType} | Платформа: ${x.platform} | Заблоковано: ${if (x.wasBlocked) "ТАК" else "НІ"}")
                    appendLine("Статус:        ${if (x.isRegistered) "Зареєстрований" else "Гість"}${if (x.email.isNotBlank()) " | Email: ${x.email}" else ""}${if (x.phone.isNotBlank()) " | Тел: ${x.phone}" else ""}")
                    appendLine("IP-адреса:     ${x.ip.ifBlank { "—" }}${if (x.isProxyHint) " [МОЖЛИВИЙ VPN/PROXY]" else ""}")
                    appendLine("Локація:       ${listOf(x.countryCode, x.countryName, x.region, x.city).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "—" }}")
                    appendLine("Провайдер/ISP: ${listOf(x.isp, x.asn, x.org).filter { it.isNotBlank() }.joinToString(" | ").ifBlank { "—" }}")
                    appendLine("Пристрій/ОС:   ${x.deviceLabel.ifBlank { "—" }} | ID: ${x.deviceId.ifBlank { "—" }}")
                    appendLine("User-Agent:    ${x.userAgent.ifBlank { "—" }}")
                    appendLine("Екран/Мова/TZ: ${x.screen.ifBlank { "—" }} | ${x.language.ifBlank { "—" }} | ${x.timezone.ifBlank { "—" }}")
                    if (x.blockReason.isNotBlank()) appendLine("Причина блоку: ${x.blockReason}")
                }.trimEnd()
            }.joinToString("\n\n")
            val header = buildString {
                appendLine("============================================================")
                appendLine("ДОВІДКА ПРО ТЕХНІЧНУ АКТИВНІСТЬ / ІНЦИДЕНТ (ДЛЯ КІБЕРПОЛІЦІЇ)")
                appendLine("Портал: https://yahalyva.pp.ua | Контакт: $ADMIN_EMAIL")
                appendLine("Сформовано (Київ): ${formatKyivTime(now)}")
                appendLine("Сформовано (UTC):  ${formatUtcTime(now)}")
                appendLine("Кількість записів: ${items.size}")
                appendLine("============================================================")
                appendLine()
                append(blocks)
            }
            "$header\n\nSHA-256 (контрольна сума): ${sha256Hex(header)}"
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "YaHalyava — Довідка безпеки (${items.size} зап.)")
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, "Надіслати звіт (Кіберполіція)").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
