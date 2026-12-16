package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DealEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DealDao {
    @Query("SELECT * FROM deals ORDER BY isFeatured DESC, createdAt DESC")
    fun getAllDeals(): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE isPublished = 1 ORDER BY isFeatured DESC, createdAt DESC")
    fun getPublishedDeals(): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE isBookmarked = 1 AND isPublished = 1 ORDER BY createdAt DESC")
    fun getBookmarkedDeals(): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE id = :id LIMIT 1")
    fun observeDealById(id: Long): Flow<DealEntity?>

    @Query("SELECT * FROM deals WHERE id = :id LIMIT 1")
    suspend fun getDealById(id: Long): DealEntity?

    @Query("SELECT * FROM deals WHERE syncKey != '' AND syncKey = :syncKey LIMIT 1")
    suspend fun findDealBySyncKey(syncKey: String): DealEntity?

    @Query("SELECT * FROM deals WHERE syncKey LIKE :prefix")
    suspend fun getDealsBySyncPrefix(prefix: String): List<DealEntity>

    @Query("SELECT COUNT(*) FROM deals")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeal(deal: DealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(deals: List<DealEntity>)

    @Update
    suspend fun updateDeal(deal: DealEntity)

    @Query("DELETE FROM deals WHERE id = :id")
    suspend fun deleteDealById(id: Long)

    @Query("UPDATE deals SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Long, bookmarked: Boolean)

    @Query("UPDATE deals SET viewsCount = viewsCount + 1 WHERE id = :id")
    suspend fun incrementViews(id: Long)
}
