package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HunterQuizRepository(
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
            ?: throw IllegalStateException("User must sign in with Google before saving Halyava Hunter badges.")
    }

    private fun badgesCollection(userId: String) =
        db.collection(COLLECTION_USERS)
            .document(userId)
            .collection(SUBCOLLECTION_HUNTER_BADGES)

    fun observeUserBadges(userId: String): Flow<List<HunterBadgeProfile>> {
        return badgesCollection(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    HunterBadgeProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<HunterBadgeProfile> { it.equipped }
                        .thenByDescending { it.updatedAt ?: Timestamp(0, 0) }
                )
            }
    }

    suspend fun saveQuizResult(archetype: HunterArchetype): Result<HunterArchetype> {
        var docPath = COLLECTION_USERS
        return try {
            val uid = requireUserId()
            val col = badgesCollection(uid)
            val targetRef = col.document(archetype.key)
            docPath = targetRef.path

            val existingSnapshot = col.get().await()
            val existingTarget = existingSnapshot.documents.firstOrNull { it.id == archetype.key }
            val batch = db.batch()

            // Unequip any other active badge so exactly one German hunter badge is equipped
            existingSnapshot.documents.forEach { doc ->
                if (doc.id != archetype.key && doc.getBoolean("equipped") == true) {
                    batch.update(
                        doc.reference,
                        mapOf(
                            "equipped" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            if (existingTarget != null) {
                val prevCount = (existingTarget.getLong("timesEarned") ?: 1L).coerceIn(1L, 9999L)
                val updates = mapOf<String, Any>(
                    "germanTitle" to archetype.germanTitle,
                    "badgeLabel" to archetype.badgeLabel,
                    "badgeEmoji" to archetype.emoji,
                    "germanMotto" to archetype.germanMotto,
                    "timesEarned" to (prevCount + 1L),
                    "equipped" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.update(targetRef, updates)
            } else {
                val payload = mapOf<String, Any>(
                    "userId" to uid,
                    "archetypeKey" to archetype.key,
                    "germanTitle" to archetype.germanTitle,
                    "badgeLabel" to archetype.badgeLabel,
                    "badgeEmoji" to archetype.emoji,
                    "germanMotto" to archetype.germanMotto,
                    "timesEarned" to 1L,
                    "equipped" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(targetRef, payload)
            }

            batch.commit().await()
            Result.success(archetype)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun equipBadge(badgeId: String): Result<Unit> {
        var docPath = COLLECTION_USERS
        return try {
            val uid = requireUserId()
            require(HunterArchetype.fromKey(badgeId) != null) {
                "Unsupported hunter badge key: $badgeId"
            }
            val col = badgesCollection(uid)
            docPath = col.document(badgeId).path

            val snapshot = col.get().await()
            val targetDoc = snapshot.documents.firstOrNull { it.id == badgeId }
                ?: throw IllegalStateException("Earn this badge in the quiz before equipping it.")

            val batch = db.batch()
            snapshot.documents.forEach { doc ->
                val shouldEquip = doc.id == badgeId
                if (doc.getBoolean("equipped") != shouldEquip) {
                    batch.update(
                        doc.reference,
                        mapOf(
                            "equipped" to shouldEquip,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            if (targetDoc.getBoolean("equipped") != true) {
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBadge(badgeId: String): Result<Unit> {
        var docPath = COLLECTION_USERS
        return try {
            val uid = requireUserId()
            require(badgeId.isNotBlank()) { "Badge ID must not be blank." }
            val targetRef = badgesCollection(uid).document(badgeId)
            docPath = targetRef.path
            targetRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_USERS = "users"
        const val SUBCOLLECTION_HUNTER_BADGES = "hunter_badges"
    }
}
