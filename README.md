# News

News — это Android-приложение с новостями, созданное Самиром Сибатуллиным, студентом HSE University, в качестве итогового проекта по курсу Android Development.

Приложение загружает новости из The Guardian Content API и отображает их в чистой прокручиваемой ленте с изображениями, датами публикации, краткими описаниями и ссылками на полные статьи.

## Возможности

- Новостная лента на основе The Guardian Content API
- Разделы: Technology, Business, Sport, World, Culture
- Pull-to-refresh для выбранного раздела
- Карточки статей с изображением, заголовком, источником, датой и кратким описанием
- Поддержка Chrome Custom Tabs для открытия полных статей
- In-memory caching для уже открытых разделов
- Видимый горизонтальный scrollbar для фильтров разделов
- Видимый вертикальный scrollbar для новостной ленты
- Кастомная иконка запуска и название приложения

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

## Настройка API Token

Настоящий Guardian API token не хранится в публичном репозитории.

Перед запуском приложения откройте этот файл:

```text
app/build.gradle.kts
```

Найдите эту строку:

```kotlin
buildConfigField("String", "GUARDIAN_API_KEY", "\"токен\"")
```

Замените `токен` на свой собственный ключ The Guardian Content API:

```kotlin
buildConfigField("String", "GUARDIAN_API_KEY", "\"YOUR_API_KEY_HERE\"")
```

Не коммитьте настоящий API key в публичный репозиторий.

## API

Приложение использует The Guardian Content API.

Base URL:

```text
https://content.guardianapis.com/
```

Основной endpoint:

```text
/search
```

Параметры запроса:

```text
section=technology | business | sport | world | culture
show-fields=thumbnail,trailText
order-by=newest
page-size=20
```

## Структура проекта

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

## Как запустить

1. Откройте проект в Android Studio.
2. Добавьте свой Guardian API key в `app/build.gradle.kts`.
3. Дождитесь завершения Gradle sync.
4. Запустите приложение на эмуляторе или физическом Android-устройстве.

## Архитектура

Приложение следует паттерну MVVM:

- Model: data classes новостей и модели API response
- Repository: получает новости из API и преобразует JSON data в модели приложения
- ViewModel: хранит UI state, выбранный раздел, loading status, errors и cached section data
- View: отображает ленту, фильтры разделов, loading state и карточки статей

## Проверка

Проект можно проверить с помощью:

```text
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

## Автор

Samir Sibatullin  
HSE University
