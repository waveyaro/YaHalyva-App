package com.example.data.local

import android.content.Context
import android.net.Uri
import com.example.data.model.YaTechAvailability
import com.example.data.model.YaTechBrand
import com.example.data.model.YaTechBrandGuard
import com.example.data.model.YaTechCatalogSnapshot
import com.example.data.model.YaTechCategory
import com.example.data.model.YaTechCondition
import com.example.data.model.YaTechProduct
import com.example.data.model.YaTechSettings
import com.example.data.model.YaTechSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class YaTechSyncResult(
    val ok: Boolean,
    val addedCount: Int,
    val message: String
)

/**
 * Fully isolated JSON-file repository for the YaTech partner catalog.
 * Does NOT touch Room DB schema, deals feed, or Humanitarian Aid data,
 * guaranteeing safe operation and instant rollback if ever needed.
 */
class YaTechRepository(private val context: Context) {
    private val catalogFile = File(context.filesDir, "yatech_catalog_local.json")
    private val settingsFile = File(context.filesDir, "yatech_settings_local.json")

    private val _catalog = MutableStateFlow(YaTechCatalogSnapshot())
    val catalog: StateFlow<YaTechCatalogSnapshot> = _catalog.asStateFlow()

    private val _settings = MutableStateFlow(YaTechSettings())
    val settings: StateFlow<YaTechSettings> = _settings.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    init {
        _settings.value = loadSettingsFromDisk()
        val disk = loadCatalogFromDisk()
        if (disk.products.isNotEmpty() || disk.categories.isNotEmpty()) {
            _catalog.value = disk
        } else {
            val bundled = loadBundledAssetCatalog()
            _catalog.value = bundled
            saveCatalogToDisk(bundled)
        }
    }

    suspend fun syncFromRemote(): YaTechSyncResult = withContext(Dispatchers.IO) {
        if (_isSyncing.value) {
            return@withContext YaTechSyncResult(false, 0, "Оновлення вже виконується...")
        }
        _isSyncing.value = true
        try {
            val url = "$REMOTE_CATALOG_URL?t=${System.currentTimeMillis()}"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "YaHalyava-Android/2.0")
                setRequestProperty("Accept", "application/json")
            }
            val body = try {
                if (conn.responseCode !in 200..299) {
                    throw IllegalStateException("HTTP ${conn.responseCode}")
                }
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }
            val remote = parseCatalogJson(body)
            val (merged, added) = mergeCatalog(_catalog.value, remote, _settings.value)
            _catalog.value = merged
            saveCatalogToDisk(merged)
            val msg = if (added > 0) {
                "YaTech оновлено: додано $added нових позицій"
            } else {
                "Каталог YaTech актуальний (${merged.products.size} товарів)"
            }
            YaTechSyncResult(true, added, msg)
        } catch (err: Throwable) {
            val count = _catalog.value.products.size
            val msg = if (count > 0) {
                "Офлайн-режим: показано локальний каталог ($count товарів)"
            } else {
                "Не вдалося оновити каталог: ${err.message ?: "мережа недоступна"}"
            }
            YaTechSyncResult(false, 0, msg)
        } finally {
            _isSyncing.value = false
        }
    }

    suspend fun saveSettings(next: YaTechSettings) = withContext(Dispatchers.IO) {
        val clean = next.copy(
            markupPercent = next.markupPercent.coerceIn(-50, 300),
            orderTelegram = next.orderTelegram.trim().trimStart('@'),
            orderPhone = next.orderPhone.trim(),
            orderNote = YaTechBrandGuard.scrub(next.orderNote)
        )
        _settings.value = clean
        saveSettingsToDisk(clean)
    }

    suspend fun upsertProduct(product: YaTechProduct) = withContext(Dispatchers.IO) {
        val cleaned = product.copy(
            id = product.id.ifBlank { "yt_man_${System.currentTimeMillis()}" },
            sku = YaTechBrandGuard.scrub(product.sku),
            title = YaTechBrandGuard.scrub(product.title),
            subCategory = YaTechBrandGuard.scrub(product.subCategory).take(60),
            brandName = YaTechBrandGuard.scrub(product.brandName).ifBlank { "YaTech" },
            summary = YaTechBrandGuard.scrub(product.summary),
            description = YaTechBrandGuard.scrub(product.description),
            specs = product.specs
                .map { YaTechSpec(YaTechBrandGuard.scrub(it.label).take(64), YaTechBrandGuard.scrub(it.value).take(140)) }
                .filter { it.label.isNotBlank() && it.value.isNotBlank() }
                .take(18),
            imageUrl = YaTechBrandGuard.safeImageUrl(product.imageUrl),
            videoUrl = YaTechBrandGuard.safeVideoUrl(product.videoUrl)
        )
        val cur = _catalog.value
        val existingIdx = cur.products.indexOfFirst { it.id == cleaned.id }
        val updatedList = cur.products.toMutableList().apply {
            if (existingIdx >= 0) this[existingIdx] = cleaned else add(0, cleaned)
        }
        val next = cur.copy(products = updatedList)
        _catalog.value = next
        saveCatalogToDisk(next)
    }

    suspend fun deleteProduct(productId: String) = withContext(Dispatchers.IO) {
        val cur = _catalog.value
        val next = cur.copy(products = cur.products.filterNot { it.id == productId })
        _catalog.value = next
        saveCatalogToDisk(next)
    }

    suspend fun approveAllProducts() = withContext(Dispatchers.IO) {
        val cur = _catalog.value
        val next = cur.copy(
            products = cur.products.map { it.copy(isPublished = true, isLinkApproved = true) }
        )
        _catalog.value = next
        saveCatalogToDisk(next)
    }

    suspend fun upsertCategory(category: YaTechCategory) = withContext(Dispatchers.IO) {
        val clean = category.copy(
            id = category.id.ifBlank { "cat_${System.currentTimeMillis()}" },
            nameUk = YaTechBrandGuard.scrub(category.nameUk),
            nameRu = YaTechBrandGuard.scrub(category.nameRu),
            nameEn = YaTechBrandGuard.scrub(category.nameEn),
            taglineUk = YaTechBrandGuard.scrub(category.taglineUk),
            emoji = category.emoji.trim().ifBlank { "⚡" }
        )
        val cur = _catalog.value
        val idx = cur.categories.indexOfFirst { it.id == clean.id }
        val list = cur.categories.toMutableList().apply {
            if (idx >= 0) this[idx] = clean else add(clean)
        }.sortedBy { it.sortOrder }
        val next = cur.copy(categories = list)
        _catalog.value = next
        saveCatalogToDisk(next)
    }

    suspend fun deleteCategory(categoryId: String) = withContext(Dispatchers.IO) {
        val cur = _catalog.value
        val next = cur.copy(categories = cur.categories.filterNot { it.id == categoryId })
        _catalog.value = next
        saveCatalogToDisk(next)
    }

    suspend fun upsertBrand(brand: YaTechBrand) = withContext(Dispatchers.IO) {
        val clean = brand.copy(
            id = brand.id.ifBlank { "br_${System.currentTimeMillis()}" },
            name = YaTechBrandGuard.scrub(brand.name),
            noteUk = YaTechBrandGuard.scrub(brand.noteUk)
        )
        val cur = _catalog.value
        val idx = cur.brands.indexOfFirst { it.id == clean.id }
        val list = cur.brands.toMutableList().apply {
            if (idx >= 0) this[idx] = clean else add(clean)
        }
        val next = cur.copy(brands = list)
        _catalog.value = next
        saveCatalogToDisk(next)
    }

    suspend fun deleteBrand(brandId: String) = withContext(Dispatchers.IO) {
        val cur = _catalog.value
        val next = cur.copy(brands = cur.brands.filterNot { it.id == brandId })
        _catalog.value = next
        saveCatalogToDisk(next)
    }

    suspend fun ensureBrand(name: String, categoryId: String): YaTechBrand = withContext(Dispatchers.IO) {
        val clean = YaTechBrandGuard.scrub(name)
        val cur = _catalog.value
        val existing = cur.brands.firstOrNull { it.name.equals(clean, ignoreCase = true) }
        if (existing != null) return@withContext existing
        val created = YaTechBrand(
            id = YaTechBrandGuard.slugifyBrandId(clean),
            name = clean,
            categories = if (categoryId.isNotBlank()) listOf(categoryId) else emptyList(),
            noteUk = "Додано адміністратором YaTech",
            visible = true
        )
        val next = cur.copy(brands = cur.brands + created)
        _catalog.value = next
        saveCatalogToDisk(next)
        created
    }

    suspend fun copyPickedMediaToLocal(uri: Uri, productId: String): Result<Pair<String, Boolean>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val mime = resolver.getType(uri).orEmpty().lowercase()
                val isVideo = mime.startsWith("video/")
                val ext = when {
                    mime.contains("webm") -> "webm"
                    mime.contains("mp4") -> "mp4"
                    mime.contains("quicktime") || mime.contains("mov") -> "mov"
                    mime.contains("png") -> "png"
                    mime.contains("webp") -> "webp"
                    isVideo -> "mp4"
                    else -> "jpg"
                }
                val dir = File(context.filesDir, "yatech_media").apply { mkdirs() }
                val safeId = productId.replace(Regex("""[^a-zA-Z0-9_-]"""), "_").take(32)
                val outFile = File(dir, "${safeId}_${System.currentTimeMillis()}.$ext")
                val maxBytes = if (isVideo) 40L * 1024L * 1024L else 12L * 1024L * 1024L
                var copied = 0L
                resolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            copied += read
                            if (copied > maxBytes) {
                                outFile.delete()
                                throw IllegalStateException(
                                    if (isVideo) "Відео завелике (макс. 40 МБ)" else "Фото завелике (макс. 12 МБ)"
                                )
                            }
                            output.write(buf, 0, read)
                        }
                    }
                } ?: throw IllegalStateException("Не вдалося відкрити файл")
                Uri.fromFile(outFile).toString() to isVideo
            }
        }

    private fun mergeCatalog(
        current: YaTechCatalogSnapshot,
        remote: YaTechCatalogSnapshot,
        settings: YaTechSettings
    ): Pair<YaTechCatalogSnapshot, Int> {
        val catMap = linkedMapOf<String, YaTechCategory>()
        current.categories.forEach { catMap[it.id] = it }
        remote.categories.forEach { rc ->
            val existing = catMap[rc.id]
            if (existing == null) {
                catMap[rc.id] = rc
            } else if (existing.sortOrder != rc.sortOrder) {
                catMap[rc.id] = existing.copy(sortOrder = rc.sortOrder)
            }
        }

        val brandMap = linkedMapOf<String, YaTechBrand>()
        current.brands.forEach { brandMap[it.id] = it }
        remote.brands.forEach { if (!brandMap.containsKey(it.id)) brandMap[it.id] = it }

        val prodMap = linkedMapOf<String, YaTechProduct>()
        current.products.forEach { prodMap[it.id] = it }
        var added = 0
        remote.products.forEach { rp ->
            val cur = prodMap[rp.id]
            if (cur == null) {
                added++
                val isAuto = rp.origin.equals("AUTO", ignoreCase = true)
                prodMap[rp.id] = rp.copy(
                    isPublished = if (isAuto && settings.draftUntilApproved) false else rp.isPublished,
                    isLinkApproved = if (isAuto) false else rp.isLinkApproved
                )
            } else if (!cur.isEditedByAdmin && (rp.origin.equals("AUTO", ignoreCase = true) || cur.origin.equals("AUTO", ignoreCase = true))) {
                // Auto-refresh unedited AUTO items with latest price, availability, condition, photo & specs
                val nextImg = if (rp.imageUrl.contains("yatech_") || cur.imageUrl.isBlank()) {
                    rp.imageUrl.ifBlank { cur.imageUrl }
                } else {
                    cur.imageUrl
                }
                prodMap[rp.id] = cur.copy(
                    sku = rp.sku.ifBlank { cur.sku },
                    categoryId = rp.categoryId.ifBlank { cur.categoryId },
                    subCategory = rp.subCategory.ifBlank { cur.subCategory },
                    brandId = rp.brandId.ifBlank { cur.brandId },
                    brandName = rp.brandName.ifBlank { cur.brandName },
                    priceUah = rp.priceUah ?: cur.priceUah,
                    availability = rp.availability,
                    condition = rp.condition,
                    summary = if (rp.summary.length >= cur.summary.length) rp.summary else cur.summary,
                    description = if (rp.description.length >= cur.description.length) rp.description else cur.description,
                    specs = if (rp.specs.isNotEmpty()) rp.specs else cur.specs,
                    imageUrl = nextImg,
                    isSpecial = cur.isSpecial || rp.isSpecial
                )
            }
        }

        val merged = YaTechCatalogSnapshot(
            storeName = "YaTech",
            sellerLabel = "YaTech • Партнер YaHalyava",
            updatedAt = remote.updatedAt.ifBlank { current.updatedAt },
            syncMode = remote.syncMode.ifBlank { "SYNCED" },
            autoCollectedCount = remote.autoCollectedCount,
            categories = catMap.values.sortedBy { it.sortOrder },
            brands = brandMap.values.toList(),
            products = prodMap.values.toList()
        )
        return merged to added
    }

    private fun loadBundledAssetCatalog(): YaTechCatalogSnapshot = runCatching {
        context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { parseCatalogJson(it.readText()) }
    }.getOrDefault(YaTechCatalogSnapshot())

    private fun loadCatalogFromDisk(): YaTechCatalogSnapshot = runCatching {
        if (!catalogFile.exists()) return YaTechCatalogSnapshot()
        parseCatalogJson(catalogFile.readText(Charsets.UTF_8))
    }.getOrDefault(YaTechCatalogSnapshot())

    private fun saveCatalogToDisk(snapshot: YaTechCatalogSnapshot) {
        runCatching {
            val tmp = File(context.filesDir, "${catalogFile.name}.tmp")
            tmp.writeText(serializeCatalog(snapshot), Charsets.UTF_8)
            tmp.renameTo(catalogFile)
        }
    }

    private fun loadSettingsFromDisk(): YaTechSettings = runCatching {
        if (!settingsFile.exists()) return YaTechSettings()
        val obj = JSONObject(settingsFile.readText(Charsets.UTF_8))
        YaTechSettings(
            isEnabled = obj.optBoolean("isEnabled", true),
            showPrices = obj.optBoolean("showPrices", true),
            markupPercent = obj.optInt("markupPercent", 0).coerceIn(-50, 300),
            orderTelegram = obj.optString("orderTelegram", "yahalyavaua").trimStart('@'),
            orderPhone = obj.optString("orderPhone", ""),
            orderNote = YaTechBrandGuard.scrub(
                obj.optString("orderNote", "Офіційний партнерський підбір YaTech • гарантія та консультація")
            ),
            draftUntilApproved = obj.optBoolean("draftUntilApproved", false)
        )
    }.getOrDefault(YaTechSettings())

    private fun saveSettingsToDisk(s: YaTechSettings) {
        runCatching {
            val obj = JSONObject().apply {
                put("isEnabled", s.isEnabled)
                put("showPrices", s.showPrices)
                put("markupPercent", s.markupPercent)
                put("orderTelegram", s.orderTelegram)
                put("orderPhone", s.orderPhone)
                put("orderNote", s.orderNote)
                put("draftUntilApproved", s.draftUntilApproved)
            }
            val tmp = File(context.filesDir, "${settingsFile.name}.tmp")
            tmp.writeText(obj.toString(2), Charsets.UTF_8)
            tmp.renameTo(settingsFile)
        }
    }

    private fun parseCatalogJson(raw: String): YaTechCatalogSnapshot {
        val root = JSONObject(raw)
        val cats = mutableListOf<YaTechCategory>()
        val catArr = root.optJSONArray("categories") ?: JSONArray()
        for (i in 0 until catArr.length()) {
            val c = catArr.optJSONObject(i) ?: continue
            val id = c.optString("id", "").trim()
            if (id.isBlank()) continue
            cats += YaTechCategory(
                id = id,
                nameUk = YaTechBrandGuard.scrub(c.optString("nameUk", c.optString("nameRu", id))),
                nameRu = YaTechBrandGuard.scrub(c.optString("nameRu", "")),
                nameEn = YaTechBrandGuard.scrub(c.optString("nameEn", "")),
                emoji = c.optString("emoji", "⚡").ifBlank { "⚡" },
                taglineUk = YaTechBrandGuard.scrub(c.optString("taglineUk", "")),
                sortOrder = c.optInt("sortOrder", i + 1),
                visible = c.optBoolean("visible", true)
            )
        }

        val brands = mutableListOf<YaTechBrand>()
        val brandArr = root.optJSONArray("brands") ?: JSONArray()
        for (i in 0 until brandArr.length()) {
            val b = brandArr.optJSONObject(i) ?: continue
            val id = b.optString("id", "").trim()
            if (id.isBlank()) continue
            val catIds = mutableListOf<String>()
            val cArr = b.optJSONArray("categories") ?: JSONArray()
            for (j in 0 until cArr.length()) {
                val cid = cArr.optString(j, "").trim()
                if (cid.isNotBlank()) catIds += cid
            }
            brands += YaTechBrand(
                id = id,
                name = YaTechBrandGuard.scrub(b.optString("name", id)),
                categories = catIds,
                noteUk = YaTechBrandGuard.scrub(b.optString("noteUk", "")),
                visible = b.optBoolean("visible", true)
            )
        }

        val products = mutableListOf<YaTechProduct>()
        val prodArr = root.optJSONArray("products") ?: JSONArray()
        for (i in 0 until prodArr.length()) {
            val p = prodArr.optJSONObject(i) ?: continue
            val title = YaTechBrandGuard.scrub(p.optString("title", ""))
            if (title.isBlank()) continue
            val rawPrice = if (p.has("priceUah") && !p.isNull("priceUah")) p.optInt("priceUah", 0) else 0
            val specList = mutableListOf<YaTechSpec>()
            val sArr = p.optJSONArray("specs") ?: JSONArray()
            for (j in 0 until sArr.length()) {
                val so = sArr.optJSONObject(j) ?: continue
                val lbl = YaTechBrandGuard.scrub(so.optString("label", "")).take(64)
                val valStr = YaTechBrandGuard.scrub(so.optString("value", "")).take(140)
                if (lbl.isNotBlank() && valStr.isNotBlank() && specList.size < 18) {
                    specList += YaTechSpec(lbl, valStr)
                }
            }
            products += YaTechProduct(
                id = p.optString("id", "yt_${title.hashCode()}").ifBlank { "yt_${title.hashCode()}" },
                sku = YaTechBrandGuard.scrub(p.optString("sku", "")),
                title = title,
                categoryId = p.optString("categoryId", "video").ifBlank { "video" },
                subCategory = YaTechBrandGuard.scrub(p.optString("subCategory", "")).take(60),
                brandId = p.optString("brandId", "partner").ifBlank { "partner" },
                brandName = YaTechBrandGuard.scrub(p.optString("brandName", "YaTech")).ifBlank { "YaTech" },
                priceUah = rawPrice.takeIf { it > 0 },
                currency = "UAH",
                availability = YaTechAvailability.fromCode(p.optString("availability", "ASK")),
                condition = YaTechCondition.fromCode(p.optString("condition", "NEW")),
                summary = YaTechBrandGuard.scrub(p.optString("summary", "")),
                description = YaTechBrandGuard.scrub(p.optString("description", "")),
                specs = specList,
                imageUrl = YaTechBrandGuard.safeImageUrl(p.optString("imageUrl", "")),
                videoUrl = YaTechBrandGuard.safeVideoUrl(p.optString("videoUrl", "")),
                origin = p.optString("origin", "CURATED"),
                isEditedByAdmin = p.optBoolean("isEditedByAdmin", false),
                isPublished = p.optBoolean("isPublished", true),
                isLinkApproved = p.optBoolean("isLinkApproved", false),
                isFeatured = p.optBoolean("isFeatured", false),
                isSpecial = p.optBoolean("isSpecial", false) || p.optString("categoryId", "") == "special"
            )
        }

        return YaTechCatalogSnapshot(
            storeName = "YaTech",
            sellerLabel = "YaTech • Партнер YaHalyava",
            updatedAt = root.optString("updatedAt", ""),
            syncMode = root.optString("syncMode", "LOCAL"),
            autoCollectedCount = root.optInt("autoCollectedCount", 0),
            categories = cats.sortedBy { it.sortOrder },
            brands = brands,
            products = products
        )
    }

    private fun serializeCatalog(s: YaTechCatalogSnapshot): String {
        val root = JSONObject()
        root.put("schemaVersion", 2)
        root.put("storeName", "YaTech")
        root.put("sellerLabel", "YaTech • Партнер YaHalyava")
        root.put("updatedAt", s.updatedAt)
        root.put("syncMode", s.syncMode)
        root.put("autoCollectedCount", s.autoCollectedCount)

        val cats = JSONArray()
        s.categories.forEach { c ->
            cats.put(JSONObject().apply {
                put("id", c.id)
                put("nameUk", c.nameUk)
                put("nameRu", c.nameRu)
                put("nameEn", c.nameEn)
                put("emoji", c.emoji)
                put("taglineUk", c.taglineUk)
                put("sortOrder", c.sortOrder)
                put("visible", c.visible)
            })
        }
        root.put("categories", cats)

        val brands = JSONArray()
        s.brands.forEach { b ->
            val bCats = JSONArray()
            b.categories.forEach { bCats.put(it) }
            brands.put(JSONObject().apply {
                put("id", b.id)
                put("name", b.name)
                put("categories", bCats)
                put("noteUk", b.noteUk)
                put("visible", b.visible)
            })
        }
        root.put("brands", brands)

        val prods = JSONArray()
        s.products.forEach { p ->
            val specArr = JSONArray()
            p.specs.forEach { sp ->
                specArr.put(JSONObject().apply {
                    put("label", sp.label)
                    put("value", sp.value)
                })
            }
            prods.put(JSONObject().apply {
                put("id", p.id)
                put("sku", p.sku)
                put("title", p.title)
                put("categoryId", p.categoryId)
                put("subCategory", p.subCategory)
                put("brandId", p.brandId)
                put("brandName", p.brandName)
                put("priceUah", p.priceUah ?: JSONObject.NULL)
                put("currency", "UAH")
                put("availability", p.availability.code)
                put("condition", p.condition.code)
                put("summary", p.summary)
                put("description", p.description)
                put("specs", specArr)
                put("imageUrl", p.imageUrl)
                put("videoUrl", p.videoUrl)
                put("origin", p.origin)
                put("isEditedByAdmin", p.isEditedByAdmin)
                put("isPublished", p.isPublished)
                put("isLinkApproved", p.isLinkApproved)
                put("isFeatured", p.isFeatured)
                put("isSpecial", p.isSpecial)
            })
        }
        root.put("products", prods)
        return YaTechBrandGuard.scrub(root.toString(2))
    }

    companion object {
        private const val ASSET_FILE_NAME = "yatech-catalog.json"
        private const val REMOTE_CATALOG_URL = "https://yahalyva.pp.ua/yatech-catalog.json"
    }
}
