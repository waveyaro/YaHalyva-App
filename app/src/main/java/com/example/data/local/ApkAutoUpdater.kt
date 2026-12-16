package com.example.data.local

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.example.BuildConfig
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.lang.ref.WeakReference
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext

enum class ApkInstallFailureReason {
    SIGNATURE_MISMATCH,
    VERSION_DOWNGRADE,
    PACKAGE_MISMATCH,
    INVALID_APK,
    INSUFFICIENT_STORAGE,
    INCOMPATIBLE,
    OTHER
}

sealed interface ApkInstallEvent {
    data object InstallerOpened : ApkInstallEvent
    data class Succeeded(val versionCode: Int) : ApkInstallEvent
    data class Cancelled(val versionCode: Int) : ApkInstallEvent
    data class Failed(
        val reason: ApkInstallFailureReason,
        val detail: String,
        val versionCode: Int
    ) : ApkInstallEvent
}

sealed interface ApkVerificationResult {
    data class Valid(
        val versionCode: Long,
        val versionName: String,
        val signingSha256: String?
    ) : ApkVerificationResult

    data class Invalid(
        val reason: ApkInstallFailureReason,
        val detail: String
    ) : ApkVerificationResult
}

object ApkAutoUpdater {
    const val ACTION_APK_INSTALL_STATUS = "com.example.action.APK_INSTALL_STATUS"
    const val EXTRA_APK_VERSION_CODE = "extra_apk_version_code"

    private const val UPDATES_DIR = "updates"
    private const val MIN_VALID_APK_BYTES = 100_000L
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 90_000
    private const val MAX_REDIRECTS = 6
    private const val MAX_DOWNLOAD_ATTEMPTS = 3

    private val mainHandler: Handler by lazy { Handler(Looper.getMainLooper()) }
    private val _installEvents = MutableSharedFlow<ApkInstallEvent>(extraBufferCapacity = 8)
    val installEvents: SharedFlow<ApkInstallEvent> = _installEvents.asSharedFlow()

    @Volatile
    private var foregroundActivityRef: WeakReference<Activity>? = null

    fun setForegroundActivity(activity: Activity?) {
        foregroundActivityRef = activity?.let(::WeakReference)
    }

    internal fun emitInstallEvent(event: ApkInstallEvent) {
        _installEvents.tryEmit(event)
    }

    internal fun dispatchPendingConfirmation(context: Context, confirmIntent: Intent) {
        mainHandler.post {
            val activity = foregroundActivityRef?.get()?.takeIf { !it.isFinishing && !it.isDestroyed }
            val launched = runCatching {
                if (activity != null) {
                    activity.startActivity(confirmIntent)
                } else {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.applicationContext.startActivity(confirmIntent)
                }
                true
            }.getOrElse { err ->
                emitInstallEvent(
                    ApkInstallEvent.Failed(
                        reason = ApkInstallFailureReason.OTHER,
                        detail = err.message ?: "CONFIRM_LAUNCH_FAILED",
                        versionCode = 0
                    )
                )
                false
            }
            if (launched) {
                emitInstallEvent(ApkInstallEvent.InstallerOpened)
            }
        }
    }

    fun updatesDirectory(context: Context): File =
        File(context.cacheDir, UPDATES_DIR).apply { if (!exists()) mkdirs() }

    fun targetApkFile(context: Context, versionCode: Int, cacheTag: String = ""): File {
        val safeTag = cacheTag.replace(Regex("[^A-Za-z0-9_-]"), "").take(24)
        val suffix = if (safeTag.isNotEmpty()) "-$safeTag" else ""
        return File(updatesDirectory(context), "YaHalyava-v$versionCode$suffix.apk")
    }

    fun isApkCached(context: Context, versionCode: Int, cacheTag: String = ""): Boolean {
        val file = targetApkFile(context, versionCode, cacheTag)
        return isValidApkFile(file)
    }

    fun clearCachedApks(context: Context) {
        val dir = File(context.cacheDir, UPDATES_DIR)
        if (!dir.exists()) return
        dir.listFiles()?.forEach { file ->
            runCatching { file.delete() }
        }
    }

    internal fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || !file.isFile || file.length() < MIN_VALID_APK_BYTES) {
            return false
        }
        return runCatching {
            FileInputStream(file).use { input ->
                val b0 = input.read()
                val b1 = input.read()
                b0 == 0x50 && b1 == 0x4B // 'P', 'K' ZIP/APK magic bytes
            }
        }.getOrDefault(false)
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openUninstallAppDialog(context: Context): Boolean {
        val pkgUri = Uri.parse("package:${context.packageName}")
        val deleteLaunched = runCatching {
            val intent = Intent(Intent.ACTION_DELETE, pkgUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (deleteLaunched) return true
        return runCatching {
            val detailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(detailsIntent)
            true
        }.getOrDefault(false)
    }

    fun getInstalledSigningSha256(context: Context): String? {
        return runCatching {
            val info = getInstalledPackageInfo(context) ?: return null
            extractSigningSha256Set(info).firstOrNull()
        }.getOrNull()
    }

    fun verifyApkForUpdate(context: Context, apkFile: File): ApkVerificationResult {
        if (!isValidApkFile(apkFile)) {
            return ApkVerificationResult.Invalid(ApkInstallFailureReason.INVALID_APK, "INVALID_OR_TOO_SMALL")
        }
        val installedInfo = runCatching { getInstalledPackageInfo(context) }.getOrNull()
            ?: return ApkVerificationResult.Invalid(ApkInstallFailureReason.OTHER, "INSTALLED_INFO_UNAVAILABLE")
        val archiveInfo = runCatching { getArchivePackageInfo(context, apkFile.absolutePath) }.getOrNull()
            ?: return ApkVerificationResult.Invalid(ApkInstallFailureReason.INVALID_APK, "ARCHIVE_PARSE_FAILED")

        if (archiveInfo.packageName != context.packageName) {
            return ApkVerificationResult.Invalid(
                ApkInstallFailureReason.PACKAGE_MISMATCH,
                "${archiveInfo.packageName} != ${context.packageName}"
            )
        }

        val installedCode = PackageInfoCompat.getLongVersionCode(installedInfo)
        val archiveCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
        if (archiveCode < installedCode) {
            return ApkVerificationResult.Invalid(
                ApkInstallFailureReason.VERSION_DOWNGRADE,
                "APK #$archiveCode < #$installedCode"
            )
        }

        val installedSigners = extractSigningSha256Set(installedInfo)
        val archiveSigners = extractSigningSha256Set(archiveInfo)
        if (installedSigners.isNotEmpty() && archiveSigners.isNotEmpty() && installedSigners.intersect(archiveSigners).isEmpty()) {
            return ApkVerificationResult.Invalid(
                ApkInstallFailureReason.SIGNATURE_MISMATCH,
                "CERT_MISMATCH"
            )
        }

        return ApkVerificationResult.Valid(
            versionCode = archiveCode,
            versionName = archiveInfo.versionName.orEmpty().ifBlank { "1.0.$archiveCode" },
            signingSha256 = archiveSigners.firstOrNull()
        )
    }

    suspend fun installApkWithPackageInstaller(
        context: Context,
        apkFile: File,
        expectedVersionCode: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isValidApkFile(apkFile)) {
            return@withContext Result.failure(IllegalStateException("INVALID_APK_FILE"))
        }
        if (!canInstallPackages(context)) {
            return@withContext Result.failure(SecurityException("INSTALL_PERMISSION_REQUIRED"))
        }
        val appContext = context.applicationContext
        val installer = appContext.packageManager.packageInstaller
        runCatching {
            installer.mySessions.forEach { sessionInfo ->
                if (!sessionInfo.isActive) {
                    runCatching { installer.abandonSession(sessionInfo.sessionId) }
                }
            }
        }

        var sessionId = -1
        var committed = false
        try {
            val fileLength = apkFile.length()
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(appContext.packageName)
                setSize(fileLength)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    setInstallReason(PackageManager.INSTALL_REASON_USER)
                }
            }
            sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                session.openWrite("YaHalyava-update.apk", 0L, fileLength).use { out ->
                    FileInputStream(apkFile).use { input ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            out.write(buffer, 0, read)
                        }
                    }
                    session.fsync(out)
                }
                val callbackIntent = Intent(appContext, ApkInstallResultReceiver::class.java).apply {
                    action = ACTION_APK_INSTALL_STATUS
                    putExtra(EXTRA_APK_VERSION_CODE, expectedVersionCode)
                }
                val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val statusIntent = PendingIntent.getBroadcast(appContext, sessionId, callbackIntent, pendingFlags)
                session.commit(statusIntent.intentSender)
                committed = true
            }
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            val fallbackLaunched = launchLegacyApkInstaller(appContext, apkFile)
            if (fallbackLaunched) {
                emitInstallEvent(ApkInstallEvent.InstallerOpened)
                Result.success(Unit)
            } else {
                Result.failure(t)
            }
        } finally {
            if (!committed && sessionId != -1) {
                runCatching { installer.abandonSession(sessionId) }
            }
        }
    }

    fun launchLegacyApkInstaller(context: Context, apkFile: File): Boolean {
        if (!isValidApkFile(apkFile)) return false
        return runCatching {
            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        versionCode: Int,
        cacheTag: String = "",
        expectedSizeBytes: Long = -1L,
        expectedSha256: String = "",
        forceRedownload: Boolean = false,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val destFile = targetApkFile(context, versionCode, cacheTag)
        if (!forceRedownload && isCachedApkIntact(destFile, expectedSizeBytes, expectedSha256)) {
            onProgress(100)
            return@withContext Result.success(destFile)
        }
        if (destFile.exists()) {
            runCatching { destFile.delete() }
        }

        val tmpFile = File(updatesDirectory(context), "${destFile.name}.tmp")
        runCatching { tmpFile.delete() }

        updatesDirectory(context).listFiles()?.forEach { old ->
            if (old.name != destFile.name && old.name != tmpFile.name) {
                runCatching { old.delete() }
            }
        }

        var lastError: Throwable? = null
        var activeEtag: String? = null

        for (attempt in 1..MAX_DOWNLOAD_ATTEMPTS) {
            var conn: HttpURLConnection? = null
            try {
                val canResume = tmpFile.exists() && tmpFile.length() > 0L && !activeEtag.isNullOrBlank()
                val existingBytes = if (canResume) tmpFile.length() else 0L
                if (!canResume && tmpFile.exists()) {
                    runCatching { tmpFile.delete() }
                }

                conn = openWithRedirects(
                    initialUrl = apkUrl,
                    resumeFromBytes = existingBytes,
                    ifRangeEtag = if (canResume) activeEtag else null
                )
                val code = conn.responseCode
                if (code == 416) {
                    activeEtag = null
                    runCatching { tmpFile.delete() }
                    continue
                }
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP_$code")
                }

                val responseEtag = conn.getHeaderField("ETag")?.trim()?.takeIf { it.isNotEmpty() }
                val isPartial = code == HttpURLConnection.HTTP_PARTIAL && canResume
                if (!isPartial) {
                    activeEtag = responseEtag
                    if (tmpFile.exists()) runCatching { tmpFile.delete() }
                }

                val contentLen = conn.contentLengthLong
                val baseBytes = if (isPartial) existingBytes else 0L
                val totalBytes = when {
                    contentLen > 0L -> baseBytes + contentLen
                    expectedSizeBytes > 0L -> expectedSizeBytes
                    else -> -1L
                }
                var downloadedBytes = baseBytes
                var lastReportedPct = if (totalBytes > 0L) {
                    ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                } else {
                    0
                }

                onProgress(lastReportedPct)
                conn.inputStream.use { input ->
                    FileOutputStream(tmpFile, isPartial).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            if (totalBytes > 0L) {
                                val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                if (pct >= lastReportedPct + 2) {
                                    lastReportedPct = pct
                                    onProgress(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }

                if (contentLen > 0L && downloadedBytes != baseBytes + contentLen) {
                    throw IllegalStateException("INCOMPLETE_DOWNLOAD")
                }
                if (expectedSizeBytes > 0L && tmpFile.length() != expectedSizeBytes) {
                    activeEtag = null
                    runCatching { tmpFile.delete() }
                    throw IllegalStateException("SIZE_MISMATCH")
                }
                if (!isValidApkFile(tmpFile)) {
                    activeEtag = null
                    runCatching { tmpFile.delete() }
                    throw IllegalStateException("INVALID_APK_FILE")
                }
                if (expectedSha256.isNotBlank() && !sha256Hex(tmpFile).equals(expectedSha256.trim(), ignoreCase = true)) {
                    activeEtag = null
                    runCatching { tmpFile.delete() }
                    throw IllegalStateException("CHECKSUM_MISMATCH")
                }

                if (destFile.exists()) destFile.delete()
                if (!tmpFile.renameTo(destFile)) {
                    tmpFile.copyTo(destFile, overwrite = true)
                    tmpFile.delete()
                }
                onProgress(100)
                return@withContext Result.success(destFile)
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                lastError = t
            } finally {
                conn?.disconnect()
            }
        }

        runCatching { tmpFile.delete() }
        Result.failure(lastError ?: IllegalStateException("DOWNLOAD_FAILED"))
    }

    private fun isCachedApkIntact(file: File, expectedSizeBytes: Long, expectedSha256: String): Boolean {
        if (!isValidApkFile(file)) return false
        if (expectedSizeBytes > 0L && file.length() != expectedSizeBytes) return false
        if (expectedSha256.isNotBlank()) {
            val actual = runCatching { sha256Hex(file) }.getOrNull() ?: return false
            if (!actual.equals(expectedSha256.trim(), ignoreCase = true)) return false
        }
        return true
    }

    private fun getInstalledPackageInfo(context: Context): PackageInfo? {
        val pm = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        }
    }

    private fun getArchivePackageInfo(context: Context, archivePath: String): PackageInfo? {
        val pm = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                archivePath,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(archivePath, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(archivePath, PackageManager.GET_SIGNATURES)
        }
    }

    private fun extractSigningSha256Set(info: PackageInfo): Set<String> {
        val signatures: List<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo
            if (signingInfo != null) {
                val raw = if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
                raw?.toList().orEmpty()
            } else {
                emptyList()
            }
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.toList().orEmpty()
        }
        return signatures.mapNotNull { sig ->
            runCatching { sha256Hex(sig.toByteArray()) }.getOrNull()
        }.toSet()
    }

    private fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(bytes).joinToString("") { "%02x".format(it) }
    }

    private fun openWithRedirects(
        initialUrl: String,
        resumeFromBytes: Long = 0L,
        ifRangeEtag: String? = null
    ): HttpURLConnection {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects < MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty("User-Agent", "YaHalyava-Android/${BuildConfig.VERSION_NAME}")
                if (resumeFromBytes > 0L) {
                    setRequestProperty("Range", "bytes=$resumeFromBytes-")
                    if (!ifRangeEtag.isNullOrBlank()) {
                        setRequestProperty("If-Range", ifRangeEtag)
                    }
                }
            }
            val status = conn.responseCode
            if (status in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("EMPTY_REDIRECT")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
                redirects++
                continue
            }
            return conn
        }
        throw IllegalStateException("TOO_MANY_REDIRECTS")
    }
}
