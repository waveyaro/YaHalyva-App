package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AdOrderEntity
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.AdvertiserEntity
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.HolidayEntity
import com.example.data.model.LocalFeedbackEntity
import com.example.data.model.MenuItemEntity
import com.example.data.model.SocialChannelEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity

@Database(
    entities = [
        DealEntity::class,
        AdPlacementEntity::class,
        MenuItemEntity::class,
        CategoryButtonEntity::class,
        AdPricingPlanEntity::class,
        AdvertiserEntity::class,
        AdOrderEntity::class,
        SocialChannelEntity::class,
        UserAccountEntity::class,
        UserSubmissionEntity::class,
        GiveawayEntity::class,
        GiveawayEntryEntity::class,
        HolidayEntity::class,
        LocalFeedbackEntity::class
    ],
    version = 13,
    exportSchema = false
)
abstract class YaHalyavaDatabase : RoomDatabase() {
    abstract fun dealDao(): DealDao
    abstract fun adPlacementDao(): AdPlacementDao
    abstract fun menuDao(): MenuDao
    abstract fun advertisingDao(): AdvertisingDao
    abstract fun socialChannelDao(): SocialChannelDao
    abstract fun userCommunityDao(): UserCommunityDao
    abstract fun holidayDao(): HolidayDao

    companion object {
        @Volatile
        private var INSTANCE: YaHalyavaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN textHeadline TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN textBody TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN textCtaLabel TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN textAccentColor TEXT NOT NULL DEFAULT 'CORAL'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `menu_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `parentId` INTEGER,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `actionType` TEXT NOT NULL,
                        `actionValue` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `isVisible` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `category_buttons` (
                        `categoryKey` TEXT NOT NULL,
                        `customLabel` TEXT NOT NULL,
                        `emoji` TEXT NOT NULL,
                        `filterKeyword` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `isVisible` INTEGER NOT NULL,
                        `isBuiltIn` INTEGER NOT NULL,
                        PRIMARY KEY(`categoryKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE menu_items ADD COLUMN imageUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE menu_items ADD COLUMN bodyText TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE menu_items ADD COLUMN ctaLabel TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE menu_items ADD COLUMN isPublished INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE menu_items ADD COLUMN customIconUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE category_buttons ADD COLUMN customIconUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN durationValue INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN durationUnit TEXT NOT NULL DEFAULT 'UNLIMITED'")
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN expiresAtMillis INTEGER")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ad_pricing_plans` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `slot` TEXT NOT NULL,
                        `durationValue` INTEGER NOT NULL,
                        `durationUnit` TEXT NOT NULL,
                        `priceUah` TEXT NOT NULL,
                        `priceEur` TEXT NOT NULL,
                        `priceUsd` TEXT NOT NULL,
                        `priceBtc` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `advertisers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `passwordSalt` TEXT NOT NULL,
                        `recoveryCodeHash` TEXT NOT NULL,
                        `recoveryExpiresAt` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ad_orders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `advertiserId` INTEGER NOT NULL,
                        `advertiserEmail` TEXT NOT NULL,
                        `companyName` TEXT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `planTitle` TEXT NOT NULL,
                        `slot` TEXT NOT NULL,
                        `adTitle` TEXT NOT NULL,
                        `adTextHeadline` TEXT NOT NULL,
                        `adTextBody` TEXT NOT NULL,
                        `targetUrl` TEXT NOT NULL,
                        `imageUri` TEXT NOT NULL,
                        `currency` TEXT NOT NULL,
                        `quotedPrice` TEXT NOT NULL,
                        `durationValue` INTEGER NOT NULL,
                        `durationUnit` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `social_channels` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `channelType` TEXT NOT NULL,
                        `platformKey` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `callsOnly` INTEGER NOT NULL,
                        `customIconUri` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `isVisible` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_accounts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fullName` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `birthdayDayMonth` TEXT NOT NULL,
                        `birthYear` TEXT NOT NULL,
                        `postalAddress` TEXT NOT NULL,
                        `giftPreferences` TEXT NOT NULL,
                        `wantsNewDealAlerts` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `bonusPoints` INTEGER NOT NULL,
                        `checkInStreak` INTEGER NOT NULL,
                        `lastCheckInDayEpoch` INTEGER NOT NULL,
                        `inviteCode` TEXT NOT NULL,
                        `invitedFriendsCount` INTEGER NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `passwordSalt` TEXT NOT NULL,
                        `recoveryCodeHash` TEXT NOT NULL,
                        `recoveryExpiresAt` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_submissions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` INTEGER NOT NULL,
                        `authorName` TEXT NOT NULL,
                        `authorContact` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `brandName` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `promoCode` TEXT NOT NULL,
                        `targetUrl` TEXT NOT NULL,
                        `imageUri` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `adminNote` TEXT NOT NULL,
                        `publishedDealId` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `giveaways` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `prizeDescription` TEXT NOT NULL,
                        `emoji` TEXT NOT NULL,
                        `drawDateLabel` TEXT NOT NULL,
                        `minPointsRequired` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `winnerUserId` INTEGER,
                        `winnerName` TEXT NOT NULL,
                        `winnerContactSummary` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `giveaway_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `giveawayId` INTEGER NOT NULL,
                        `userId` INTEGER NOT NULL,
                        `userName` TEXT NOT NULL,
                        `contactInfo` TEXT NOT NULL,
                        `postalAddress` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `holidays` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `code` TEXT NOT NULL,
                        `customTitle` TEXT NOT NULL,
                        `customGreeting` TEXT NOT NULL,
                        `badgeEmoji` TEXT NOT NULL,
                        `customIconUri` TEXT NOT NULL,
                        `stylePreset` TEXT NOT NULL,
                        `startMonth` INTEGER NOT NULL,
                        `startDay` INTEGER NOT NULL,
                        `endMonth` INTEGER NOT NULL,
                        `endDay` INTEGER NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `isBuiltIn` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN authProvider TEXT NOT NULL DEFAULT 'EMAIL_PHONE'")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN providerUserId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN messengerHandle TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN banUntilMillis INTEGER")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN banReason TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE advertisers ADD COLUMN phone TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE advertisers ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE advertisers ADD COLUMN authProvider TEXT NOT NULL DEFAULT 'EMAIL_PHONE'")
                db.execSQL("ALTER TABLE advertisers ADD COLUMN providerUserId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE advertisers ADD COLUMN messengerHandle TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE advertisers ADD COLUMN banUntilMillis INTEGER")
                db.execSQL("ALTER TABLE advertisers ADD COLUMN banReason TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE deals ADD COLUMN syncKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ad_placements ADD COLUMN syncKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE giveaways ADD COLUMN syncKey TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE menu_items ADD COLUMN syncKey TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_feedback` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` INTEGER NOT NULL,
                        `authorName` TEXT NOT NULL,
                        `authorContact` TEXT NOT NULL,
                        `authChannel` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `appVersion` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `adminNote` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE deals ADD COLUMN previousTargetUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE deals ADD COLUMN isLinkApproved INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): YaHalyavaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YaHalyavaDatabase::class.java,
                    "yahalyava_portal.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                        MIGRATION_12_13
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
