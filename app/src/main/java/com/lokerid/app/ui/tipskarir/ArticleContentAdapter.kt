package com.lokerid.app.ui.tipskarir

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.lokerid.app.R
import com.lokerid.app.data.model.ContentBlock
import com.lokerid.app.databinding.*

/**
 * Adapter for article content blocks with multiple view types
 */
class ArticleContentAdapter : ListAdapter<ContentBlock, RecyclerView.ViewHolder>(ContentBlockDiffCallback()) {
    
    companion object {
        private const val TYPE_PARAGRAPH = 0
        private const val TYPE_HEADING = 1
        private const val TYPE_BULLET_LIST = 2
        private const val TYPE_IMAGE = 3
        private const val TYPE_HIGHLIGHT = 4
    }
    
    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is ContentBlock.Paragraph -> TYPE_PARAGRAPH
            is ContentBlock.Heading -> TYPE_HEADING
            is ContentBlock.BulletList -> TYPE_BULLET_LIST
            is ContentBlock.Image -> TYPE_IMAGE
            is ContentBlock.Highlight -> TYPE_HIGHLIGHT
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        
        return when (viewType) {
            TYPE_PARAGRAPH -> {
                val binding = ItemContentParagraphBinding.inflate(inflater, parent, false)
                ParagraphViewHolder(binding)
            }
            TYPE_HEADING -> {
                val binding = ItemContentHeadingBinding.inflate(inflater, parent, false)
                HeadingViewHolder(binding)
            }
            TYPE_BULLET_LIST -> {
                val binding = ItemContentBulletListBinding.inflate(inflater, parent, false)
                BulletListViewHolder(binding)
            }
            TYPE_IMAGE -> {
                val binding = ItemContentImageBinding.inflate(inflater, parent, false)
                ImageViewHolder(binding)
            }
            TYPE_HIGHLIGHT -> {
                val binding = ItemContentHighlightBinding.inflate(inflater, parent, false)
                HighlightViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }
    
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val block = getItem(position)) {
            is ContentBlock.Paragraph -> (holder as ParagraphViewHolder).bind(block)
            is ContentBlock.Heading -> (holder as HeadingViewHolder).bind(block)
            is ContentBlock.BulletList -> (holder as BulletListViewHolder).bind(block)
            is ContentBlock.Image -> (holder as ImageViewHolder).bind(block)
            is ContentBlock.Highlight -> (holder as HighlightViewHolder).bind(block)
        }
    }
    
    // ViewHolders
    class ParagraphViewHolder(
        private val binding: ItemContentParagraphBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(block: ContentBlock.Paragraph) {
            binding.tvParagraph.text = block.text
        }
    }
    
    class HeadingViewHolder(
        private val binding: ItemContentHeadingBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(block: ContentBlock.Heading) {
            binding.tvHeading.text = block.text
            
            // Adjust text size based on heading level
            val textSize = when (block.level) {
                1 -> 24f
                2 -> 20f
                3 -> 18f
                else -> 16f
            }
            binding.tvHeading.textSize = textSize
        }
    }
    
    class BulletListViewHolder(
        private val binding: ItemContentBulletListBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(block: ContentBlock.BulletList) {
            val bulletText = block.items.joinToString("\n") { "• $it" }
            binding.tvBulletList.text = bulletText
        }
    }
    
    class ImageViewHolder(
        private val binding: ItemContentImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(block: ContentBlock.Image) {
            binding.ivImage.load(block.url) {
                crossfade(true)
                placeholder(R.drawable.img_placeholder)
            }
            
            binding.tvCaption.text = block.caption ?: ""
            binding.tvCaption.visibility = 
                if (block.caption.isNullOrBlank()) android.view.View.GONE 
                else android.view.View.VISIBLE
        }
    }
    
    class HighlightViewHolder(
        private val binding: ItemContentHighlightBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(block: ContentBlock.Highlight) {
            binding.tvHighlight.text = block.text
        }
    }
    
    private class ContentBlockDiffCallback : DiffUtil.ItemCallback<ContentBlock>() {
        override fun areItemsTheSame(oldItem: ContentBlock, newItem: ContentBlock): Boolean {
            return oldItem == newItem
        }
        
        override fun areContentsTheSame(oldItem: ContentBlock, newItem: ContentBlock): Boolean {
            return oldItem == newItem
        }
    }
}
