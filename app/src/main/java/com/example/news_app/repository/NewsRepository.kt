package com.example.news_app.repository

import com.example.news_app.model.Fields
import com.example.news_app.model.NewsItem
import com.example.news_app.model.NewsSection
import com.example.news_app.network.NewsApiClient
import com.google.gson.JsonObject
import java.io.IOException
import kotlinx.coroutines.CancellationException

class NewsRepository {
    suspend fun getTopHeadlines(section: NewsSection): Result<List<NewsItem>> {
        return try {
            val response = NewsApiClient.service.searchNews(section = section.apiValue)
            val guardianResponse = response.body()?.getAsJsonObject("response")
            val status = guardianResponse?.getStringOrNull("status")

            if (response.isSuccessful && status == "ok") {
                Result.success(guardianResponse.toNewsItems())
            } else {
                val message = guardianResponse?.getStringOrNull("message")
                    ?: response.errorBody()?.string()
                    ?: "Unable to load Guardian news"
                Result.failure(IllegalStateException(message))
            }
        } catch (error: IOException) {
            Result.failure(IllegalStateException("Network error: ${error.localizedMessage}", error))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
    }
}

private fun JsonObject.toNewsItems(): List<NewsItem> {
    val results = getAsJsonArray("results") ?: return emptyList()

    return results.mapNotNull { element ->
        val item = element.asJsonObject ?: return@mapNotNull null
        val fields = item.getAsJsonObject("fields")

        NewsItem(
            id = item.getStringOrNull("id"),
            webTitle = item.getStringOrNull("webTitle"),
            webUrl = item.getStringOrNull("webUrl"),
            sectionName = item.getStringOrNull("sectionName"),
            webPublicationDate = item.getStringOrNull("webPublicationDate"),
            fields = Fields(
                thumbnail = fields?.getStringOrNull("thumbnail"),
                trailText = fields?.getStringOrNull("trailText")
            )
        )
    }
}

private fun JsonObject.getStringOrNull(name: String): String? {
    val value = get(name) ?: return null
    return if (value.isJsonNull) null else value.asString
}
