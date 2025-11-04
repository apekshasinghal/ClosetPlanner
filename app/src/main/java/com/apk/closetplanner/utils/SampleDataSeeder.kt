package com.apk.closetplanner.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.apk.closetplanner.data.model.*
import com.apk.closetplanner.data.repository.ClothingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

/**
 * Utility to seed the database with sample clothing items for testing
 */
class SampleDataSeeder(
    private val context: Context,
    private val repository: ClothingRepository
) {

    suspend fun seedSampleData(): Int = withContext(Dispatchers.IO) {
        val sampleItems = createSampleItems()
        var count = 0

        sampleItems.forEach { item ->
            try {
                repository.insertItem(item)
                count++
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        count
    }

    private suspend fun createSampleItems(): List<ClothingItem> {
        val items = mutableListOf<ClothingItem>()

        // Download sample images for each item
        // Using Unsplash Source for free clothing/fashion images
        val whiteShirtPath = downloadImage("white_shirt", "https://source.unsplash.com/400x400/?white-shirt,clothing")
        val blackShirtPath = downloadImage("black_shirt", "https://source.unsplash.com/400x400/?black-shirt,fashion")
        val blueJeansPath = downloadImage("blue_jeans", "https://source.unsplash.com/400x400/?jeans,denim")
        val blackPantsPath = downloadImage("black_pants", "https://source.unsplash.com/400x400/?black-pants,trousers")
        val redDressPath = downloadImage("red_dress", "https://source.unsplash.com/400x400/?red-dress,fashion")
        val navyBlazerPath = downloadImage("navy_blazer", "https://source.unsplash.com/400x400/?blazer,suit-jacket")
        val brownShoesPath = downloadImage("brown_shoes", "https://source.unsplash.com/400x400/?brown-shoes,boots")
        val blackShoesPath = downloadImage("black_shoes", "https://source.unsplash.com/400x400/?black-shoes,dress-shoes")
        val whiteSneakersPath = downloadImage("white_sneakers", "https://source.unsplash.com/400x400/?white-sneakers,trainers")
        val graySweaterPath = downloadImage("gray_sweater", "https://source.unsplash.com/400x400/?gray-sweater,knitwear")
        val greenJacketPath = downloadImage("green_jacket", "https://source.unsplash.com/400x400/?green-jacket,outerwear")
        val beigeShortsPath = downloadImage("beige_shorts", "https://source.unsplash.com/400x400/?beige-shorts,summer-clothing")

        // Tops
        items.add(ClothingItem(
            name = "White Cotton T-Shirt",
            imagePath = whiteShirtPath,
            category = Category.TOPS,
            subCategory = SubCategory.T_SHIRT,
            primaryColor = ClothingColor.WHITE,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.CASUAL),
            brand = "Uniqlo",
            notes = "Basic wardrobe essential"
        ))

        items.add(ClothingItem(
            name = "Black Polo Shirt",
            imagePath = blackShirtPath,
            category = Category.TOPS,
            subCategory = SubCategory.SHIRT,
            primaryColor = ClothingColor.BLACK,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.CASUAL, Occasion.BUSINESS),
            brand = "Ralph Lauren"
        ))

        items.add(ClothingItem(
            name = "Gray Wool Sweater",
            imagePath = graySweaterPath,
            category = Category.TOPS,
            subCategory = SubCategory.SWEATER,
            primaryColor = ClothingColor.GRAY,
            season = Season.WINTER,
            occasions = listOf(Occasion.CASUAL, Occasion.BUSINESS),
            brand = "H&M"
        ))

        // Bottoms
        items.add(ClothingItem(
            name = "Blue Denim Jeans",
            imagePath = blueJeansPath,
            category = Category.BOTTOMS,
            subCategory = SubCategory.JEANS,
            primaryColor = ClothingColor.BLUE,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.CASUAL),
            brand = "Levi's",
            notes = "Classic 501 fit"
        ))

        items.add(ClothingItem(
            name = "Black Dress Pants",
            imagePath = blackPantsPath,
            category = Category.BOTTOMS,
            subCategory = SubCategory.PANTS,
            primaryColor = ClothingColor.BLACK,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.BUSINESS, Occasion.FORMAL),
            brand = "Banana Republic"
        ))

        items.add(ClothingItem(
            name = "Beige Chino Shorts",
            imagePath = beigeShortsPath,
            category = Category.BOTTOMS,
            subCategory = SubCategory.SHORTS,
            primaryColor = ClothingColor.BEIGE,
            season = Season.SUMMER,
            occasions = listOf(Occasion.CASUAL, Occasion.BEACH),
            brand = "Gap"
        ))

        // Dresses
        items.add(ClothingItem(
            name = "Red Cocktail Dress",
            imagePath = redDressPath,
            category = Category.DRESSES,
            subCategory = SubCategory.FORMAL_DRESS,
            primaryColor = ClothingColor.RED,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.PARTY, Occasion.DATE, Occasion.FORMAL),
            brand = "Zara"
        ))

        // Outerwear
        items.add(ClothingItem(
            name = "Navy Blue Blazer",
            imagePath = navyBlazerPath,
            category = Category.OUTERWEAR,
            subCategory = SubCategory.BLAZER,
            primaryColor = ClothingColor.NAVY,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.BUSINESS, Occasion.FORMAL),
            brand = "Brooks Brothers",
            notes = "Perfect for interviews"
        ))

        items.add(ClothingItem(
            name = "Olive Green Jacket",
            imagePath = greenJacketPath,
            category = Category.OUTERWEAR,
            subCategory = SubCategory.JACKET,
            primaryColor = ClothingColor.OLIVE,
            season = Season.FALL,
            occasions = listOf(Occasion.CASUAL),
            brand = "North Face"
        ))

        // Shoes
        items.add(ClothingItem(
            name = "Brown Leather Boots",
            imagePath = brownShoesPath,
            category = Category.SHOES,
            subCategory = SubCategory.BOOTS,
            primaryColor = ClothingColor.BROWN,
            season = Season.FALL,
            occasions = listOf(Occasion.CASUAL, Occasion.BUSINESS),
            brand = "Timberland"
        ))

        items.add(ClothingItem(
            name = "Black Dress Shoes",
            imagePath = blackShoesPath,
            category = Category.SHOES,
            subCategory = SubCategory.FLATS,
            primaryColor = ClothingColor.BLACK,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.BUSINESS, Occasion.FORMAL),
            brand = "Cole Haan"
        ))

        items.add(ClothingItem(
            name = "White Sneakers",
            imagePath = whiteSneakersPath,
            category = Category.SHOES,
            subCategory = SubCategory.SNEAKERS,
            primaryColor = ClothingColor.WHITE,
            season = Season.ALL_SEASON,
            occasions = listOf(Occasion.CASUAL, Occasion.SPORTS),
            brand = "Nike",
            notes = "Air Force 1"
        ))

        return items
    }

    /**
     * Download an image from a URL and save it to internal storage
     * Falls back to a colored placeholder if download fails
     */
    private suspend fun downloadImage(name: String, imageUrl: String): String = withContext(Dispatchers.IO) {
        try {
            // Download image using Coil
            val imageLoader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .build()

            val result = imageLoader.execute(request)
            if (result is SuccessResult) {
                val bitmap = (result.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
                    ?: return@withContext createFallbackImage(name)

                // Save to internal storage
                val imagesDir = File(context.filesDir, "images")
                if (!imagesDir.exists()) {
                    imagesDir.mkdirs()
                }

                val imageFile = File(imagesDir, "sample_$name.jpg")
                FileOutputStream(imageFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }

                imageFile.absolutePath
            } else {
                createFallbackImage(name)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            createFallbackImage(name)
        }
    }

    /**
     * Create a colored placeholder image as fallback
     */
    private suspend fun createFallbackImage(name: String): String = withContext(Dispatchers.IO) {
        try {
            // Generate a color based on the name hashcode for consistency
            val color = when {
                name.contains("white", true) -> Color.rgb(240, 240, 240)
                name.contains("black", true) -> Color.rgb(40, 40, 40)
                name.contains("blue", true) -> Color.rgb(70, 130, 180)
                name.contains("red", true) -> Color.rgb(200, 50, 50)
                name.contains("gray", true) -> Color.rgb(150, 150, 150)
                name.contains("green", true) -> Color.rgb(60, 140, 60)
                name.contains("brown", true) -> Color.rgb(139, 90, 43)
                name.contains("beige", true) -> Color.rgb(245, 230, 200)
                name.contains("navy", true) -> Color.rgb(20, 30, 90)
                else -> Color.rgb(180, 180, 180)
            }

            val bitmap = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val paint = Paint().apply {
                this.color = color
                style = Paint.Style.FILL
            }

            canvas.drawRect(0f, 0f, 400f, 400f, paint)

            // Add a border
            val borderPaint = Paint().apply {
                this.color = Color.DKGRAY
                style = Paint.Style.STROKE
                strokeWidth = 8f
            }
            canvas.drawRect(4f, 4f, 396f, 396f, borderPaint)

            // Save to internal storage
            val imagesDir = File(context.filesDir, "images")
            if (!imagesDir.exists()) {
                imagesDir.mkdirs()
            }

            val imageFile = File(imagesDir, "sample_$name.jpg")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }

            bitmap.recycle()
            imageFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        // TODO: Add method to repository to delete all items
        // This would be useful for testing
    }
}
