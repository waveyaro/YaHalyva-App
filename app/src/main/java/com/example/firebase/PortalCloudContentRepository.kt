package com.example.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.AdPlacementEntity
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.MenuActionType
import com.example.data.model.MenuItemEntity
import com.example.util.ImageUrlUtils
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class PortalContentType {
    DEAL,
    AD,
    GIVEAWAY,
    MENU_INFO,
    ANNOUNCEMENT;

    companion object {
        fun fromWire(value: String?): PortalContentType =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) } ?: DEAL
    }
}

@Keep
@IgnoreExtraProperties
data class PortalContentItem(
    @DocumentId val id: String = "",
    val syncKey: String = "",
    val itemType: String = PortalContentType.DEAL.name,
    val authorUid: String = "",
    val title: String = "",
    val summary: String = "",
    val body: String = "",
    val published: Boolean = true,
    val featured: Boolean = false,
    val category: String = "",
    val badge: String = "",
    val brandName: String = "",
    val promoCode: String = "",
    val targetUrl: String = "",
    val imageUri: String = "",
    val expiresAtLabel: String = "",
    val slot: String = "",
    val adType: String = "",
    val ctaLabel: String = "",
    val accentColor: String = "",
    val emoji: String = "",
    val minPointsRequired: Int = 0,
    val heightDp: Int = 120,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CloudOtaPublishSummary(
    val dealsPublished: Int,
    val adsPublished: Int,
    val giveawaysPublished: Int,
    val menuItemsPublished: Int
) {
    val totalPublished: Int
        get() = dealsPublished + adsPublished + giveawaysPublished + menuItemsPublished
}

class PortalCloudContentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("GOOGLE_SIGN_IN_REQUIRED")
    }

    fun observePublishedContent(): Flow<List<PortalContentItem>> {
        return db.collection(COLLECTION_PORTAL_CONTENT)
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PortalContentItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
    }

    suspend fun publishPortalBundle(
        deals: List<DealEntity>,
        ads: List<AdPlacementEntity>,
        giveaways: List<GiveawayEntity>,
        menuItems: List<MenuItemEntity>
    ): Result<CloudOtaPublishSummary> {
        var docPath = COLLECTION_PORTAL_CONTENT
        return try {
            val uid = requireUserId()
            val payloadItems = buildList {
                deals.filter { it.title.isNotBlank() }.forEach { deal ->
                    val key = sanitizeSyncKey(
                        raw = deal.syncKey,
                        fallback = "cloud_deal_${deal.id.coerceAtLeast(1L)}"
                    )
                    add(
                        PortalContentItem(
                            syncKey = key,
                            itemType = PortalContentType.DEAL.name,
                            authorUid = uid,
                            title = deal.title.trim().take(180),
                            summary = deal.summary.trim().take(400),
                            body = deal.description.trim().take(4000),
                            published = deal.isPublished,
                            featured = deal.isFeatured,
                            category = deal.category.trim().take(64),
                            badge = deal.badge.trim().take(32),
                            brandName = deal.brandName.trim().take(120),
                            promoCode = deal.promoCode.trim().take(64),
                            targetUrl = deal.targetUrl.trim().take(500),
                            imageUri = sanitizeCloudImageUri(deal.imageUri),
                            expiresAtLabel = deal.expiresAtLabel.trim().take(120)
                        )
                    )
                }

                ads.filter { it.title.isNotBlank() }.forEach { ad ->
                    val key = sanitizeSyncKey(
                        raw = ad.syncKey,
                        fallback = "cloud_ad_${ad.id.coerceAtLeast(1L)}"
                    )
                    add(
                        PortalContentItem(
                            syncKey = key,
                            itemType = PortalContentType.AD.name,
                            authorUid = uid,
                            title = ad.title.trim().take(180),
                            summary = ad.textHeadline.trim().take(400),
                            body = ad.textBody.trim().take(4000),
                            published = ad.isActive,
                            featured = false,
                            targetUrl = ad.targetUrl.trim().take(500),
                            imageUri = sanitizeCloudImageUri(ad.imageUri),
                            slot = ad.slot.trim().take(40),
                            adType = ad.adType.trim().take(40),
                            ctaLabel = ad.textCtaLabel.trim().take(80),
                            accentColor = ad.textAccentColor.trim().take(32),
                            heightDp = ad.heightDp.coerceIn(60, 320)
                        )
                    )
                }

                giveaways.filter { it.title.isNotBlank() }.forEach { gw ->
                    val key = sanitizeSyncKey(
                        raw = gw.syncKey,
                        fallback = "cloud_gw_${gw.id.coerceAtLeast(1L)}"
                    )
                    add(
                        PortalContentItem(
                            syncKey = key,
                            itemType = PortalContentType.GIVEAWAY.name,
                            authorUid = uid,
                            title = gw.title.trim().take(180),
                            summary = gw.prizeDescription.trim().take(400),
                            body = gw.prizeDescription.trim().take(4000),
                            published = gw.isActive,
                            featured = false,
                            expiresAtLabel = gw.drawDateLabel.trim().take(120),
                            emoji = gw.emoji.trim().ifBlank { "🎁" }.take(16),
                            minPointsRequired = gw.minPointsRequired.coerceIn(0, 100_000)
                        )
                    )
                }

                menuItems
                    .filter {
                        it.title.isNotBlank() &&
                            (it.hasRichContent() ||
                                it.actionType == MenuActionType.EXTERNAL_URL.name ||
                                it.actionType == MenuActionType.INFO_PAGE.name)
                    }
                    .forEach { menu ->
                        val key = sanitizeSyncKey(
                            raw = menu.syncKey,
                            fallback = "cloud_menu_${menu.id.coerceAtLeast(1L)}"
                        )
                        add(
                            PortalContentItem(
                                syncKey = key,
                                itemType = PortalContentType.MENU_INFO.name,
                                authorUid = uid,
                                title = menu.title.trim().take(180),
                                summary = menu.subtitle.trim().take(400),
                                body = menu.bodyText.trim().take(4000),
                                published = menu.isPublished && menu.isVisible,
                                featured = false,
                                category = menu.iconKey.trim().take(64),
                                badge = menu.actionType.trim().take(32),
                                targetUrl = menu.actionValue.trim().take(500),
                                imageUri = sanitizeCloudImageUri(menu.imageUri),
                                ctaLabel = menu.ctaLabel.trim().take(80),
                                emoji = menu.sortOrder.coerceIn(0, 100_000).toString().take(16)
                            )
                        )
                    }
            }

            var dealsPublished = 0
            var adsPublished = 0
            var giveawaysPublished = 0
            var menuPublished = 0

            for (item in payloadItems) {
                docPath = "$COLLECTION_PORTAL_CONTENT/${item.syncKey}"
                upsertPortalContentDocument(uid, item)
                if (item.published) {
                    when (PortalContentType.fromWire(item.itemType)) {
                        PortalContentType.DEAL -> dealsPublished++
                        PortalContentType.AD -> adsPublished++
                        PortalContentType.GIVEAWAY -> giveawaysPublished++
                        PortalContentType.MENU_INFO -> menuPublished++
                        PortalContentType.ANNOUNCEMENT -> Unit
                    }
                }
            }

            Result.success(
                CloudOtaPublishSummary(
                    dealsPublished = dealsPublished,
                    adsPublished = adsPublished,
                    giveawaysPublished = giveawaysPublished,
                    menuItemsPublished = menuPublished
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            val rootFirestore = generateSequence(e as Throwable) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            val mapped = if (rootFirestore?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                IllegalStateException("ADMIN_CLOUD_PERMISSION_DENIED", e)
            } else {
                e
            }
            Result.failure(mapped)
        }
    }

    suspend fun deletePortalContentBySyncKey(syncKey: String): Result<Unit> {
        val cleanKey = sanitizeSyncKey(syncKey, fallback = "")
        if (cleanKey.isBlank()) return Result.success(Unit)
        val docPath = "$COLLECTION_PORTAL_CONTENT/$cleanKey"
        return try {
            requireUserId()
            db.collection(COLLECTION_PORTAL_CONTENT).document(cleanKey).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun upsertPortalContentDocument(uid: String, item: PortalContentItem) {
        val docRef = db.collection(COLLECTION_PORTAL_CONTENT).document(item.syncKey)
        val existingSnap = docRef.get().await()
        if (existingSnap.exists() && existingSnap.getString("itemType") == item.itemType) {
            val updates = mapOf<String, Any>(
                "title" to item.title.ifBlank { item.syncKey }.take(180),
                "summary" to item.summary.take(400),
                "body" to item.body.take(4000),
                "published" to item.published,
                "featured" to item.featured,
                "category" to item.category.take(64),
                "badge" to item.badge.take(32),
                "brandName" to item.brandName.take(120),
                "promoCode" to item.promoCode.take(64),
                "targetUrl" to item.targetUrl.take(500),
                "imageUri" to item.imageUri.take(500),
                "expiresAtLabel" to item.expiresAtLabel.take(120),
                "slot" to item.slot.take(40),
                "adType" to item.adType.take(40),
                "ctaLabel" to item.ctaLabel.take(80),
                "accentColor" to item.accentColor.take(32),
                "emoji" to item.emoji.take(16),
                "minPointsRequired" to item.minPointsRequired.coerceIn(0, 100_000),
                "heightDp" to item.heightDp.coerceIn(60, 320),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
        } else {
            if (existingSnap.exists()) {
                docRef.delete().await()
            }
            val payload = mapOf<String, Any>(
                "syncKey" to item.syncKey,
                "itemType" to item.itemType,
                "authorUid" to uid,
                "title" to item.title.ifBlank { item.syncKey }.take(180),
                "summary" to item.summary.take(400),
                "body" to item.body.take(4000),
                "published" to item.published,
                "featured" to item.featured,
                "category" to item.category.take(64),
                "badge" to item.badge.take(32),
                "brandName" to item.brandName.take(120),
                "promoCode" to item.promoCode.take(64),
                "targetUrl" to item.targetUrl.take(500),
                "imageUri" to item.imageUri.take(500),
                "expiresAtLabel" to item.expiresAtLabel.take(120),
                "slot" to item.slot.take(40),
                "adType" to item.adType.take(40),
                "ctaLabel" to item.ctaLabel.take(80),
                "accentColor" to item.accentColor.take(32),
                "emoji" to item.emoji.take(16),
                "minPointsRequired" to item.minPointsRequired.coerceIn(0, 100_000),
                "heightDp" to item.heightDp.coerceIn(60, 320),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        }
    }

    companion object {
        const val COLLECTION_PORTAL_CONTENT = "portal_content"

        fun sanitizeSyncKey(raw: String, fallback: String): String {
            val cleaned = raw.trim()
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .trim('_')
                .take(120)
            return cleaned.ifBlank {
                fallback.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
            }
        }

        private fun sanitizeCloudImageUri(raw: String): String {
            val normalized = ImageUrlUtils.normalizeCloudImageUrl(raw)
            return if (
                normalized.startsWith("drawable:", ignoreCase = true) ||
                normalized.startsWith("https://", ignoreCase = true) ||
                normalized.startsWith("http://", ignoreCase = true)
            ) {
                normalized.take(500)
            } else {
                ""
            }
        }
    }
}
