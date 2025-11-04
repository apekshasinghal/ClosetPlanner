package com.apk.closetplanner.ui.slideshow

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.apk.closetplanner.data.OutfitSuggestion
import com.apk.closetplanner.data.OutfitSuggestionEngine
import com.apk.closetplanner.data.database.ClosetPlannerDatabase
import com.apk.closetplanner.data.model.Occasion
import com.apk.closetplanner.data.model.Season
import com.apk.closetplanner.data.repository.ClothingRepository
import kotlinx.coroutines.launch

class SlideshowViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClothingRepository
    private val suggestionEngine: OutfitSuggestionEngine

    private val _suggestions = MutableLiveData<List<OutfitSuggestion>>()
    val suggestions: LiveData<List<OutfitSuggestion>> = _suggestions

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _emptyState = MutableLiveData<Boolean>()
    val emptyState: LiveData<Boolean> = _emptyState

    // Track items used in recent suggestions to avoid repetition
    private val recentlyUsedItemIds = mutableSetOf<Long>()

    init {
        val database = ClosetPlannerDatabase.getDatabase(application)
        repository = ClothingRepository(
            database.clothingItemDao(),
            database.outfitDao()
        )
        suggestionEngine = OutfitSuggestionEngine(repository)
    }

    /**
     * Generate new outfit suggestions
     */
    fun generateOutfits(
        season: Season? = null,
        occasion: Occasion? = null
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null

                val outfits = suggestionEngine.generateOutfits(
                    count = 3,
                    season = season,
                    occasion = occasion,
                    excludeItemIds = recentlyUsedItemIds
                )

                if (outfits.isEmpty()) {
                    _emptyState.value = true
                    _suggestions.value = emptyList()
                } else {
                    _emptyState.value = false
                    _suggestions.value = outfits

                    // Track used items (but limit cache to prevent running out of items)
                    outfits.forEach { outfit ->
                        outfit.items.forEach { item ->
                            recentlyUsedItemIds.add(item.id)
                        }
                    }

                    // Clear cache if it gets too large
                    if (recentlyUsedItemIds.size > 20) {
                        recentlyUsedItemIds.clear()
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error generating outfits: ${e.message}"
                _suggestions.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Clear recently used items cache and generate fresh suggestions
     */
    fun refreshSuggestions() {
        recentlyUsedItemIds.clear()
        generateOutfits()
    }

    /**
     * Save an outfit to favorites
     */
    fun saveOutfit(outfit: OutfitSuggestion, name: String) {
        viewModelScope.launch {
            try {
                repository.saveOutfit(
                    name = name,
                    itemIds = outfit.items.map { it.id },
                    notes = outfit.reason
                )
            } catch (e: Exception) {
                _errorMessage.value = "Error saving outfit: ${e.message}"
            }
        }
    }
}
