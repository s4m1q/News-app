package com.example.news_app.viewmodel

import com.example.news_app.model.NewsItem
import com.example.news_app.model.NewsSection

data class NewsUiState(
    val isLoading: Boolean = false,
    val articles: List<NewsItem> = emptyList(),
    val selectedSection: NewsSection = NewsSection.Technology,
    val lastUpdatedAtMillis: Long? = null,
    val refreshVersion: Int = 0,
    val errorMessage: String? = null
)
