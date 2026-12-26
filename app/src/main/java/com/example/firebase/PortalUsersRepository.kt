package com.example.firebase

import android.content.Context
import android.os.Build
import android.util.Log
import com.example.R
import com.example.data.model.UserAccountEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID

data class CloudPortalUser(
    val docId: String = "",
    val firebaseUid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val region: String = "UA",
    val bonusPoints: Int = 0,
    val hunterBadge: String = "",
    val authProvider: String = "EMAIL_PHONE",
    val lastLoginMethod: String = "EMAIL_PHONE",
    val platform: String = "ANDROID",
    val deviceId: String = "",
    val deviceLabel: String = "",
    val registrationIp: String = "",
    val lastIp: String = "",
    val isActive: Boolean = true,
    val banUntilMillis: Long = 0L,
    val banReason: String = "",
    val blockLinks: Boolean = false,
    val blockDevice: Boolean = false,
    val blockIp: Boolean = false,
    val createdAtMillis: Long = 0L,
    val lastLoginAtMillis: Long = 0L
) {
    fun isCurrentlyRestricted(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!isActive) return true
        return banUntilMillis > nowMillis
    }
}

data class AccessCheckResult(
    val blocked: Boolean = false,
    val blockedUntilMillis: Long = 0L,
    val blockLinks: Boolean = false,
    val reason: String = "",
    val kind: String = ""
) {
    fun formatRemainingUk(nowMillis: Long = System.currentTimeMillis()): String {
        if (blockedUntilMillis <= 0L) return "назавжди"
        val diff = (blockedUntilMillis - nowMillis).coerceAtLeast(0L)
        if (diff <= 0L) return "0 хв"
        val mins = (diff + 59_999L) / 60_000L
        if (mins < 60L) return "ще $mins хв"
        val hours = mins / 60L
        if (hours < 48L) return "ще $hours год"
        val days = hours / 24L
        if (days < 60L) return "ще $days дн."
        if (days < 365L) return "ще ~${(days + 15L) / 30L} міс."
        return "ще ~${String.format("%.1f", days / 365.0)} р."
    }

    fun buildMessage(prefix: String): String {
        val dur = formatRemainingUk()
        val r = if (reason.isNotBlank()) " Причина: $reason" else ""
        return "⛔ $prefix ($dur).$r"
    }
}

/**
 * Thread-safe runtime guard queried by [openExternalUrlSafely].
 * Keeps browsing inside the app 100% open while blocking external outbound links
 * for restricted users / devices / IPs.
 */
object AccessGuardState {
    @Volatile
    private var current: AccessCheckResult = AccessCheckResult()

    fun update(next: AccessCheckResult) {
        current = next
    }

    fun snapshot(): AccessCheckResult {
        val snap = current
        if (!snap.blocked) return snap
        if (snap.blockedUntilMillis > 0L && snap.blockedUntilMillis <= System.currentTimeMillis()) {
            current = AccessCheckResult()
            return current
        }
        return snap
    }

    fun isBlocked(): Boolean = snapshot().blocked

    fun isLinksBlocked(): Boolean {
        val snap = snapshot()
        return snap.blocked && snap.blockLinks
    }

    fun blockedLinksMessage(): String =
        snapshot().buildMessage("Перехід за посиланнями тимчасово заблоковано адміністратором")
}

class PortalUsersRepository(private val appContext: Context) {

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }

    private val prefs by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    @Volatile
    private var cachedIp: String = ""

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank() && existing.startsWith("and_")) return existing
        val created = "and_${UUID.randomUUID().toString().replace("-", "").take(24)}"
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    fun getDeviceLabel(): String {
        val maker = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        val os = Build.VERSION.RELEASE.orEmpty()
        return "$maker $model (Android $os)".trim().take(140)
    }

    suspend fun fetchPublicIp(force: Boolean = false): String {
        if (!force && cachedIp.isNotBlank()) return cachedIp
        return withContext(Dispatchers.IO) {
            val urls = listOf(
                "https://api.ipify.org?format=json" to true,
                "https://api64.ipify.org?format=json" to true,
                "https://checkip.amazonaws.com" to false,
                "https://icanhazip.com" to false
            )
            for ((endpoint, isJson) in urls) {
                try {
                    val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5000
                        readTimeout = 5000
                        requestMethod = "GET"
                        useCaches = false
                    }
                    if (conn.responseCode in 200..299) {
                        val text = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                        val rawIp = if (isJson) {
                            JSONObject(text).optString("ip").trim()
                        } else {
                            text.lineSequence().firstOrNull().orEmpty().trim()
                        }
                        val ip = rawIp.take(60)
                        if (ip.isNotBlank() && (ip.contains('.') || ip.contains(':'))) {
                            cachedIp = ip
                            conn.disconnect()
                            return@withContext ip
                        }
                    }
                    conn.disconnect()
                } catch (_: Exception) {
                    // Best-effort lookup; fall back gracefully when offline
                }
            }
            cachedIp
        }
    }

    fun sha256Hex(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun makeSafeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)

    suspend fun checkAccessBlocked(
        email: String = "",
        phone: String = "",
        uid: String = ""
    ): AccessCheckResult {
        return try {
            val ip = fetchPublicIp()
            val deviceId = getOrCreateDeviceId()
            val candidates = buildList {
                add("dev:$deviceId" to "DEVICE")
                if (ip.isNotBlank()) add("ip:${ip.lowercase()}" to "IP")
                if (email.isNotBlank()) add("acct:${email.trim().lowercase()}" to "ACCOUNT")
                if (phone.isNotBlank()) {
                    val norm = phone.filter { it.isDigit() || it == '+' }
                    if (norm.isNotBlank()) add("acct:$norm" to "ACCOUNT")
                }
                if (uid.isNotBlank()) add("acct:uid:${uid.trim()}" to "ACCOUNT")
            }

            val now = System.currentTimeMillis()
            for ((rawKey, kind) in candidates) {
                val hash = sha256Hex(rawKey)
                val snap = runCatching {
                    db.collection(COLLECTION_BLOCKED).document(hash).get().await()
                }.getOrNull() ?: continue
                if (!snap.exists()) continue
                val active = snap.getBoolean("active") ?: false
                val until = snap.getLong("blockedUntilMillis") ?: 0L
                if (active && (until <= 0L || until > now)) {
                    val res = AccessCheckResult(
                        blocked = true,
                        blockedUntilMillis = until,
                        blockLinks = snap.getBoolean("blockLinks") ?: true,
                        reason = snap.getString("reason").orEmpty(),
                        kind = kind
                    )
                    AccessGuardState.update(res)
                    return res
                }
            }
            val clear = AccessCheckResult()
            AccessGuardState.update(clear)
            clear
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Access check skipped: ${e.message}")
            AccessGuardState.snapshot()
        }
    }

    suspend fun syncUserToCloud(
        user: UserAccountEntity,
        loginMethod: String
    ): Result<String> {
        return try {
            val ip = fetchPublicIp()
            val deviceId = getOrCreateDeviceId()
            val deviceLabel = getDeviceLabel()
            val authUser = Firebase.auth.currentUser
            val cleanEmail = user.email.trim().lowercase()
            val authEmail = authUser?.email.orEmpty().trim().lowercase()
            val normalizedMethod = loginMethod.ifBlank { user.authProvider }.uppercase()

            // CRITICAL: Only bind Firebase UID when THIS user actually authenticated with that
            // Firebase provider account. Otherwise registering a second Email/Phone account on
            // the same device would overwrite the previously signed-in Google user's uid_ doc!
            val matchesFirebaseUser = authUser != null &&
                (normalizedMethod == "GOOGLE" || normalizedMethod == "FACEBOOK") &&
                (cleanEmail.isBlank() || authEmail.isBlank() || authEmail == cleanEmail)
            val uid = if (matchesFirebaseUser) authUser?.uid.orEmpty() else ""

            val docId = when {
                uid.isNotBlank() -> makeSafeDocId("uid_$uid")
                cleanEmail.isNotBlank() -> makeSafeDocId("em_${sha256Hex(cleanEmail).take(24)}")
                user.phone.isNotBlank() -> makeSafeDocId("ph_${sha256Hex(user.phone.filter { it.isDigit() || it == '+' }).take(24)}")
                else -> makeSafeDocId("and_${user.id}")
            }
            val now = System.currentTimeMillis()
            val docRef = db.collection(COLLECTION_USERS).document(docId)

            val isAdmin = authEmail == "waveyaro@gmail.com"
            val canTryRead = uid.isNotBlank() || isAdmin
            val existing = if (canTryRead) {
                runCatching { docRef.get().await() }.getOrNull()
            } else null

            if (existing != null && existing.exists()) {
                val updates = mapOf<String, Any>(
                    "fullName" to user.fullName.trim().ifBlank { "Користувач" }.take(120),
                    "email" to cleanEmail.take(160),
                    "phone" to user.phone.trim().take(40),
                    "bonusPoints" to user.bonusPoints.coerceAtLeast(0),
                    "lastLoginMethod" to normalizedMethod,
                    "platform" to "ANDROID",
                    "deviceId" to deviceId.take(128),
                    "deviceLabel" to deviceLabel,
                    "lastIp" to ip.take(64),
                    "lastLoginAtMillis" to now,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf<String, Any>(
                    "docId" to docId,
                    "firebaseUid" to uid,
                    "fullName" to user.fullName.trim().ifBlank { "Користувач" }.take(120),
                    "email" to cleanEmail.take(160),
                    "phone" to user.phone.trim().take(40),
                    "region" to "UA",
                    "bonusPoints" to user.bonusPoints.coerceAtLeast(0),
                    "hunterBadge" to "",
                    "authProvider" to user.authProvider.ifBlank { normalizedMethod },
                    "lastLoginMethod" to normalizedMethod,
                    "platform" to "ANDROID",
                    "deviceId" to deviceId.take(128),
                    "deviceLabel" to deviceLabel,
                    "registrationIp" to ip.take(64),
                    "lastIp" to ip.take(64),
                    "isActive" to true,
                    "banUntilMillis" to 0L,
                    "banReason" to "",
                    "blockLinks" to false,
                    "blockDevice" to false,
                    "blockIp" to false,
                    "createdAtMillis" to user.createdAt.coerceAtLeast(0L),
                    "lastLoginAtMillis" to now,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Cloud user sync failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun adminListPortalUsers(): Result<List<CloudPortalUser>> {
        return try {
            val snap = db.collection(COLLECTION_USERS).get().await()
            val list = snap.documents.map { d ->
                CloudPortalUser(
                    docId = d.getString("docId") ?: d.id,
                    firebaseUid = d.getString("firebaseUid").orEmpty(),
                    fullName = d.getString("fullName").orEmpty().ifBlank { "Користувач" },
                    email = d.getString("email").orEmpty(),
                    phone = d.getString("phone").orEmpty(),
                    region = d.getString("region").orEmpty().ifBlank { "UA" },
                    bonusPoints = (d.getLong("bonusPoints") ?: 0L).toInt(),
                    hunterBadge = d.getString("hunterBadge").orEmpty(),
                    authProvider = d.getString("authProvider").orEmpty().ifBlank { "EMAIL_PHONE" },
                    lastLoginMethod = d.getString("lastLoginMethod").orEmpty()
                        .ifBlank { d.getString("authProvider").orEmpty().ifBlank { "EMAIL_PHONE" } },
                    platform = d.getString("platform").orEmpty().ifBlank { "UNKNOWN" },
                    deviceId = d.getString("deviceId").orEmpty(),
                    deviceLabel = d.getString("deviceLabel").orEmpty(),
                    registrationIp = d.getString("registrationIp").orEmpty(),
                    lastIp = d.getString("lastIp").orEmpty(),
                    isActive = d.getBoolean("isActive") ?: true,
                    banUntilMillis = d.getLong("banUntilMillis") ?: 0L,
                    banReason = d.getString("banReason").orEmpty(),
                    blockLinks = d.getBoolean("blockLinks") ?: false,
                    blockDevice = d.getBoolean("blockDevice") ?: false,
                    blockIp = d.getBoolean("blockIp") ?: false,
                    createdAtMillis = d.getLong("createdAtMillis") ?: 0L,
                    lastLoginAtMillis = d.getLong("lastLoginAtMillis") ?: 0L
                )
            }.sortedByDescending { maxOf(it.lastLoginAtMillis, it.createdAtMillis) }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminUpdateProfile(user: CloudPortalUser): Result<Unit> {
        return try {
            val payload = mapOf<String, Any>(
                "docId" to user.docId,
                "fullName" to user.fullName.trim().ifBlank { "Користувач" }.take(120),
                "email" to user.email.trim().lowercase().take(160),
                "phone" to user.phone.trim().take(40),
                "region" to user.region.trim().ifBlank { "UA" }.take(16),
                "bonusPoints" to user.bonusPoints.coerceAtLeast(0),
                "hunterBadge" to user.hunterBadge.trim().take(80),
                "authProvider" to user.authProvider.ifBlank { "EMAIL_PHONE" },
                "isActive" to user.isActive,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(COLLECTION_USERS).document(user.docId)
                .set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminModeratePortalUser(
        user: CloudPortalUser,
        allowLogin: Boolean,
        banUntilMillis: Long?,
        reason: String,
        blockDevice: Boolean,
        blockIp: Boolean,
        blockLinks: Boolean
    ): Result<Unit> {
        return try {
            val isUnban = allowLogin && (banUntilMillis == null || banUntilMillis <= 0L)
            val finalUntil = if (isUnban) 0L else (banUntilMillis ?: 0L).coerceAtLeast(0L)
            val finalActive = if (isUnban) true else allowLogin
            val finalLinks = !isUnban && blockLinks
            val finalDevice = !isUnban && blockDevice
            val finalIp = !isUnban && blockIp
            val finalReason = if (isUnban) "" else reason.trim().take(400)

            val patch = mapOf<String, Any>(
                "docId" to user.docId,
                "fullName" to user.fullName.trim().ifBlank { "Користувач" }.take(120),
                "authProvider" to user.authProvider.ifBlank { "EMAIL_PHONE" },
                "isActive" to finalActive,
                "banUntilMillis" to finalUntil,
                "banReason" to finalReason,
                "blockLinks" to finalLinks,
                "blockDevice" to finalDevice,
                "blockIp" to finalIp,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(COLLECTION_USERS).document(user.docId)
                .set(patch, SetOptions.merge()).await()

            val targets = buildList {
                if (user.email.isNotBlank()) add(Triple("acct:${user.email.trim().lowercase()}", "ACCOUNT", !isUnban))
                if (user.phone.isNotBlank()) {
                    val norm = user.phone.filter { it.isDigit() || it == '+' }
                    if (norm.isNotBlank()) add(Triple("acct:$norm", "ACCOUNT", !isUnban))
                }
                if (user.firebaseUid.isNotBlank()) add(Triple("acct:uid:${user.firebaseUid.trim()}", "ACCOUNT", !isUnban))
                if (user.deviceId.isNotBlank()) add(Triple("dev:${user.deviceId.trim()}", "DEVICE", finalDevice))
                if (user.lastIp.isNotBlank()) add(Triple("ip:${user.lastIp.trim().lowercase()}", "IP", finalIp))
                if (user.registrationIp.isNotBlank() && user.registrationIp != user.lastIp) {
                    add(Triple("ip:${user.registrationIp.trim().lowercase()}", "IP", finalIp))
                }
            }

            for ((rawKey, kind, active) in targets) {
                val ref = db.collection(COLLECTION_BLOCKED).document(sha256Hex(rawKey))
                if (!active) {
                    runCatching { ref.delete().await() }
                } else {
                    ref.set(
                        mapOf(
                            "active" to true,
                            "blockedUntilMillis" to finalUntil,
                            "blockLinks" to finalLinks,
                            "reason" to finalReason,
                            "kind" to kind,
                            "ownerDocId" to user.docId,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminDeletePortalUser(user: CloudPortalUser): Result<Unit> {
        return try {
            adminModeratePortalUser(
                user = user,
                allowLogin = true,
                banUntilMillis = null,
                reason = "",
                blockDevice = false,
                blockIp = false,
                blockLinks = false
            )
            db.collection(COLLECTION_USERS).document(user.docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "PortalUsersRepo"
        private const val PREFS_NAME = "yahalyava_device_prefs"
        private const val KEY_DEVICE_ID = "persistent_device_id"
        const val COLLECTION_USERS = "portal_users"
        const val COLLECTION_BLOCKED = "blocked_access"
    }
}
