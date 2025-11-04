package com.apk.closetplanner.data.model

enum class ClothingColor(val displayName: String, val hexValue: String) {
    BLACK("Black", "#000000"),
    WHITE("White", "#FFFFFF"),
    GRAY("Gray", "#808080"),
    NAVY("Navy", "#000080"),
    BLUE("Blue", "#0000FF"),
    LIGHT_BLUE("Light Blue", "#87CEEB"),
    RED("Red", "#FF0000"),
    PINK("Pink", "#FFC0CB"),
    PURPLE("Purple", "#800080"),
    GREEN("Green", "#008000"),
    OLIVE("Olive", "#808000"),
    YELLOW("Yellow", "#FFFF00"),
    ORANGE("Orange", "#FFA500"),
    BROWN("Brown", "#8B4513"),
    BEIGE("Beige", "#F5F5DC"),
    CREAM("Cream", "#FFFDD0"),
    GOLD("Gold", "#FFD700"),
    SILVER("Silver", "#C0C0C0"),
    MULTICOLOR("Multicolor", "#000000");

    companion object {
        fun fromString(value: String): ClothingColor {
            return values().find { it.name == value } ?: BLACK
        }

        // Color matching rules for outfit suggestions
        fun complementaryColors(color: ClothingColor): List<ClothingColor> {
            return when (color) {
                BLACK, GRAY -> listOf(WHITE, RED, BLUE, PINK, YELLOW, BEIGE, CREAM, GOLD, SILVER)
                WHITE, CREAM, BEIGE -> listOf(BLACK, NAVY, BLUE, RED, GREEN, BROWN, GRAY)
                NAVY, BLUE, LIGHT_BLUE -> listOf(WHITE, CREAM, BEIGE, BROWN, RED, ORANGE)
                RED, PINK -> listOf(WHITE, BLACK, NAVY, BEIGE, GRAY)
                PURPLE -> listOf(WHITE, BLACK, YELLOW, GRAY, SILVER)
                GREEN, OLIVE -> listOf(WHITE, BEIGE, BROWN, CREAM, BLACK)
                YELLOW, ORANGE, GOLD -> listOf(WHITE, NAVY, BLUE, GRAY, BLACK, BROWN)
                BROWN -> listOf(WHITE, CREAM, BEIGE, BLUE, NAVY, ORANGE, GREEN)
                SILVER -> listOf(BLACK, NAVY, GRAY, BLUE, PURPLE)
                MULTICOLOR -> listOf(BLACK, WHITE, NAVY, GRAY, BEIGE)
            }
        }
    }
}
