package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AdPlacementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdPlacementDao {
    @Query("SELECT * FROM ad_placements ORDER BY createdAt DESC")
    fun getAllAds(): Flow<List<AdPlacementEntity>>

    @Query("SELECT * FROM ad_placements WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveAds(): Flow<List<AdPlacementEntity>>

    @Query("SELECT * FROM ad_placements WHERE syncKey != '' AND syncKey = :syncKey LIMIT 1")
    suspend fun findAdBySyncKey(syncKey: String): AdPlacementEntity?

    @Query("SELECT * FROM ad_placements WHERE syncKey LIKE :prefix")
    suspend fun getAdsBySyncPrefix(prefix: String): List<AdPlacementEntity>

    @Query("SELECT COUNT(*) FROM ad_placements")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAd(ad: AdPlacementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ads: List<AdPlacementEntity>)

    @Update
    suspend fun updateAd(ad: AdPlacementEntity)

    @Query("DELETE FROM ad_placements WHERE id = :id")
    suspend fun deleteAdById(id: Long)

    @Query("UPDATE ad_placements SET clicksCount = clicksCount + 1 WHERE id = :id")
    suspend fun incrementClicks(id: Long)
}
