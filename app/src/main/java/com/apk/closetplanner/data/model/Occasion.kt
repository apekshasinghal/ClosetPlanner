package com.apk.closetplanner.data.model

enum class Occasion(val displayName: String) {
    CASUAL("Casual"),
    BUSINESS("Business"),
    FORMAL("Formal"),
    PARTY("Party"),
    SPORTS("Sports"),
    BEACH("Beach"),
    DATE("Date Night"),
    ANY("Any Occasion");

    companion object {
        fun fromString(value: String): Occasion {
            return values().find { it.name == value } ?: ANY
        }
    }
}
