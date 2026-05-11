package com.example.news_app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.news_app.R
import com.example.news_app.model.NewsItem
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class NewsAdapter(
    private val onArticleClick: (NewsItem) -> Unit
) : ListAdapter<NewsItem, NewsAdapter.NewsViewHolder>(ArticleDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_news, parent, false)
        return NewsViewHolder(view, onArticleClick)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class NewsViewHolder(
        itemView: View,
        private val onArticleClick: (NewsItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.newsImageView)
        private val titleText: TextView = itemView.findViewById(R.id.newsTitleText)
        private val sourceText: TextView = itemView.findViewById(R.id.newsSourceText)
        private val dateText: TextView = itemView.findViewById(R.id.newsDateText)
        private val descriptionText: TextView = itemView.findViewById(R.id.newsDescriptionText)

        fun bind(article: NewsItem) {
            titleText.text = article.webTitle.orEmpty()
            sourceText.text = buildSourceText(article.sectionName)
            dateText.text = article.webPublicationDate.formatPublishedDate()
            descriptionText.text = article.fields?.trailText.toPlainText()
            descriptionText.visibility = if (descriptionText.text.isBlank()) View.GONE else View.VISIBLE

            Glide.with(imageView)
                .load(article.fields?.thumbnail)
                .centerCrop()
                .placeholder(R.drawable.news_image_placeholder)
                .error(R.drawable.news_image_placeholder)
                .into(imageView)

            itemView.setOnClickListener { onArticleClick(article) }
        }
    }

    private object ArticleDiffCallback : DiffUtil.ItemCallback<NewsItem>() {
        override fun areItemsTheSame(oldItem: NewsItem, newItem: NewsItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: NewsItem, newItem: NewsItem): Boolean {
            return oldItem == newItem
        }
    }
}

private fun buildSourceText(sectionName: String?): String {
    return if (sectionName.isNullOrBlank()) {
        "The Guardian"
    } else {
        "The Guardian • $sectionName"
    }
}

private fun String?.toPlainText(): String {
    if (this.isNullOrBlank()) return ""
    return HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
}

private fun String?.formatPublishedDate(): String {
    if (this.isNullOrBlank()) return ""

    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val formatter = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
        formatter.format(requireNotNull(parser.parse(this)))
    }.getOrDefault(this)
}
