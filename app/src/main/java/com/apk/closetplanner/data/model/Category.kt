package com.apk.closetplanner.data.model

enum class Category(val displayName: String) {
    TOPS("Tops"),
    BOTTOMS("Bottoms"),
    DRESSES("Dresses"),
    OUTERWEAR("Outerwear"),
    SHOES("Shoes"),
    ACCESSORIES("Accessories");

    companion object {
        fun fromString(value: String): Category {
            return values().find { it.name == value } ?: TOPS
        }
    }
}

enum class SubCategory(val displayName: String, val parentCategory: Category) {
    // Tops
    T_SHIRT("T-Shirt", Category.TOPS),
    SHIRT("Shirt", Category.TOPS),
    BLOUSE("Blouse", Category.TOPS),
    TANK_TOP("Tank Top", Category.TOPS),
    SWEATER("Sweater", Category.TOPS),
    HOODIE("Hoodie", Category.TOPS),

    // Bottoms
    JEANS("Jeans", Category.BOTTOMS),
    PANTS("Pants", Category.BOTTOMS),
    SHORTS("Shorts", Category.BOTTOMS),
    SKIRT("Skirt", Category.BOTTOMS),
    LEGGINGS("Leggings", Category.BOTTOMS),

    // Dresses
    CASUAL_DRESS("Casual Dress", Category.DRESSES),
    FORMAL_DRESS("Formal Dress", Category.DRESSES),
    MAXI_DRESS("Maxi Dress", Category.DRESSES),
    MINI_DRESS("Mini Dress", Category.DRESSES),

    // Outerwear
    JACKET("Jacket", Category.OUTERWEAR),
    COAT("Coat", Category.OUTERWEAR),
    CARDIGAN("Cardigan", Category.OUTERWEAR),
    BLAZER("Blazer", Category.OUTERWEAR),

    // Shoes
    SNEAKERS("Sneakers", Category.SHOES),
    BOOTS("Boots", Category.SHOES),
    HEELS("Heels", Category.SHOES),
    SANDALS("Sandals", Category.SHOES),
    FLATS("Flats", Category.SHOES),

    // Accessories
    BAG("Bag", Category.ACCESSORIES),
    HAT("Hat", Category.ACCESSORIES),
    JEWELRY("Jewelry", Category.ACCESSORIES),
    SCARF("Scarf", Category.ACCESSORIES),
    BELT("Belt", Category.ACCESSORIES);

    companion object {
        fun fromString(value: String): SubCategory? {
            return values().find { it.name == value }
        }

        fun forCategory(category: Category): List<SubCategory> {
            return values().filter { it.parentCategory == category }
        }
    }
}
