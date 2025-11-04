package com.apk.closetplanner.data.model

enum class Season(val displayName: String) {
    SPRING("Spring"),
    SUMMER("Summer"),
    FALL("Fall"),
    WINTER("Winter"),
    ALL_SEASON("All Season");

    companion object {
        fun fromString(value: String): Season {
            return values().find { it.name == value } ?: ALL_SEASON
        }
    }
}
