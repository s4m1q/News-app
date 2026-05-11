package com.example.news_app.model

data class GuardianResponse(
    val response: GuardianSearchResponse?
)

data class GuardianSearchResponse(
    val status: String?,
    val total: Int?,
    val results: List<NewsItem>?,
    val message: String?
)
