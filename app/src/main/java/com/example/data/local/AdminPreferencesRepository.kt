package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.HOLIDAY_MODE_AUTO
import com.example.data.model.PortalLanguage
import com.example.data.model.ThemeMode
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.adminDataStore: DataStore<Preferences> by preferencesDataStore(name = "yahalyava_prefs")

class AdminPreferencesRepository(private val context: Context) {

    val appContext: Context
        get() = context.applicationContext

    private object Keys {
        val ADMIN_EMAIL = stringPreferencesKey("admin_email")
        val PASSWORD_SALT = stringPreferencesKey("password_salt")
        val PASSWORD_HASH = stringPreferencesKey("password_hash")
        val RECOVERY_CODE_HASH = stringPreferencesKey("recovery_code_hash")
        val RECOVERY_EXPIRES_AT = longPreferencesKey("recovery_expires_at")
        val PORTAL_LANGUAGE = stringPreferencesKey("portal_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ADMIN_SESSION_MINUTES = intPreferencesKey("admin_session_minutes")
        val HUMOR_AUTO_ROTATE = booleanPreferencesKey("humor_auto_rotate")
        val HUMOR_INTERVAL_SECONDS = intPreferencesKey("humor_interval_seconds")
        val ADVERTISER_SESSION_ID = longPreferencesKey("advertiser_session_id")
        val USER_SESSION_ID = longPreferencesKey("user_session_id")
        val HOLIDAY_EFFECTS_ENABLED = booleanPreferencesKey("holiday_effects_enabled")
        val HOLIDAY_OVERRIDE_MODE = stringPreferencesKey("holiday_override_mode")
        val FCM_TOKEN = stringPreferencesKey("fcm_token")
        val FCM_TOPIC_NEW_CONTENT = booleanPreferencesKey("fcm_topic_new_content")
        val FCM_TOPIC_SITE_UPDATES = booleanPreferencesKey("fcm_topic_site_updates")
        val FCM_TOPIC_GIFT_ALERTS = booleanPreferencesKey("fcm_topic_gift_alerts")
        val LAST_GITHUB_FEED_VERSION = intPreferencesKey("last_github_feed_version")
        val LAST_GITHUB_SYNC_MILLIS = longPreferencesKey("last_github_sync_millis")
        val DISMISSED_UPDATE_VERSION_CODE = intPreferencesKey("dismissed_update_version_code")
        val LAST_PROMPTED_UPDATE_VERSION_CODE = intPreferencesKey("last_prompted_update_version_code")
        val DISMISSED_ANNOUNCEMENT_ID = stringPreferencesKey("dismissed_announcement_id")
        val LAST_PROMOTER_SYNC_MILLIS = longPreferencesKey("last_promoter_sync_millis")
        val AUTO_UPDATE_APP_MODE = booleanPreferencesKey("auto_update_app_mode")
        val ADMIN_EDITED_DEAL_KEYS = stringSetPreferencesKey("admin_edited_deal_keys")
        val LOCAL_PENDING_DEAL_KEYS = stringSetPreferencesKey("local_pending_deal_keys")
    }

    companion object {
        const val DEFAULT_ADMIN_EMAIL = "yarovoycoffe@gmail.com"
        private const val INITIAL_SALT_HEX = "7a91c4e208b53f16d490a2c7e8513b6f"
        private const val INITIAL_HASH_HEX =
            "e499c4c8ea763ec1edc11e240fca32383729f64a642a12e4b684c009e4fbd733"
        private const val PBKDF2_ITERATIONS = 10_000
        private const val RECOVERY_TTL_MS = 15 * 60 * 1000L
        const val DEFAULT_SESSION_MINUTES = 15
        const val DEFAULT_HUMOR_INTERVAL_SECONDS = 10
    }

    val portalLanguage: Flow<PortalLanguage> = context.adminDataStore.data.map { prefs ->
        PortalLanguage.fromCode(prefs[Keys.PORTAL_LANGUAGE] ?: PortalLanguage.UK.code)
    }

    val themeMode: Flow<ThemeMode> = context.adminDataStore.data.map { prefs ->
        ThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.code)
    }

    val adminSessionMinutes: Flow<Int> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_SESSION_MINUTES] ?: DEFAULT_SESSION_MINUTES
    }

    val humorAutoRotate: Flow<Boolean> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.HUMOR_AUTO_ROTATE] ?: true
    }

    val humorIntervalSeconds: Flow<Int> = context.adminDataStore.data.map { prefs ->
        (prefs[Keys.HUMOR_INTERVAL_SECONDS] ?: DEFAULT_HUMOR_INTERVAL_SECONDS).coerceIn(5, 120)
    }

    val holidayEffectsEnabled: Flow<Boolean> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.HOLIDAY_EFFECTS_ENABLED] ?: true
    }

    val holidayOverrideMode: Flow<String> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.HOLIDAY_OVERRIDE_MODE] ?: HOLIDAY_MODE_AUTO
    }

    val adminEmail: Flow<String> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL
    }

    val advertiserSessionId: Flow<Long?> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.ADVERTISER_SESSION_ID]
    }

    val userSessionId: Flow<Long?> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.USER_SESSION_ID]
    }

    val fcmToken: Flow<String> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.FCM_TOKEN] ?: ""
    }

    val fcmTopicNewContent: Flow<Boolean> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.FCM_TOPIC_NEW_CONTENT] ?: true
    }

    val fcmTopicSiteUpdates: Flow<Boolean> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.FCM_TOPIC_SITE_UPDATES] ?: true
    }

    val fcmTopicGiftAlerts: Flow<Boolean> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.FCM_TOPIC_GIFT_ALERTS] ?: true
    }

    val lastGitHubFeedVersion: Flow<Int> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.LAST_GITHUB_FEED_VERSION] ?: 0
    }

    val lastGitHubSyncMillis: Flow<Long> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.LAST_GITHUB_SYNC_MILLIS] ?: 0L
    }

    val lastPromoterSyncMillis: Flow<Long> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.LAST_PROMOTER_SYNC_MILLIS] ?: 0L
    }

    val dismissedUpdateVersionCode: Flow<Int> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.DISMISSED_UPDATE_VERSION_CODE] ?: 0
    }

    val lastPromptedUpdateVersionCode: Flow<Int> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.LAST_PROMPTED_UPDATE_VERSION_CODE] ?: 0
    }

    val dismissedAnnouncementId: Flow<String> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.DISMISSED_ANNOUNCEMENT_ID] ?: ""
    }

    val autoUpdateAppMode: Flow<Boolean> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.AUTO_UPDATE_APP_MODE] ?: true
    }

    val adminEditedDealKeys: Flow<Set<String>> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_EDITED_DEAL_KEYS] ?: emptySet()
    }

    val localPendingDealKeys: Flow<Set<String>> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.LOCAL_PENDING_DEAL_KEYS] ?: emptySet()
    }

    suspend fun setLanguage(language: PortalLanguage) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.PORTAL_LANGUAGE] = language.code
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.code
        }
    }

    suspend fun setAdminSessionMinutes(minutes: Int) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.ADMIN_SESSION_MINUTES] = minutes.coerceAtLeast(0)
        }
    }

    suspend fun setHumorAutoRotate(enabled: Boolean) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.HUMOR_AUTO_ROTATE] = enabled
        }
    }

    suspend fun setHumorIntervalSeconds(seconds: Int) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.HUMOR_INTERVAL_SECONDS] = seconds.coerceIn(5, 120)
        }
    }

    suspend fun saveHolidaySettings(enabled: Boolean, mode: String) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.HOLIDAY_EFFECTS_ENABLED] = enabled
            prefs[Keys.HOLIDAY_OVERRIDE_MODE] = mode.ifBlank { HOLIDAY_MODE_AUTO }
        }
    }

    suspend fun setAdvertiserSessionId(id: Long?) {
        context.adminDataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(Keys.ADVERTISER_SESSION_ID)
            } else {
                prefs[Keys.ADVERTISER_SESSION_ID] = id
            }
        }
    }

    suspend fun setUserSessionId(id: Long?) {
        context.adminDataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(Keys.USER_SESSION_ID)
            } else {
                prefs[Keys.USER_SESSION_ID] = id
            }
        }
    }

    suspend fun saveFcmToken(token: String) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.FCM_TOKEN] = token
        }
    }

    suspend fun saveFcmTopics(newContent: Boolean, siteUpdates: Boolean, giftAlerts: Boolean) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.FCM_TOPIC_NEW_CONTENT] = newContent
            prefs[Keys.FCM_TOPIC_SITE_UPDATES] = siteUpdates
            prefs[Keys.FCM_TOPIC_GIFT_ALERTS] = giftAlerts
        }
    }

    suspend fun saveGitHubSyncMetadata(feedVersion: Int, syncedAtMillis: Long) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.LAST_GITHUB_FEED_VERSION] = feedVersion
            prefs[Keys.LAST_GITHUB_SYNC_MILLIS] = syncedAtMillis
        }
    }

    suspend fun savePromoterSyncMillis(syncedAtMillis: Long) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.LAST_PROMOTER_SYNC_MILLIS] = syncedAtMillis
        }
    }

    suspend fun setDismissedUpdateVersionCode(versionCode: Int) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_UPDATE_VERSION_CODE] = versionCode
        }
    }

    suspend fun setLastPromptedUpdateVersionCode(versionCode: Int) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.LAST_PROMPTED_UPDATE_VERSION_CODE] = versionCode
        }
    }

    suspend fun setDismissedAnnouncementId(announcementId: String) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_ANNOUNCEMENT_ID] = announcementId
        }
    }

    suspend fun setAutoUpdateAppMode(enabled: Boolean) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.AUTO_UPDATE_APP_MODE] = enabled
        }
    }

    suspend fun markDealAdminEdited(syncKey: String) {
        val clean = syncKey.trim()
        if (clean.isBlank()) return
        context.adminDataStore.edit { prefs ->
            prefs[Keys.ADMIN_EDITED_DEAL_KEYS] = (prefs[Keys.ADMIN_EDITED_DEAL_KEYS] ?: emptySet()) + clean
            prefs[Keys.LOCAL_PENDING_DEAL_KEYS] = (prefs[Keys.LOCAL_PENDING_DEAL_KEYS] ?: emptySet()) + clean
        }
    }

    suspend fun clearLocalPendingDealKeys(keys: Set<String> = emptySet()) {
        context.adminDataStore.edit { prefs ->
            if (keys.isEmpty()) {
                prefs.remove(Keys.LOCAL_PENDING_DEAL_KEYS)
            } else {
                val remaining = (prefs[Keys.LOCAL_PENDING_DEAL_KEYS] ?: emptySet()) - keys
                prefs[Keys.LOCAL_PENDING_DEAL_KEYS] = remaining
            }
        }
    }

    suspend fun verifyCredentials(email: String, password: String): Boolean {
        val prefs = context.adminDataStore.data.first()
        val storedEmail = (prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL).trim()
        if (!email.trim().equals(storedEmail, ignoreCase = true)) {
            return false
        }
        val saltHex = prefs[Keys.PASSWORD_SALT] ?: INITIAL_SALT_HEX
        val expectedHashHex = prefs[Keys.PASSWORD_HASH] ?: INITIAL_HASH_HEX
        val computedHashHex = hashPassword(password, hexToBytes(saltHex))
        return MessageDigest.isEqual(
            computedHashHex.toByteArray(Charsets.UTF_8),
            expectedHashHex.toByteArray(Charsets.UTF_8)
        )
    }

    suspend fun initiatePasswordRecovery(emailInput: String): Result<String> {
        val prefs = context.adminDataStore.data.first()
        val storedEmail = (prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL).trim()
        if (!emailInput.trim().equals(storedEmail, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("EMAIL_MISMATCH"))
        }
        val code = generateSixDigitCode()
        val codeHash = sha256Hex(code)
        val expiresAt = System.currentTimeMillis() + RECOVERY_TTL_MS
        context.adminDataStore.edit { editPrefs ->
            editPrefs[Keys.RECOVERY_CODE_HASH] = codeHash
            editPrefs[Keys.RECOVERY_EXPIRES_AT] = expiresAt
        }
        return Result.success(code)
    }

    suspend fun completePasswordRecovery(
        emailInput: String,
        codeInput: String,
        newPassword: String
    ): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        val prefs = context.adminDataStore.data.first()
        val storedEmail = (prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL).trim()
        if (!emailInput.trim().equals(storedEmail, ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("EMAIL_MISMATCH"))
        }
        val expectedCodeHash = prefs[Keys.RECOVERY_CODE_HASH].orEmpty()
        val expiresAt = prefs[Keys.RECOVERY_EXPIRES_AT] ?: 0L
        if (expectedCodeHash.isBlank() || System.currentTimeMillis() > expiresAt) {
            return Result.failure(IllegalStateException("CODE_EXPIRED"))
        }
        val providedHash = sha256Hex(codeInput.trim())
        if (!MessageDigest.isEqual(
                providedHash.toByteArray(Charsets.UTF_8),
                expectedCodeHash.toByteArray(Charsets.UTF_8)
            )
        ) {
            return Result.failure(IllegalArgumentException("INVALID_CODE"))
        }
        updatePasswordInternal(newPassword)
        return Result.success(Unit)
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        val prefs = context.adminDataStore.data.first()
        val storedEmail = prefs[Keys.ADMIN_EMAIL] ?: DEFAULT_ADMIN_EMAIL
        if (!verifyCredentials(storedEmail, currentPassword)) {
            return Result.failure(IllegalArgumentException("WRONG_CURRENT_PASSWORD"))
        }
        updatePasswordInternal(newPassword)
        return Result.success(Unit)
    }

    suspend fun updateAdminEmail(newEmail: String): Result<Unit> {
        val trimmed = newEmail.trim()
        if (!trimmed.contains("@") || !trimmed.contains(".")) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        context.adminDataStore.edit { prefs ->
            prefs[Keys.ADMIN_EMAIL] = trimmed
        }
        return Result.success(Unit)
    }

    private suspend fun updatePasswordInternal(newPassword: String) {
        val newSalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val newHash = hashPassword(newPassword, newSalt)
        context.adminDataStore.edit { prefs ->
            prefs[Keys.PASSWORD_SALT] = bytesToHex(newSalt)
            prefs[Keys.PASSWORD_HASH] = newHash
            prefs.remove(Keys.RECOVERY_CODE_HASH)
            prefs.remove(Keys.RECOVERY_EXPIRES_AT)
        }
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        return bytesToHex(bytes)
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytesToHex(digest)
    }

    private fun generateSixDigitCode(): String {
        val num = SecureRandom().nextInt(900_000) + 100_000
        return num.toString()
    }

    private fun bytesToHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
