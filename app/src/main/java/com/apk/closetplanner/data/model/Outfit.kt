package com.apk.closetplanner.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "outfits")
data class Outfit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val occasion: Occasion = Occasion.ANY,
    val season: Season = Season.ALL_SEASON,
    val isFavorite: Boolean = false,
    val dateCreated: Long = System.currentTimeMillis(),
    val lastWorn: Long? = null,
    val wearCount: Int = 0,
    val notes: String? = null
)

@Entity(
    tableName = "outfit_items",
    primaryKeys = ["outfitId", "itemId"]
)
data class OutfitItemCrossRef(
    val outfitId: Long,
    val itemId: Long
)

data class OutfitWithItems(
    @Embedded val outfit: Outfit,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = OutfitItemCrossRef::class,
            parentColumn = "outfitId",
            entityColumn = "itemId"
        )
    )
    val items: List<ClothingItem>
)
