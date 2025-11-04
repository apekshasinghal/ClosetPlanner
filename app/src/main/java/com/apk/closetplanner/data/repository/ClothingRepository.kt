package com.apk.closetplanner.data.repository

import com.apk.closetplanner.data.dao.ClothingItemDao
import com.apk.closetplanner.data.dao.OutfitDao
import com.apk.closetplanner.data.model.*
import kotlinx.coroutines.flow.Flow

class ClothingRepository(
    private val clothingItemDao: ClothingItemDao,
    private val outfitDao: OutfitDao
) {
    // ClothingItem operations
    fun getAllItems(): Flow<List<ClothingItem>> = clothingItemDao.getAllItems()

    suspend fun getItemById(itemId: Long): ClothingItem? = clothingItemDao.getItemById(itemId)

    fun getItemsByCategory(category: Category): Flow<List<ClothingItem>> =
        clothingItemDao.getItemsByCategory(category)

    fun getItemsBySeason(season: Season): Flow<List<ClothingItem>> =
        clothingItemDao.getItemsBySeason(season)

    fun getItemsByColor(color: ClothingColor): Flow<List<ClothingItem>> =
        clothingItemDao.getItemsByColor(color)

    fun getFavoriteItems(): Flow<List<ClothingItem>> = clothingItemDao.getFavoriteItems()

    fun getFilteredItems(
        category: Category? = null,
        season: Season? = null,
        color: ClothingColor? = null
    ): Flow<List<ClothingItem>> = clothingItemDao.getFilteredItems(category, season, color)

    fun searchItems(query: String): Flow<List<ClothingItem>> = clothingItemDao.searchItems(query)

    suspend fun insertItem(item: ClothingItem): Long = clothingItemDao.insertItem(item)

    suspend fun updateItem(item: ClothingItem) = clothingItemDao.updateItem(item)

    suspend fun deleteItem(item: ClothingItem) = clothingItemDao.deleteItem(item)

    suspend fun deleteItemById(itemId: Long) = clothingItemDao.deleteItemById(itemId)

    suspend fun updateFavoriteStatus(itemId: Long, isFavorite: Boolean) =
        clothingItemDao.updateFavoriteStatus(itemId, isFavorite)

    suspend fun incrementWearCount(itemId: Long) =
        clothingItemDao.incrementWearCount(itemId, System.currentTimeMillis())

    // Outfit operations
    fun getAllOutfits(): Flow<List<OutfitWithItems>> = outfitDao.getAllOutfits()

    suspend fun getOutfitById(outfitId: Long): OutfitWithItems? =
        outfitDao.getOutfitById(outfitId)

    fun getOutfitsByOccasion(occasion: Occasion): Flow<List<OutfitWithItems>> =
        outfitDao.getOutfitsByOccasion(occasion)

    fun getOutfitsBySeason(season: Season): Flow<List<OutfitWithItems>> =
        outfitDao.getOutfitsBySeason(season)

    fun getFavoriteOutfits(): Flow<List<OutfitWithItems>> = outfitDao.getFavoriteOutfits()

    suspend fun createOutfit(outfit: Outfit, itemIds: List<Long>): Long =
        outfitDao.createOutfitWithItems(outfit, itemIds)

    suspend fun updateOutfit(outfit: Outfit) = outfitDao.updateOutfit(outfit)

    suspend fun deleteOutfit(outfit: Outfit) = outfitDao.deleteOutfit(outfit)

    suspend fun deleteOutfitById(outfitId: Long) = outfitDao.deleteOutfitById(outfitId)

    suspend fun updateOutfitItems(outfitId: Long, itemIds: List<Long>) =
        outfitDao.updateOutfitItems(outfitId, itemIds)

    suspend fun updateOutfitFavoriteStatus(outfitId: Long, isFavorite: Boolean) =
        outfitDao.updateFavoriteStatus(outfitId, isFavorite)

    suspend fun incrementOutfitWearCount(outfitId: Long) =
        outfitDao.incrementWearCount(outfitId, System.currentTimeMillis())

    /**
     * Helper method to save a new outfit with items
     */
    suspend fun saveOutfit(
        name: String,
        itemIds: List<Long>,
        notes: String? = null,
        season: Season? = null,
        occasion: Occasion? = null
    ): Long {
        val outfit = Outfit(
            name = name,
            dateCreated = System.currentTimeMillis(),
            season = season ?: Season.ALL_SEASON,
            occasion = occasion ?: Occasion.ANY,
            notes = notes
        )
        return createOutfit(outfit, itemIds)
    }

    /**
     * Delete all clothing items and outfits (for development/testing)
     */
    suspend fun clearAllData() {
        clothingItemDao.deleteAllItems()
        outfitDao.deleteAllOutfitItems()
        outfitDao.deleteAllOutfits()
    }
}
