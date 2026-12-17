package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.LocalFeedbackEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserCommunityDao {

    // User Accounts
    @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
    fun getAllUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE email != '' AND LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findUserByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE phone != '' AND phone = :normalizedPhone LIMIT 1")
    suspend fun findUserByPhone(normalizedPhone: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE providerUserId != '' AND providerUserId = :providerUserId LIMIT 1")
    suspend fun findUserByProviderId(providerUserId: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE inviteCode != '' AND UPPER(inviteCode) = UPPER(:code) LIMIT 1")
    suspend fun findUserByInviteCode(code: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccountEntity): Long

    @Update
    suspend fun updateUser(user: UserAccountEntity)

    @Query("DELETE FROM user_accounts WHERE id = :id")
    suspend fun deleteUserById(id: Long)

    // User Submissions
    @Query("SELECT * FROM user_submissions ORDER BY createdAt DESC")
    fun getAllSubmissions(): Flow<List<UserSubmissionEntity>>

    @Query("SELECT * FROM user_submissions WHERE userId = :userId ORDER BY createdAt DESC")
    fun getSubmissionsForUser(userId: Long): Flow<List<UserSubmissionEntity>>

    @Query("SELECT * FROM user_submissions WHERE id = :id LIMIT 1")
    suspend fun getSubmissionById(id: Long): UserSubmissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: UserSubmissionEntity): Long

    @Update
    suspend fun updateSubmission(submission: UserSubmissionEntity)

    @Query("DELETE FROM user_submissions WHERE id = :id")
    suspend fun deleteSubmissionById(id: Long)

    @Query("DELETE FROM user_submissions WHERE userId = :userId")
    suspend fun deleteSubmissionsForUser(userId: Long)

    // Giveaways
    @Query("SELECT * FROM giveaways ORDER BY isActive DESC, createdAt DESC")
    fun getAllGiveaways(): Flow<List<GiveawayEntity>>

    @Query("SELECT * FROM giveaways WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveGiveaways(): Flow<List<GiveawayEntity>>

    @Query("SELECT * FROM giveaways WHERE id = :id LIMIT 1")
    suspend fun getGiveawayById(id: Long): GiveawayEntity?

    @Query("SELECT * FROM giveaways WHERE syncKey != '' AND syncKey = :syncKey LIMIT 1")
    suspend fun findGiveawayBySyncKey(syncKey: String): GiveawayEntity?

    @Query("SELECT * FROM giveaways WHERE syncKey LIKE :prefix")
    suspend fun getGiveawaysBySyncPrefix(prefix: String): List<GiveawayEntity>

    @Query("SELECT COUNT(*) FROM giveaways")
    suspend fun getGiveawayCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGiveaway(giveaway: GiveawayEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGiveaways(items: List<GiveawayEntity>)

    @Update
    suspend fun updateGiveaway(giveaway: GiveawayEntity)

    @Query("DELETE FROM giveaways WHERE id = :id")
    suspend fun deleteGiveawayById(id: Long)

    // Giveaway Entries
    @Query("SELECT * FROM giveaway_entries ORDER BY createdAt DESC")
    fun getAllEntries(): Flow<List<GiveawayEntryEntity>>

    @Query("SELECT * FROM giveaway_entries WHERE giveawayId = :giveawayId ORDER BY createdAt DESC")
    suspend fun getEntriesForGiveaway(giveawayId: Long): List<GiveawayEntryEntity>

    @Query("SELECT * FROM giveaway_entries WHERE giveawayId = :giveawayId AND userId = :userId LIMIT 1")
    suspend fun findEntry(giveawayId: Long, userId: Long): GiveawayEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: GiveawayEntryEntity): Long

    @Query("DELETE FROM giveaway_entries WHERE giveawayId = :giveawayId")
    suspend fun deleteEntriesForGiveaway(giveawayId: Long)

    @Query("DELETE FROM giveaway_entries WHERE userId = :userId")
    suspend fun deleteEntriesForUser(userId: Long)

    // Local Feedback (Email / Phone registered accounts)
    @Query("SELECT * FROM local_feedback ORDER BY createdAt DESC")
    fun getAllLocalFeedback(): Flow<List<LocalFeedbackEntity>>

    @Query("SELECT * FROM local_feedback WHERE userId = :userId ORDER BY createdAt DESC")
    fun getLocalFeedbackForUser(userId: Long): Flow<List<LocalFeedbackEntity>>

    @Query("SELECT * FROM local_feedback WHERE id = :id LIMIT 1")
    suspend fun getLocalFeedbackById(id: Long): LocalFeedbackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocalFeedback(entry: LocalFeedbackEntity): Long

    @Update
    suspend fun updateLocalFeedback(entry: LocalFeedbackEntity)

    @Query("DELETE FROM local_feedback WHERE id = :id")
    suspend fun deleteLocalFeedbackById(id: Long)

    @Query("DELETE FROM local_feedback WHERE userId = :userId")
    suspend fun deleteLocalFeedbackForUser(userId: Long)
}
