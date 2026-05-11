package com.example.news_app.model

data class NewsItem(
    val id: String?,
    val webTitle: String?,
    val webUrl: String?,
    val sectionName: String?,
    val webPublicationDate: String?,
    val fields: Fields?
)
