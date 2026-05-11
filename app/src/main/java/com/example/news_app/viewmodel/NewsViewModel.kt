package com.example.news_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.news_app.model.NewsSection
import com.example.news_app.repository.NewsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewsViewModel(
    private val repository: NewsRepository = NewsRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewsUiState())
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()
    private val cachedArticles = mutableMapOf<NewsSection, List<com.example.news_app.model.NewsItem>>()
    private val cachedUpdatedAt = mutableMapOf<NewsSection, Long>()
    private var loadingJob: Job? = null

    fun refreshNews() {
        loadSection(_uiState.value.selectedSection, preferCache = false)
    }

    fun selectSection(section: NewsSection) {
        if (_uiState.value.selectedSection == section) return

        val cached = cachedArticles[section].orEmpty()
        _uiState.update {
            it.copy(
                selectedSection = section,
                articles = cached,
                lastUpdatedAtMillis = cachedUpdatedAt[section],
                errorMessage = null,
                isLoading = cached.isEmpty()
            )
        }
        loadSection(section, preferCache = true)
    }

    private fun loadSection(section: NewsSection, preferCache: Boolean) {
        if (preferCache && cachedArticles.containsKey(section)) {
            return
        }

        loadingJob?.cancel()

        loadingJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedSection = section,
                    isLoading = true,
                    errorMessage = null
                )
            }

            repository.getTopHeadlines(section)
                .onSuccess { articles ->
                    val filteredArticles = articles.filter { article ->
                        !article.webTitle.isNullOrBlank() && !article.webUrl.isNullOrBlank()
                    }
                    val updatedAt = System.currentTimeMillis()
                    cachedArticles[section] = filteredArticles
                    cachedUpdatedAt[section] = updatedAt

                    _uiState.update {
                        if (it.selectedSection != section) return@update it

                        it.copy(
                            isLoading = false,
                            articles = filteredArticles,
                            lastUpdatedAtMillis = updatedAt,
                            refreshVersion = it.refreshVersion + 1,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    if (error is CancellationException) return@onFailure

                    _uiState.update {
                        if (it.selectedSection != section) return@update it

                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Something went wrong"
                        )
                    }
                }
        }
    }

    fun errorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
