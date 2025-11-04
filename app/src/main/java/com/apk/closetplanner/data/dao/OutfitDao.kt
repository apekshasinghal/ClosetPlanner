package com.apk.closetplanner.data.dao

import androidx.room.*
import com.apk.closetplanner.data.model.Occasion
import com.apk.closetplanner.data.model.Outfit
import com.apk.closetplanner.data.model.OutfitItemCrossRef
import com.apk.closetplanner.data.model.OutfitWithItems
import com.apk.closetplanner.data.model.Season
import kotlinx.coroutines.flow.Flow

@Dao
interface OutfitDao {
    @Transaction
    @Query("SELECT * FROM outfits ORDER BY dateCreated DESC")
    fun getAllOutfits(): Flow<List<OutfitWithItems>>

    @Transaction
    @Query("SELECT * FROM outfits WHERE id = :outfitId")
    suspend fun getOutfitById(outfitId: Long): OutfitWithItems?

    @Transaction
    @Query("SELECT * FROM outfits WHERE occasion = :occasion ORDER BY dateCreated DESC")
    fun getOutfitsByOccasion(occasion: Occasion): Flow<List<OutfitWithItems>>

    @Transaction
    @Query("SELECT * FROM outfits WHERE season = :season OR season = 'ALL_SEASON' ORDER BY dateCreated DESC")
    fun getOutfitsBySeason(season: Season): Flow<List<OutfitWithItems>>

    @Transaction
    @Query("SELECT * FROM outfits WHERE isFavorite = 1 ORDER BY dateCreated DESC")
    fun getFavoriteOutfits(): Flow<List<OutfitWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfit(outfit: Outfit): Long

    @Update
    suspend fun updateOutfit(outfit: Outfit)

    @Delete
    suspend fun deleteOutfit(outfit: Outfit)

    @Query("DELETE FROM outfits WHERE id = :outfitId")
    suspend fun deleteOutfitById(outfitId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfitItemCrossRef(crossRef: OutfitItemCrossRef)

    @Delete
    suspend fun deleteOutfitItemCrossRef(crossRef: OutfitItemCrossRef)

    @Query("DELETE FROM outfit_items WHERE outfitId = :outfitId")
    suspend fun deleteAllItemsFromOutfit(outfitId: Long)

    @Query("UPDATE outfits SET isFavorite = :isFavorite WHERE id = :outfitId")
    suspend fun updateFavoriteStatus(outfitId: Long, isFavorite: Boolean)

    @Query("UPDATE outfits SET wearCount = wearCount + 1, lastWorn = :timestamp WHERE id = :outfitId")
    suspend fun incrementWearCount(outfitId: Long, timestamp: Long)

    @Transaction
    suspend fun createOutfitWithItems(outfit: Outfit, itemIds: List<Long>): Long {
        val outfitId = insertOutfit(outfit)
        itemIds.forEach { itemId ->
            insertOutfitItemCrossRef(OutfitItemCrossRef(outfitId, itemId))
        }
        return outfitId
    }

    @Transaction
    suspend fun updateOutfitItems(outfitId: Long, newItemIds: List<Long>) {
        deleteAllItemsFromOutfit(outfitId)
        newItemIds.forEach { itemId ->
            insertOutfitItemCrossRef(OutfitItemCrossRef(outfitId, itemId))
        }
    }

    @Query("DELETE FROM outfits")
    suspend fun deleteAllOutfits()

    @Query("DELETE FROM outfit_items")
    suspend fun deleteAllOutfitItems()
}
