package com.apk.closetplanner.ui.transform

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.apk.closetplanner.data.database.ClosetPlannerDatabase
import com.apk.closetplanner.data.model.Category
import com.apk.closetplanner.data.model.ClothingColor
import com.apk.closetplanner.data.model.ClothingItem
import com.apk.closetplanner.data.model.Season
import com.apk.closetplanner.data.repository.ClothingRepository
import kotlinx.coroutines.launch

class TransformViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClothingRepository
    private val _selectedCategory = MutableLiveData<Category?>()
    private val _selectedSeason = MutableLiveData<Season?>()
    private val _selectedColor = MutableLiveData<ClothingColor?>()

    init {
        val database = ClosetPlannerDatabase.getDatabase(application)
        repository = ClothingRepository(database.clothingItemDao(), database.outfitDao())
    }

    val allItems: LiveData<List<ClothingItem>> = repository.getAllItems().asLiveData()

    val selectedCategory: LiveData<Category?> = _selectedCategory
    val selectedSeason: LiveData<Season?> = _selectedSeason
    val selectedColor: LiveData<ClothingColor?> = _selectedColor

    fun getFilteredItems(): LiveData<List<ClothingItem>> {
        return repository.getFilteredItems(
            _selectedCategory.value,
            _selectedSeason.value,
            _selectedColor.value
        ).asLiveData()
    }

    fun setCategory(category: Category?) {
        _selectedCategory.value = category
    }

    fun setSeason(season: Season?) {
        _selectedSeason.value = season
    }

    fun setColor(color: ClothingColor?) {
        _selectedColor.value = color
    }

    fun clearFilters() {
        _selectedCategory.value = null
        _selectedSeason.value = null
        _selectedColor.value = null
    }

    fun toggleFavorite(item: ClothingItem) {
        viewModelScope.launch {
            repository.updateFavoriteStatus(item.id, !item.isFavorite)
        }
    }

    fun deleteItem(item: ClothingItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }
}