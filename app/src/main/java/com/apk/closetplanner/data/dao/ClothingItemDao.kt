package com.apk.closetplanner.data.dao

import androidx.room.*
import com.apk.closetplanner.data.model.Category
import com.apk.closetplanner.data.model.ClothingColor
import com.apk.closetplanner.data.model.ClothingItem
import com.apk.closetplanner.data.model.Occasion
import com.apk.closetplanner.data.model.Season
import kotlinx.coroutines.flow.Flow

@Dao
interface ClothingItemDao {
    @Query("SELECT * FROM clothing_items ORDER BY dateAdded DESC")
    fun getAllItems(): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE id = :itemId")
    suspend fun getItemById(itemId: Long): ClothingItem?

    @Query("SELECT * FROM clothing_items WHERE category = :category ORDER BY dateAdded DESC")
    fun getItemsByCategory(category: Category): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE season = :season OR season = 'ALL_SEASON' ORDER BY dateAdded DESC")
    fun getItemsBySeason(season: Season): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE primaryColor = :color ORDER BY dateAdded DESC")
    fun getItemsByColor(color: ClothingColor): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE isFavorite = 1 ORDER BY dateAdded DESC")
    fun getFavoriteItems(): Flow<List<ClothingItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ClothingItem): Long

    @Update
    suspend fun updateItem(item: ClothingItem)

    @Delete
    suspend fun deleteItem(item: ClothingItem)

    @Query("DELETE FROM clothing_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)

    @Query("UPDATE clothing_items SET isFavorite = :isFavorite WHERE id = :itemId")
    suspend fun updateFavoriteStatus(itemId: Long, isFavorite: Boolean)

    @Query("UPDATE clothing_items SET wearCount = wearCount + 1, lastWorn = :timestamp WHERE id = :itemId")
    suspend fun incrementWearCount(itemId: Long, timestamp: Long)

    @Query("SELECT * FROM clothing_items WHERE " +
            "(:category IS NULL OR category = :category) AND " +
            "(:season IS NULL OR season = :season OR season = 'ALL_SEASON') AND " +
            "(:color IS NULL OR primaryColor = :color) " +
            "ORDER BY dateAdded DESC")
    fun getFilteredItems(
        category: Category?,
        season: Season?,
        color: ClothingColor?
    ): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%'")
    fun searchItems(query: String): Flow<List<ClothingItem>>

    // Helper queries for batch processing unlabeled items
    @Query("SELECT * FROM clothing_items WHERE imagePath = '' OR imagePath IS NULL")
    suspend fun getItemsWithoutImages(): List<ClothingItem>

    @Query("SELECT * FROM clothing_items WHERE name LIKE 'Unlabeled Item%'")
    suspend fun getUnlabeledItems(): List<ClothingItem>

    @Query("SELECT * FROM clothing_items WHERE imagePath = '' OR name LIKE 'Unlabeled Item%'")
    suspend fun getItemsNeedingCategorization(): List<ClothingItem>

    @Query("DELETE FROM clothing_items")
    suspend fun deleteAllItems()
}
