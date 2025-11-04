package com.apk.closetplanner.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.apk.closetplanner.data.dao.ClothingItemDao
import com.apk.closetplanner.data.dao.OutfitDao
import com.apk.closetplanner.data.model.ClothingItem
import com.apk.closetplanner.data.model.Converters
import com.apk.closetplanner.data.model.Outfit
import com.apk.closetplanner.data.model.OutfitItemCrossRef

@Database(
    entities = [
        ClothingItem::class,
        Outfit::class,
        OutfitItemCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ClosetPlannerDatabase : RoomDatabase() {
    abstract fun clothingItemDao(): ClothingItemDao
    abstract fun outfitDao(): OutfitDao

    companion object {
        @Volatile
        private var INSTANCE: ClosetPlannerDatabase? = null

        fun getDatabase(context: Context): ClosetPlannerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClosetPlannerDatabase::class.java,
                    "closet_planner_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
