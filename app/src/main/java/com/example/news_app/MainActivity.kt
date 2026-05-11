package com.example.news_app

import android.content.ActivityNotFoundException
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.URLUtil
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.browser.customtabs.CustomTabsIntent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.news_app.model.NewsItem
import com.example.news_app.model.NewsSection
import com.example.news_app.ui.NewsAdapter
import com.example.news_app.viewmodel.NewsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: NewsViewModel by viewModels()

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var newsRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyStateText: TextView
    private lateinit var lastUpdatedText: TextView
    private lateinit var adapter: NewsAdapter
    private lateinit var sectionButtons: Map<NewsSection, TextView>
    private var handledRefreshVersion = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupNewsList()
        setupSectionButtons()
        observeNews()
        viewModel.refreshNews()
    }

    private fun setupNewsList() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        newsRecyclerView = findViewById(R.id.newsRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        emptyStateText = findViewById(R.id.emptyStateText)
        lastUpdatedText = findViewById(R.id.lastUpdatedText)

        adapter = NewsAdapter(::openArticle)

        newsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            setHasFixedSize(true)
        }

        swipeRefreshLayout.setColorSchemeResources(R.color.accent_blue)
        swipeRefreshLayout.setOnChildScrollUpCallback { _, _ ->
            newsRecyclerView.canScrollVertically(-1)
        }
        swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshNews()
        }
    }

    private fun setupSectionButtons() {
        sectionButtons = mapOf(
            NewsSection.Technology to findViewById(R.id.technologySectionButton),
            NewsSection.Business to findViewById(R.id.businessSectionButton),
            NewsSection.Sport to findViewById(R.id.sportSectionButton),
            NewsSection.World to findViewById(R.id.worldSectionButton),
            NewsSection.Culture to findViewById(R.id.cultureSectionButton)
        )

        sectionButtons.forEach { (section, button) ->
            button.setOnClickListener {
                handledRefreshVersion = 0
                viewModel.selectSection(section)
            }
        }
    }

    private fun observeNews() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateSectionButtons(state.selectedSection)
                    progressBar.visibility = if (state.isLoading && state.articles.isEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    swipeRefreshLayout.isRefreshing = state.isLoading && state.articles.isNotEmpty()
                    adapter.submitList(state.articles) {
                        if (!state.isLoading && state.refreshVersion > handledRefreshVersion) {
                            handledRefreshVersion = state.refreshVersion
                            newsRecyclerView.scrollToPosition(0)
                        }
                    }
                    showLastUpdatedTime(state.lastUpdatedAtMillis)

                    emptyStateText.visibility = if (!state.isLoading && state.articles.isEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    emptyStateText.text = state.errorMessage ?: getString(R.string.empty_news)

                    state.errorMessage?.let { message ->
                        Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun updateSectionButtons(selectedSection: NewsSection) {
        val selectedTextColor = ContextCompat.getColor(this, R.color.white)
        val unselectedTextColor = ContextCompat.getColor(this, R.color.headline_text)

        sectionButtons.forEach { (section, button) ->
            val isSelected = section == selectedSection
            button.background = ContextCompat.getDrawable(
                this,
                if (isSelected) R.drawable.section_button_selected else R.drawable.section_button_unselected
            )
            button.setTextColor(if (isSelected) selectedTextColor else unselectedTextColor)
            button.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(
                    this,
                    if (isSelected) R.color.accent_blue else R.color.section_unselected_background
                )
            )
        }
    }

    private fun showLastUpdatedTime(updatedAtMillis: Long?) {
        if (updatedAtMillis == null) {
            lastUpdatedText.visibility = View.GONE
            return
        }

        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(updatedAtMillis))
        lastUpdatedText.text = getString(R.string.last_updated, time)
        lastUpdatedText.visibility = View.VISIBLE
    }

    private fun openArticle(article: NewsItem) {
        val url = article.webUrl?.trim()

        if (!url.isValidArticleUrl()) {
            Toast.makeText(this, "This article has an invalid link", Toast.LENGTH_LONG).show()
            return
        }

        try {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
                .launchUrl(this, Uri.parse(url))
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(this, "No browser found to open this article", Toast.LENGTH_LONG).show()
        } catch (error: Exception) {
            Toast.makeText(this, "Unable to open this article", Toast.LENGTH_LONG).show()
        }
    }

    private fun String?.isValidArticleUrl(): Boolean {
        return !isNullOrBlank() &&
            URLUtil.isValidUrl(this) &&
            (startsWith("https://", ignoreCase = true) || startsWith("http://", ignoreCase = true))
    }
}
