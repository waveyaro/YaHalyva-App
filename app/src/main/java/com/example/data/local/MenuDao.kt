package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.MenuItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC, id ASC")
    fun getAllMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT * FROM menu_items WHERE isVisible = 1 AND isPublished = 1 ORDER BY sortOrder ASC, id ASC")
    fun getVisibleMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT * FROM menu_items WHERE id = :id LIMIT 1")
    fun observeMenuItemById(id: Long): Flow<MenuItemEntity?>

    @Query("SELECT * FROM menu_items WHERE syncKey != '' AND syncKey = :syncKey LIMIT 1")
    suspend fun findMenuItemBySyncKey(syncKey: String): MenuItemEntity?

    @Query("SELECT * FROM menu_items WHERE syncKey LIKE :prefix")
    suspend fun getMenuItemsBySyncPrefix(prefix: String): List<MenuItemEntity>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun getMenuCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Query("DELETE FROM menu_items WHERE id = :id OR parentId = :id")
    suspend fun deleteMenuItemAndChildren(id: Long)

    @Query("SELECT * FROM category_buttons ORDER BY sortOrder ASC, categoryKey ASC")
    fun getAllCategoryButtons(): Flow<List<CategoryButtonEntity>>

    @Query("SELECT * FROM category_buttons WHERE isVisible = 1 ORDER BY sortOrder ASC, categoryKey ASC")
    fun getVisibleCategoryButtons(): Flow<List<CategoryButtonEntity>>

    @Query("SELECT COUNT(*) FROM category_buttons")
    suspend fun getCategoryButtonCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoryButton(button: CategoryButtonEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoryButtons(buttons: List<CategoryButtonEntity>)

    @Query("DELETE FROM category_buttons WHERE categoryKey = :key AND isBuiltIn = 0")
    suspend fun deleteCustomCategoryButton(key: String)
}
