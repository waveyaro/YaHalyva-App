package com.example.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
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
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Keep
@IgnoreExtraProperties
data class MediaCdnConfig(
    val provider: String = "CLOUDINARY",
    val cloudinaryCloudName: String = "",
    val cloudinaryUploadPreset: String = "",
    val imagekitEndpoint: String = "",
    val autoOptimize: Boolean = true,
    val defaultMaxWidth: Int = 1280,
    val updatedAtMillis: Long = 0L
) {
    val isCloudinaryReady: Boolean
        get() = provider == "CLOUDINARY" &&
            MediaConfigRepository.cleanCloudName(cloudinaryCloudName).isNotEmpty() &&
            MediaConfigRepository.cleanPreset(cloudinaryUploadPreset).isNotEmpty()
}

object MediaConfigRepository {
    private const val COLLECTION = "media_config"
    private const val DOC_ID = "global"

    private val _config = MutableStateFlow(MediaCdnConfig())
    val config: StateFlow<MediaCdnConfig> = _config.asStateFlow()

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

    suspend fun refreshOnce(context: Context): MediaCdnConfig = withContext(Dispatchers.IO) {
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
        draft: MediaCdnConfig
    ): Result<MediaCdnConfig> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            val safeProvider = draft.provider.uppercase(Locale.ROOT).let {
                if (it == "CLOUDINARY" || it == "GITHUB" || it == "URL_ONLY") it else "CLOUDINARY"
            }
            val clean = draft.copy(
                provider = safeProvider,
                cloudinaryCloudName = cleanCloudName(draft.cloudinaryCloudName),
                cloudinaryUploadPreset = cleanPreset(draft.cloudinaryUploadPreset),
                imagekitEndpoint = cleanImageKitEndpoint(draft.imagekitEndpoint),
                defaultMaxWidth = draft.defaultMaxWidth.coerceIn(640, 1920),
                updatedAtMillis = now
            )
            val payload = hashMapOf<String, Any>(
                "provider" to clean.provider,
                "cloudinaryCloudName" to clean.cloudinaryCloudName,
                "cloudinaryUploadPreset" to clean.cloudinaryUploadPreset,
                "imagekitEndpoint" to clean.imagekitEndpoint,
                "autoOptimize" to clean.autoOptimize,
                "defaultMaxWidth" to clean.defaultMaxWidth,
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

    fun cleanCloudName(raw: String): String =
        raw.trim().lowercase(Locale.ROOT).replace(Regex("[^a-z0-9_-]"), "").take(64)

    fun cleanPreset(raw: String): String =
        raw.trim().replace(Regex("[^A-Za-z0-9_-]"), "").take(80)

    fun cleanImageKitEndpoint(raw: String): String {
        val t = raw.trim()
        if (!Regex("^https://ik\\.imagekit\\.io/[A-Za-z0-9_/-]+", RegexOption.IGNORE_CASE).containsMatchIn(t)) {
            return ""
        }
        return t.trimEnd('/').take(200)
    }

    /**
     * Automatically injects WebP/AVIF + smart compression + width limit on Cloudinary / ImageKit URLs.
     */
    fun optimizeImageUrl(rawUrl: String, maxWidth: Int = _config.value.defaultMaxWidth): String {
        val u = rawUrl.trim()
        if (u.isEmpty() || !u.lowercase(Locale.ROOT).startsWith("https://") || !_config.value.autoOptimize) {
            return u
        }
        val w = maxWidth.coerceIn(640, 1920)
        if (Regex("^https://res\\.cloudinary\\.com/[^/]+/image/upload/", RegexOption.IGNORE_CASE).containsMatchIn(u)) {
            if (Regex("/image/upload/[^/]*f_auto", RegexOption.IGNORE_CASE).containsMatchIn(u)) return u
            return u.replaceFirst(Regex("/image/upload/", RegexOption.IGNORE_CASE), "/image/upload/f_auto,q_auto,w_${w},c_limit/")
        }
        if (u.lowercase(Locale.ROOT).startsWith("https://ik.imagekit.io/")) {
            if (Regex("[?&]tr=", RegexOption.IGNORE_CASE).containsMatchIn(u)) return u
            val sep = if (u.contains('?')) "&" else "?"
            return "${u}${sep}tr=w-$w,q-82,f-auto"
        }
        return u
    }

    /**
     * Unsigned Cloudinary image upload (no API secret stored on device, saves GitHub limits).
     */
    suspend fun uploadImageToCloudinary(
        context: Context,
        uri: Uri,
        cfg: MediaCdnConfig = _config.value
    ): Result<String> = withContext(Dispatchers.IO) {
        val cloudName = cleanCloudName(cfg.cloudinaryCloudName)
        val preset = cleanPreset(cfg.cloudinaryUploadPreset)
        if (cloudName.isEmpty() || preset.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("CLOUDINARY_NOT_CONFIGURED"))
        }
        var conn: HttpURLConnection? = null
        try {
            val jpegBytes = decodeAndResizeToJpeg(context.applicationContext, uri, cfg.defaultMaxWidth)
            val boundary = "----YaHalyavaBoundary${System.currentTimeMillis()}"
            val encodedCloud = URLEncoder.encode(cloudName, "UTF-8")
            val endpoint = "https://api.cloudinary.com/v1_1/$encodedCloud/image/upload"

            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                requestMethod = "POST"
                doOutput = true
                useCaches = false
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                setRequestProperty("Accept", "application/json")
            }

            DataOutputStream(conn.outputStream).use { out ->
                fun writeField(name: String, value: String) {
                    out.writeBytes("--$boundary\r\n")
                    out.writeBytes("Content-Disposition: form-data; name=\"$name\"\r\n\r\n")
                    out.write(value.toByteArray(Charsets.UTF_8))
                    out.writeBytes("\r\n")
                }
                writeField("upload_preset", preset)
                writeField("folder", "yahalyava/banners")
                out.writeBytes("--$boundary\r\n")
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"yh-banner.jpg\"\r\n")
                out.writeBytes("Content-Type: image/jpeg\r\n\r\n")
                out.write(jpegBytes)
                out.writeBytes("\r\n--$boundary--\r\n")
                out.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val bodyText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                val json = JSONObject(bodyText)
                val secureUrl = json.optString("secure_url", "").trim()
                if (secureUrl.startsWith("https://", ignoreCase = true)) {
                    Result.success(optimizeImageUrl(secureUrl, cfg.defaultMaxWidth))
                } else {
                    Result.failure(IllegalStateException("Cloudinary не повернув https:// посилання"))
                }
            } else {
                val errMsg = runCatching {
                    JSONObject(bodyText).optJSONObject("error")?.optString("message").orEmpty()
                }.getOrDefault("")
                Result.failure(IllegalStateException("Cloudinary: ${errMsg.ifBlank { "HTTP $code" }}"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    private fun decodeAndResizeToJpeg(context: Context, uri: Uri, maxW: Int): ByteArray {
        val safeMaxW = maxW.coerceIn(640, 1920)
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: throw IllegalStateException("Не вдалося прочитати вибраний файл")

        var sample = 1
        if (bounds.outWidth > 0) {
            while ((bounds.outWidth / sample) > safeMaxW * 2) sample *= 2
        }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IllegalStateException("Не вдалося відкрити картинку")

        var scaled: Bitmap = decoded
        var flattened: Bitmap? = null
        try {
            if (decoded.width > safeMaxW) {
                val targetH = max(1, (decoded.height * (safeMaxW.toFloat() / decoded.width)).roundToInt())
                scaled = Bitmap.createScaledBitmap(decoded, safeMaxW, targetH, true)
            }
            val rgb = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
            flattened = rgb
            Canvas(rgb).apply {
                drawColor(Color.WHITE)
                drawBitmap(scaled, 0f, 0f, null)
            }
            val out = ByteArrayOutputStream()
            rgb.compress(Bitmap.CompressFormat.JPEG, 82, out)
            val bytes = out.toByteArray()
            if (bytes.isEmpty()) throw IllegalStateException("Порожнє зображення після стиснення")
            return bytes
        } finally {
            runCatching { flattened?.recycle() }
            if (scaled !== decoded) runCatching { scaled.recycle() }
            runCatching { decoded.recycle() }
        }
    }

    private fun parseSnapshot(snap: DocumentSnapshot): MediaCdnConfig {
        val d = MediaCdnConfig()
        val maxW = runCatching { snap.getLong("defaultMaxWidth") }.getOrNull()?.toInt() ?: d.defaultMaxWidth
        return MediaCdnConfig(
            provider = snap.getString("provider")?.uppercase(Locale.ROOT) ?: d.provider,
            cloudinaryCloudName = snap.getString("cloudinaryCloudName").orEmpty(),
            cloudinaryUploadPreset = snap.getString("cloudinaryUploadPreset").orEmpty(),
            imagekitEndpoint = snap.getString("imagekitEndpoint").orEmpty(),
            autoOptimize = snap.getBoolean("autoOptimize") ?: d.autoOptimize,
            defaultMaxWidth = maxW.coerceIn(640, 1920),
            updatedAtMillis = runCatching { snap.getLong("updatedAtMillis") }.getOrNull() ?: 0L
        )
    }
}
