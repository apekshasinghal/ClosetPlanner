package com.apk.closetplanner.data

import com.apk.closetplanner.data.model.*
import com.apk.closetplanner.data.repository.ClothingRepository
import kotlinx.coroutines.flow.first
import kotlin.random.Random

/**
 * Engine for generating AI-powered outfit suggestions
 * Uses color matching, category pairing, and season/occasion compatibility
 */
class OutfitSuggestionEngine(
    private val repository: ClothingRepository
) {

    /**
     * Generate outfit suggestions based on user's closet items
     * @param count Number of outfits to generate (default 3)
     * @param season Optional season filter
     * @param occasion Optional occasion filter
     * @param excludeItemIds Items to exclude from suggestions (to avoid repeating recently shown items)
     */
    suspend fun generateOutfits(
        count: Int = 3,
        season: Season? = null,
        occasion: Occasion? = null,
        excludeItemIds: Set<Long> = emptySet()
    ): List<OutfitSuggestion> {
        // Get all items from closet
        val allItems = repository.getAllItems().first()
            .filter { it.id !in excludeItemIds }

        if (allItems.isEmpty()) {
            return emptyList()
        }

        // Group items by category
        val tops = allItems.filter { it.category == Category.TOPS }
        val bottoms = allItems.filter { it.category == Category.BOTTOMS }
        val dresses = allItems.filter { it.category == Category.DRESSES }
        val shoes = allItems.filter { it.category == Category.SHOES }
        val outerwear = allItems.filter { it.category == Category.OUTERWEAR }

        val suggestions = mutableListOf<OutfitSuggestion>()
        val usedCombinations = mutableSetOf<Set<Long>>()

        // Try to generate requested number of outfits
        var attempts = 0
        val maxAttempts = count * 10 // Avoid infinite loops

        while (suggestions.size < count && attempts < maxAttempts) {
            attempts++

            // Randomly decide between dress-based or top+bottom-based outfit
            val outfit = if (dresses.isNotEmpty() && Random.nextBoolean()) {
                generateDressOutfit(dresses, shoes, outerwear, season, occasion)
            } else {
                generateRegularOutfit(tops, bottoms, shoes, outerwear, season, occasion)
            }

            // Check if outfit is valid and not duplicate
            if (outfit != null) {
                val itemIds = outfit.items.map { it.id }.toSet()
                if (itemIds !in usedCombinations) {
                    suggestions.add(outfit)
                    usedCombinations.add(itemIds)
                }
            }
        }

        return suggestions
    }

    /**
     * Generate a dress-based outfit: dress + shoes + optional outerwear
     */
    private fun generateDressOutfit(
        dresses: List<ClothingItem>,
        shoes: List<ClothingItem>,
        outerwear: List<ClothingItem>,
        season: Season?,
        occasion: Occasion?
    ): OutfitSuggestion? {
        // Pick a random dress
        val dress = dresses.randomOrNull() ?: return null

        // Filter shoes that match the dress
        val matchingShoes = shoes.filter { shoe ->
            isColorCompatible(dress.primaryColor, shoe.primaryColor) &&
            isSeasonCompatible(dress.season, shoe.season, season) &&
            isOccasionCompatible(dress.occasions, shoe.occasions, occasion)
        }

        val selectedShoe = matchingShoes.randomOrNull() ?: shoes.randomOrNull() ?: return null

        // Optionally add outerwear if season appropriate
        val selectedOuterwear = if (season in listOf(Season.FALL, Season.WINTER, null) && outerwear.isNotEmpty()) {
            outerwear.filter { outer ->
                isColorCompatible(dress.primaryColor, outer.primaryColor) &&
                isSeasonCompatible(dress.season, outer.season, season)
            }.randomOrNull()
        } else null

        val items = listOfNotNull(dress, selectedShoe, selectedOuterwear)
        return OutfitSuggestion(
            items = items,
            matchScore = calculateMatchScore(items),
            reason = buildReasonString(items)
        )
    }

    /**
     * Generate a regular outfit: top + bottom + shoes + optional outerwear
     */
    private fun generateRegularOutfit(
        tops: List<ClothingItem>,
        bottoms: List<ClothingItem>,
        shoes: List<ClothingItem>,
        outerwear: List<ClothingItem>,
        season: Season?,
        occasion: Occasion?
    ): OutfitSuggestion? {
        // Pick a random top
        val top = tops.randomOrNull() ?: return null

        // Find bottoms that match the top
        val matchingBottoms = bottoms.filter { bottom ->
            isColorCompatible(top.primaryColor, bottom.primaryColor) &&
            isSeasonCompatible(top.season, bottom.season, season) &&
            isOccasionCompatible(top.occasions, bottom.occasions, occasion)
        }

        val selectedBottom = matchingBottoms.randomOrNull() ?: bottoms.randomOrNull() ?: return null

        // Find shoes that match the outfit
        val matchingShoes = shoes.filter { shoe ->
            isColorCompatible(top.primaryColor, shoe.primaryColor) &&
            isColorCompatible(selectedBottom.primaryColor, shoe.primaryColor) &&
            isSeasonCompatible(top.season, shoe.season, season) &&
            isSeasonCompatible(selectedBottom.season, shoe.season, season) &&
            isOccasionCompatible(top.occasions, shoe.occasions, occasion) &&
            isOccasionCompatible(selectedBottom.occasions, shoe.occasions, occasion)
        }

        val selectedShoe = matchingShoes.randomOrNull() ?: shoes.randomOrNull() ?: return null

        // Optionally add outerwear
        val selectedOuterwear = if (season in listOf(Season.FALL, Season.WINTER, null) && outerwear.isNotEmpty()) {
            outerwear.filter { outer ->
                isColorCompatible(top.primaryColor, outer.primaryColor) &&
                isSeasonCompatible(top.season, outer.season, season)
            }.randomOrNull()
        } else null

        val items = listOfNotNull(top, selectedBottom, selectedShoe, selectedOuterwear)
        return OutfitSuggestion(
            items = items,
            matchScore = calculateMatchScore(items),
            reason = buildReasonString(items)
        )
    }

    /**
     * Check if two colors are compatible using the color matching logic
     */
    private fun isColorCompatible(color1: ClothingColor, color2: ClothingColor): Boolean {
        if (color1 == color2) return true
        return color2 in ClothingColor.complementaryColors(color1)
    }

    /**
     * Check if items are season compatible
     */
    private fun isSeasonCompatible(
        itemSeason: Season,
        otherItemSeason: Season,
        filterSeason: Season?
    ): Boolean {
        // ALL_SEASON items work with everything
        if (itemSeason == Season.ALL_SEASON || otherItemSeason == Season.ALL_SEASON) {
            return true
        }

        // If filter season is specified, both items should match it
        if (filterSeason != null) {
            return (itemSeason == filterSeason || itemSeason == Season.ALL_SEASON) &&
                   (otherItemSeason == filterSeason || otherItemSeason == Season.ALL_SEASON)
        }

        // Otherwise, items should have same season
        return itemSeason == otherItemSeason
    }

    /**
     * Check if items are occasion compatible
     */
    private fun isOccasionCompatible(
        occasions1: List<Occasion>,
        occasions2: List<Occasion>,
        filterOccasion: Occasion?
    ): Boolean {
        // ANY occasion works with everything
        if (Occasion.ANY in occasions1 || Occasion.ANY in occasions2) {
            return true
        }

        // If filter occasion specified, both items should support it
        if (filterOccasion != null) {
            return filterOccasion in occasions1 && filterOccasion in occasions2
        }

        // Otherwise, items should have at least one common occasion
        return occasions1.intersect(occasions2.toSet()).isNotEmpty()
    }

    /**
     * Calculate a match score for the outfit (0-100)
     * Higher score = better color harmony and compatibility
     */
    private fun calculateMatchScore(items: List<ClothingItem>): Int {
        if (items.size < 2) return 50

        var score = 50
        val colors = items.map { it.primaryColor }

        // Check color compatibility between all pairs
        var compatiblePairs = 0
        var totalPairs = 0
        for (i in colors.indices) {
            for (j in i + 1 until colors.size) {
                totalPairs++
                if (isColorCompatible(colors[i], colors[j])) {
                    compatiblePairs++
                }
            }
        }

        if (totalPairs > 0) {
            score = (compatiblePairs.toFloat() / totalPairs * 100).toInt()
        }

        // Bonus points for season consistency
        val seasons = items.map { it.season }.distinct()
        if (seasons.size == 1 || seasons.contains(Season.ALL_SEASON)) {
            score = minOf(100, score + 10)
        }

        // Bonus points for occasion consistency
        val allOccasions = items.flatMap { it.occasions }.distinct()
        if (allOccasions.size <= 3) {
            score = minOf(100, score + 10)
        }

        return score
    }

    /**
     * Build a human-readable reason string explaining why this outfit works
     */
    private fun buildReasonString(items: List<ClothingItem>): String {
        val reasons = mutableListOf<String>()

        // Color harmony
        val colors = items.map { it.primaryColor.displayName }.distinct()
        if (colors.size <= 2) {
            reasons.add("Colors complement each other well")
        }

        // Season appropriateness
        val seasons = items.map { it.season }.distinct().filter { it != Season.ALL_SEASON }
        if (seasons.size == 1) {
            reasons.add("Perfect for ${seasons[0].displayName}")
        }

        // Occasion
        val commonOccasions = items
            .map { it.occasions.toSet() }
            .reduce { acc, occasions -> acc.intersect(occasions) }
            .filter { it != Occasion.ANY }

        if (commonOccasions.isNotEmpty()) {
            reasons.add("Great for ${commonOccasions.first().displayName}")
        }

        return reasons.joinToString(" • ").ifEmpty { "A balanced outfit" }
    }
}

/**
 * Data class representing a suggested outfit
 */
data class OutfitSuggestion(
    val items: List<ClothingItem>,
    val matchScore: Int,
    val reason: String
)
