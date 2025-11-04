package com.apk.closetplanner.ui.reflow

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apk.closetplanner.data.database.ClosetPlannerDatabase
import com.apk.closetplanner.data.model.ClothingItem
import com.apk.closetplanner.data.repository.ClothingRepository
import kotlinx.coroutines.launch

class ReflowViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClothingRepository

    init {
        val database = ClosetPlannerDatabase.getDatabase(application)
        repository = ClothingRepository(database.clothingItemDao(), database.outfitDao())
    }

    fun insertItem(item: ClothingItem) {
        viewModelScope.launch {
            repository.insertItem(item)
        }
    }
}