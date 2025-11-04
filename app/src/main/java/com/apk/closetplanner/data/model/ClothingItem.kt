package com.apk.closetplanner.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters

@Entity(tableName = "clothing_items")
@TypeConverters(Converters::class)
data class ClothingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val imagePath: String,
    val category: Category,
    val subCategory: SubCategory? = null,
    val primaryColor: ClothingColor,
    val secondaryColors: List<ClothingColor> = emptyList(),
    val season: Season = Season.ALL_SEASON,
    val occasions: List<Occasion> = listOf(Occasion.ANY),
    val brand: String? = null,
    val notes: String? = null,
    val isFavorite: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis(),
    val lastWorn: Long? = null,
    val wearCount: Int = 0
)

class Converters {
    @TypeConverter
    fun fromCategory(category: Category): String {
        return category.name
    }

    @TypeConverter
    fun toCategory(value: String): Category {
        return Category.fromString(value)
    }

    @TypeConverter
    fun fromSubCategory(subCategory: SubCategory?): String? {
        return subCategory?.name
    }

    @TypeConverter
    fun toSubCategory(value: String?): SubCategory? {
        return value?.let { SubCategory.fromString(it) }
    }

    @TypeConverter
    fun fromClothingColor(color: ClothingColor): String {
        return color.name
    }

    @TypeConverter
    fun toClothingColor(value: String): ClothingColor {
        return ClothingColor.fromString(value)
    }

    @TypeConverter
    fun fromClothingColorList(colors: List<ClothingColor>): String {
        return colors.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toClothingColorList(value: String): List<ClothingColor> {
        if (value.isEmpty()) return emptyList()
        return value.split(",").map { ClothingColor.fromString(it) }
    }

    @TypeConverter
    fun fromSeason(season: Season): String {
        return season.name
    }

    @TypeConverter
    fun toSeason(value: String): Season {
        return Season.fromString(value)
    }

    @TypeConverter
    fun fromOccasionList(occasions: List<Occasion>): String {
        return occasions.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toOccasionList(value: String): List<Occasion> {
        if (value.isEmpty()) return emptyList()
        return value.split(",").map { Occasion.fromString(it) }
    }
}
