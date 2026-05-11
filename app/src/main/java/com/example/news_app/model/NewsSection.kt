package com.example.news_app.model

enum class NewsSection(
    val apiValue: String,
    val displayName: String
) {
    Technology("technology", "Technology"),
    Business("business", "Business"),
    Sport("sport", "Sport"),
    World("world", "World"),
    Culture("culture", "Culture")
}
