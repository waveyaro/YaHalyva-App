package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AdOrderEntity
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.AdvertiserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvertisingDao {
    // Pricing plans
    @Query("SELECT * FROM ad_pricing_plans ORDER BY sortOrder ASC, id ASC")
    fun getAllPricingPlans(): Flow<List<AdPricingPlanEntity>>

    @Query("SELECT * FROM ad_pricing_plans WHERE isActive = 1 ORDER BY sortOrder ASC, id ASC")
    fun getActivePricingPlans(): Flow<List<AdPricingPlanEntity>>

    @Query("SELECT COUNT(*) FROM ad_pricing_plans")
    suspend fun getPricingPlanCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPricingPlan(plan: AdPricingPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPricingPlans(plans: List<AdPricingPlanEntity>)

    @Update
    suspend fun updatePricingPlan(plan: AdPricingPlanEntity)

    @Query("DELETE FROM ad_pricing_plans WHERE id = :id")
    suspend fun deletePricingPlanById(id: Long)

    // Advertisers
    @Query("SELECT * FROM advertisers ORDER BY createdAt DESC")
    fun getAllAdvertisers(): Flow<List<AdvertiserEntity>>

    @Query("SELECT * FROM advertisers WHERE email != '' AND LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findAdvertiserByEmail(email: String): AdvertiserEntity?

    @Query("SELECT * FROM advertisers WHERE phone != '' AND phone = :normalizedPhone LIMIT 1")
    suspend fun findAdvertiserByPhone(normalizedPhone: String): AdvertiserEntity?

    @Query("SELECT * FROM advertisers WHERE providerUserId != '' AND providerUserId = :providerUserId LIMIT 1")
    suspend fun findAdvertiserByProviderId(providerUserId: String): AdvertiserEntity?

    @Query("SELECT * FROM advertisers WHERE id = :id LIMIT 1")
    fun observeAdvertiserById(id: Long): Flow<AdvertiserEntity?>

    @Query("SELECT * FROM advertisers WHERE id = :id LIMIT 1")
    suspend fun getAdvertiserById(id: Long): AdvertiserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAdvertiser(advertiser: AdvertiserEntity): Long

    @Update
    suspend fun updateAdvertiser(advertiser: AdvertiserEntity)

    @Query("DELETE FROM advertisers WHERE id = :id")
    suspend fun deleteAdvertiserById(id: Long)

    @Query("DELETE FROM ad_orders WHERE advertiserId = :advertiserId")
    suspend fun deleteOrdersForAdvertiser(advertiserId: Long)

    // Ad orders
    @Query("SELECT * FROM ad_orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<AdOrderEntity>>

    @Query("SELECT * FROM ad_orders WHERE advertiserId = :advertiserId ORDER BY createdAt DESC")
    fun getOrdersForAdvertiser(advertiserId: Long): Flow<List<AdOrderEntity>>

    @Query("SELECT * FROM ad_orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): AdOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: AdOrderEntity): Long

    @Update
    suspend fun updateOrder(order: AdOrderEntity)
}
