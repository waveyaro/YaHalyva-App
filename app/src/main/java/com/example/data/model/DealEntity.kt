package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deals")
data class DealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val description: String,
    val category: String,
    val badge: String,
    val brandName: String,
    val promoCode: String = "",
    val targetUrl: String = "",
    val imageUri: String = "drawable:img_deal_samples",
    val expiresAtLabel: String = "",
    val isFeatured: Boolean = false,
    val isPublished: Boolean = true,
    val isBookmarked: Boolean = false,
    val viewsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val syncKey: String = "",
    val previousTargetUrl: String = "",
    val isLinkApproved: Boolean = true
)
