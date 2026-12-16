package com.example.data.local

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat

class ApkInstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ApkAutoUpdater.ACTION_APK_INSTALL_STATUS) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val rawMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        val versionCode = intent.getIntExtra(ApkAutoUpdater.EXTRA_APK_VERSION_CODE, 0)

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
                if (confirmIntent != null) {
                    ApkAutoUpdater.dispatchPendingConfirmation(context, confirmIntent)
                } else {
                    ApkAutoUpdater.emitInstallEvent(
                        ApkInstallEvent.Failed(
                            reason = ApkInstallFailureReason.OTHER,
                            detail = "MISSING_CONFIRM_INTENT",
                            versionCode = versionCode
                        )
                    )
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                ApkAutoUpdater.clearCachedApks(context.applicationContext)
                ApkAutoUpdater.emitInstallEvent(ApkInstallEvent.Succeeded(versionCode))
            }

            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                ApkAutoUpdater.emitInstallEvent(ApkInstallEvent.Cancelled(versionCode))
            }

            else -> {
                val reason = classifyFailure(status, rawMessage)
                if (reason == ApkInstallFailureReason.INVALID_APK) {
                    ApkAutoUpdater.clearCachedApks(context.applicationContext)
                }
                ApkAutoUpdater.emitInstallEvent(
                    ApkInstallEvent.Failed(
                        reason = reason,
                        detail = rawMessage.ifBlank { "STATUS_$status" },
                        versionCode = versionCode
                    )
                )
            }
        }
    }

    private fun classifyFailure(status: Int, rawMessage: String): ApkInstallFailureReason {
        val upper = rawMessage.uppercase()
        return when {
            upper.contains("UPDATE_INCOMPATIBLE") || upper.contains("SIGNATURE") ->
                ApkInstallFailureReason.SIGNATURE_MISMATCH
            upper.contains("DOWNGRADE") ->
                ApkInstallFailureReason.VERSION_DOWNGRADE
            status == PackageInstaller.STATUS_FAILURE_CONFLICT ->
                ApkInstallFailureReason.SIGNATURE_MISMATCH
            status == PackageInstaller.STATUS_FAILURE_INCOMPATIBLE ->
                ApkInstallFailureReason.INCOMPATIBLE
            status == PackageInstaller.STATUS_FAILURE_INVALID ->
                ApkInstallFailureReason.INVALID_APK
            status == PackageInstaller.STATUS_FAILURE_STORAGE ->
                ApkInstallFailureReason.INSUFFICIENT_STORAGE
            else ->
                ApkInstallFailureReason.OTHER
        }
    }
}
