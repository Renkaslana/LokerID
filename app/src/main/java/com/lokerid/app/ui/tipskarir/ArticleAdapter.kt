package com.lokerid.app.ui.tipskarir

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.lokerid.app.R
import com.lokerid.app.data.model.ArticlePreview
import com.lokerid.app.databinding.ItemArticleBinding

/**
 * Adapter for article feed (Quora-style cards)
 */
class ArticleAdapter(
    private val onArticleClick: (ArticlePreview) -> Unit
) : ListAdapter<ArticlePreview, ArticleAdapter.ArticleViewHolder>(ArticleDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticleViewHolder {
        val binding = ItemArticleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ArticleViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ArticleViewHolder(
        private val binding: ItemArticleBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(article: ArticlePreview) {
            binding.apply {
                // Cover image (16:9 aspect ratio)
                ivCover.load(article.coverImage) {
                    crossfade(true)
                    placeholder(R.drawable.img_placeholder)
                    error(R.drawable.img_placeholder)
                }
                
                // Category chip
                chipCategory.text = article.categoryDisplay
                
                // Title (max 2 lines)
                tvTitle.text = article.title
                
                // Summary (max 3 lines)
                tvSummary.text = article.summary
                
                // Read time
                tvReadTime.text = article.readTime
                
                // Click listener
                root.setOnClickListener {
                    onArticleClick(article)
                }
            }
        }
    }
    
    private class ArticleDiffCallback : DiffUtil.ItemCallback<ArticlePreview>() {
        override fun areItemsTheSame(oldItem: ArticlePreview, newItem: ArticlePreview): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: ArticlePreview, newItem: ArticlePreview): Boolean {
            return oldItem == newItem
        }
    }
}
