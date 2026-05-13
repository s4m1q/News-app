# News

News is an Android news application created by Samir Sibatullin, a student at HSE University, as a final project for the Android Development course.

The app loads news from The Guardian Content API and displays them in a clean, scrollable feed with images, publication dates, short descriptions, and links to full articles.

## Features

- News feed powered by The Guardian Content API
- Sections: Technology, Business, Sport, World, Culture
- Pull-to-refresh for the selected section
- Article cards with image, title, source, date, and short description
- Chrome Custom Tabs support for opening full articles
- In-memory caching for already opened sections
- Visible horizontal scrollbar for section filters
- Visible vertical scrollbar for the news feed
- Custom launcher icon and app name

## Tech Stack

- Kotlin
- Android SDK
- MVVM architecture
- RecyclerView
- CardView
- SwipeRefreshLayout
- Retrofit2
- OkHttp
- Gson
- Glide
- Coroutines
- The Guardian Content API

## API Token Setup

The real Guardian API token is not stored in the public repository.

Before running the app, open this file:

```text
app/build.gradle.kts
```

Find this line:

```kotlin
buildConfigField("String", "GUARDIAN_API_KEY", "\"токен\"")
```

Replace `токен` with your own The Guardian Content API key:

```kotlin
buildConfigField("String", "GUARDIAN_API_KEY", "\"YOUR_API_KEY_HERE\"")
```

Do not commit your real API key to a public repository.

## API

The application uses The Guardian Content API.

Base URL:

```text
https://content.guardianapis.com/
```

Main endpoint:

```text
/search
```

Request parameters:

```text
section=technology | business | sport | world | culture
show-fields=thumbnail,trailText
order-by=newest
page-size=20
```

## Project Structure

```text
app/src/main/java/com/example/news_app/
├── MainActivity.kt
├── model/
│   ├── Fields.kt
│   ├── GuardianResponse.kt
│   ├── NewsItem.kt
│   └── NewsSection.kt
├── network/
│   ├── NewsApiClient.kt
│   └── NewsApiService.kt
├── repository/
│   └── NewsRepository.kt
├── ui/
│   └── NewsAdapter.kt
└── viewmodel/
    ├── NewsUiState.kt
    └── NewsViewModel.kt
```

## How To Run

1. Open the project in Android Studio.
2. Add your Guardian API key in `app/build.gradle.kts`.
3. Wait for Gradle sync to finish.
4. Run the app on an emulator or a physical Android device.

## Architecture

The application follows the MVVM pattern:

- Model: news data classes and API response models
- Repository: receives news from the API and maps JSON data into app models
- ViewModel: stores UI state, selected section, loading status, errors, and cached section data
- View: displays the feed, section filters, loading state, and article cards

## Validation

The project can be checked with:

```text
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

## Author

Samir Sibatullin  
HSE University
