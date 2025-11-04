# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

ClosetPlanner is an Android wardrobe management app that allows users to:
- Photograph and catalog clothing items with detailed metadata (category, color, season, occasion)
- Get AI-powered outfit suggestions based on color matching and style compatibility
- Create and save outfit combinations
- Filter and browse their digital closet

**Tech Stack**: Kotlin, View Binding, Room Database, Coroutines/Flow, Coil for image loading, Material Components (Material 2)

**Min SDK**: 24 (Android 7.0) | **Target SDK**: 36

**IMPORTANT - Material Design Version**: This app uses **Material Components (Material 2)**, NOT Material3. The theme is `Theme.MaterialComponents.DayNight.DarkActionBar`. Always use `Widget.MaterialComponents.*` styles, NOT `Widget.Material3.*` styles. Using Material3 styles will cause runtime crashes due to missing theme attributes.

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install and run on connected device
./gradlew installDebug

# Run tests
./gradlew test                    # Unit tests
./gradlew connectedAndroidTest    # Instrumented tests
```

## Architecture

### Database Layer (`data/`)

**Room Database**: `ClosetPlannerDatabase` is a singleton providing DAOs for clothing items and outfits.

**Key Entities**:
- `ClothingItem`: Main entity with 15+ attributes including category, subcategory, colors, season, occasions, brand, wear tracking
- `Outfit`: Container for outfit metadata (name, occasion, season, wear tracking)
- `OutfitItemCrossRef`: Junction table for many-to-many relationship between outfits and items
- `OutfitWithItems`: Relation class joining Outfit with its ClothingItem list

**Type Converters**: `Converters` class handles enum and list serialization for Room. All enums (Category, Season, Occasion, ClothingColor) serialize via name strings.

**Repository Pattern**: `ClothingRepository` wraps both DAOs, exposing Flow-based streams for reactive UI updates. All database operations are suspend functions or Flow streams.

### Data Models (`data/model/`)

**Enums with Business Logic**:
- `Category` (6 types: TOPS, BOTTOMS, DRESSES, OUTERWEAR, SHOES, ACCESSORIES)
- `SubCategory` (25+ types, each linked to parent Category via `parentCategory`)
- `ClothingColor` (19 colors with hex values + `complementaryColors()` function for AI matching)
- `Season` (SPRING, SUMMER, FALL, WINTER, ALL_SEASON)
- `Occasion` (CASUAL, BUSINESS, FORMAL, PARTY, SPORTS, BEACH, DATE, ANY)

**Color Matching Algorithm**: `ClothingColor.complementaryColors()` returns compatible colors for outfit suggestions. This is the foundation for AI outfit generation.

### AI Outfit Generation (`data/OutfitSuggestionEngine.kt`)

**OutfitSuggestionEngine** generates outfit combinations using:
- **Color Compatibility**: Uses `ClothingColor.complementaryColors()` to find items that visually harmonize
- **Category Pairing**: Creates two outfit types:
  - Regular: Top + Bottom + Shoes + Optional Outerwear
  - Dress-based: Dress + Shoes + Optional Outerwear
- **Season/Occasion Matching**: Filters items by compatibility (ALL_SEASON and ANY work with everything)
- **Match Scoring**: Calculates 0-100 score based on color harmony and compatibility
- **Smart Deduplication**: Tracks recently used items via `excludeItemIds` to avoid repetition

**Algorithm Flow**:
1. Group items by category (tops, bottoms, dresses, shoes, outerwear)
2. Randomly select anchor item (top or dress)
3. Find compatible matches using color/season/occasion filters
4. Calculate match score for the combination
5. Generate human-readable reason string
6. Return `OutfitSuggestion` with items, score, and reason

### UI Layer (`ui/`)

**Navigation**: Uses Android Navigation Component with responsive layouts:
- Tablet (w600dp+): Navigation drawer with all screens
- Phone: Bottom navigation (3 tabs) + overflow menu for Settings
- `AppBarConfiguration` defines top-level destinations to control back button behavior

**Fragments**:
- `transform/TransformFragment` (nav_transform): **My Closet** - Grid display (2-3 columns) of all clothing items with Coil image loading
- `reflow/ReflowFragment` (nav_reflow): **Add Item** - Form with optional fields, image picker bottom sheet, smart dropdowns
- `slideshow/SlideshowFragment` (nav_slideshow): **My Outfits** - AI outfit suggestions with "Generate More" button, displays 3 outfits at a time
- `settings/SettingsFragment` (nav_settings): Settings including "Load Sample Data" button for testing

**ViewModel Pattern**: ViewModels extend `AndroidViewModel` to access Application context for database initialization. They expose LiveData streams from repository Flow streams using `.asLiveData()`.

**Image Loading**: Coil library loads images from internal storage paths. Images are stored in `context.filesDir/images/` directory.

### Utilities (`utils/`)

**ImagePickerHelper**: Handles camera capture and gallery selection using ActivityResultContracts. Requires fragment to register launchers. Creates temporary URIs via FileProvider.

**ImageUtils**: Processes images before storage:
- Resizes to max 1024px dimension
- Fixes EXIF orientation
- Compresses to JPEG at 85% quality
- Saves to internal storage with unique timestamp-based names

**PermissionHelper**: Manages runtime permissions for camera and storage. Handles API level differences (READ_MEDIA_IMAGES for API 33+, READ_EXTERNAL_STORAGE for older).

**SampleDataSeeder**: Utility for testing that programmatically generates 12 clothing items with colored placeholder images. Triggered from Settings screen via "Load Sample Data" button. Creates diverse items across all categories (tops, bottoms, dresses, shoes, outerwear) with realistic attributes.

### Image Storage Architecture

**FileProvider Setup**: `@xml/file_paths` defines two paths:
- `external-files-path`: For temporary camera captures
- `files-path`: For permanent internal storage

**Workflow**:
1. Camera/gallery selection creates URI
2. `ImageUtils.saveImageToInternalStorage()` processes and saves to `filesDir/images/`
3. `ClothingItem.imagePath` stores absolute path string
4. Coil loads images via `File(imagePath)`

## Data Flow

1. **Adding Items**: Fragment → ViewModel → Repository → DAO → Room DB
2. **Displaying Items**: Room DB → DAO → Repository (Flow) → ViewModel (LiveData) → Fragment → Adapter
3. **Image Handling**: Camera/Gallery → Temp URI → ImageUtils processing → Internal storage → Database path reference
4. **Outfit Generation**: Fragment → ViewModel → OutfitSuggestionEngine → Repository (queries) → Returns OutfitSuggestion list

## Add Item Design Decision

**All Fields Are Optional**: Users can save items with minimal or no input. This supports quick bulk entry workflows.

- No image? Stored with empty path `""`
- No name? Auto-generated: `"Unlabeled Item {timestamp}"`
- No category/color? Defaults to `TOPS`/`BLACK` (temporary)

**Rationale**: Allows rapid item entry followed by batch categorization later.

**Batch Categorization**: A `BatchCategorizationService` is scaffolded for future ML-based auto-categorization:
- DAO queries: `getItemsWithoutImages()`, `getUnlabeledItems()`, `getItemsNeedingCategorization()`
- Can use ML Kit Image Labeling, Object Detection, or custom models
- Run trigger TBD: app startup, scheduled job, manual, or after X items

## Outfit Suggestions UI Flow

**My Outfits Screen** (SlideshowFragment):
1. On load, generates 3 outfit suggestions automatically
2. Each suggestion shown as a card with:
   - Match score percentage (e.g., "95% Match")
   - Reason string (e.g., "Colors complement each other well • Perfect for Fall")
   - Horizontal scroll of clothing item images
   - "Save Outfit" button
3. "Generate More Outfits" button creates 3 fresh suggestions
4. Empty state shown if closet has no items
5. Save dialog prompts for outfit name before saving to database

**Layouts**:
- `fragment_slideshow.xml`: Main screen with generate button, loading/error/empty states
- `item_outfit_suggestion.xml`: Individual outfit card with match score, reason, items container
- `item_outfit_clothing.xml`: Individual clothing item display (100x100 image + name + category)
- `dialog_save_outfit.xml`: Simple text input for naming saved outfits

## Gradle Configuration

**Version Catalog**: All dependencies defined in `gradle/libs.versions.toml`

**Key Dependencies**:
- Room 2.6.1 with KSP compiler
- Coil 2.7.0 for image loading
- Kotlin Coroutines 1.7.3
- Material Components (Material 2) via `material` library
- Navigation Component for fragment navigation

**KSP**: Room annotation processor uses KSP instead of kapt. Plugin applied in app/build.gradle.kts.

## Permissions

App requires runtime permissions:
- `CAMERA`: For taking photos of clothing items
- `READ_MEDIA_IMAGES` (API 33+) or `READ_EXTERNAL_STORAGE` (older): For gallery access
- All permissions handled via `PermissionHelper` with proper rationale dialogs

## Testing the App

1. **Load Sample Data**: Navigate to Settings → "Load Sample Data" to add 12 test items
2. **View Closet**: Go to "My Closet" to see grid of items
3. **Add New Item**: Use "Add Item" screen with image picker bottom sheet
4. **Generate Outfits**: Navigate to "My Outfits" to see AI-generated suggestions
5. **Generate More**: Tap button to get fresh outfit combinations
6. **Save Outfits**: Tap "Save Outfit" on any suggestion to name and save it

## Common Development Patterns

**When adding new UI components**:
- Use `Widget.MaterialComponents.*` styles only (NOT Material3)
- Follow ViewBinding pattern for view access
- Extend `AndroidViewModel` if database access needed
- Use Flow/LiveData for reactive data

**When adding database queries**:
- Add to appropriate DAO as suspend function (single fetch) or Flow (stream)
- Expose through Repository with same signature
- ViewModel converts Flow to LiveData using `.asLiveData()`

**When working with images**:
- Always use `ImageUtils.saveImageToInternalStorage()` for processing
- Store absolute path in database, not URI
- Load with Coil using `File(imagePath)` with placeholder/error drawables

**When adding new clothing attributes**:
- Add field to `ClothingItem` entity
- Add TypeConverter if not a primitive type
- Update DAO queries that need to filter by the attribute
- Add UI controls in ReflowFragment (Add Item screen)
