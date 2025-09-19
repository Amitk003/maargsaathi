# Chatbot Export

This folder contains the necessary files for the chatbot functionality.

## Placement Instructions

To integrate this chatbot into another Android project:

1.  **Copy the `chatbot` folder:**
    Copy the `chatbot` folder located inside this `chatbot_export` directory to:
    `[Your Android Project Root]/app/src/main/java/com/techmania/maargdarshak/users/ui/screen/`
    (This will place the `chatbot` folder alongside other screen subdirectories like `home`, `map`, etc.)

## Code Changes in Other Files

The following changes were made to files outside the `chatbot` directory. You will need to apply these changes manually to your project.

### 1. `app/src/main/java/com/techmania/maargdarshak/data/model/route.kt`

**Change:** Added `routeName` property to the `Route` data class.

**Old Code:**
```kotlin
data class Route(
    val stops: List<String> = emptyList()
    // Add other fields like routeName if needed
)
```

**New Code:**
```kotlin
data class Route(
    val routeName: String = "",
    val stops: List<String> = emptyList()
)
```

### 2. `app/src/main/java/com/techmania/maargdarshak/di/AppModule.kt`

**Change:** Added a `@Provides` function for `ChatbotRepository` to enable dependency injection. Also added the import for `ChatbotRepository`.

**Old Code (relevant section before change):**
```kotlin
    @Provides
    @Singleton
    fun provideGeocoder(app: Application): Geocoder = Geocoder(app, Locale.getDefault())
}
```

**New Code (relevant section after change):**
```kotlin
import com.techmania.maargdarshak.users.ui.screen.chatbot.ChatbotRepository // Added this import

// ... other imports ...

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ... existing provides functions ...

    @Provides
    @Singleton
    fun provideGeocoder(app: Application): Geocoder = Geocoder(app, Locale.getDefault())

    @Provides
    @Singleton
    fun provideChatbotRepository(firestore: FirebaseFirestore): ChatbotRepository {
        return ChatbotRepository(firestore)
    }
}
```

### 3. `app/build.gradle.kts`

**Change:** Added `kotlinx-coroutines-play-services` dependency for Firebase asynchronous operations.

**Old Code (relevant section before change):**
```kotlin
    implementation(libs.firebase.firestore)
```

**New Code (relevant section after change):**
```kotlin
    implementation(libs.firebase.firestore)
    implementation(libs.kotlinx.coroutines.play.services) // Added this line
```

### 4. `gradle/libs.versions.toml`

**Change:** Added version and library entry for `kotlinx-coroutines-play-services`.

**Old Code (relevant sections before change):**
```toml
[versions]
gemini = "0.2.0"


[libraries]
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore-ktx" }
```

**New Code (relevant sections after change):**
```toml
[versions]
gemini = "0.2.0"
kotlinxCoroutinesPlayServices = "1.8.1" # Added this line


[libraries]
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore-ktx" }
kotlinx-coroutines-play-services = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-play-services", version.ref = "kotlinxCoroutinesPlayServices" } # Added this line
```
