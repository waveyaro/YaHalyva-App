package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SocialChannelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SocialChannelDao {
    @Query("SELECT * FROM social_channels ORDER BY sortOrder ASC, id ASC")
    fun getAllChannels(): Flow<List<SocialChannelEntity>>

    @Query("SELECT * FROM social_channels WHERE isVisible = 1 ORDER BY sortOrder ASC, id ASC")
    fun getVisibleChannels(): Flow<List<SocialChannelEntity>>

    @Query("SELECT COUNT(*) FROM social_channels")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: SocialChannelEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<SocialChannelEntity>)

    @Update
    suspend fun updateChannel(channel: SocialChannelEntity)

    @Query("DELETE FROM social_channels WHERE id = :id")
    suspend fun deleteChannelById(id: Long)
}
