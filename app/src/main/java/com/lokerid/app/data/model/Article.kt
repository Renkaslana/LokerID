package com.lokerid.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Article response from API
 */
data class ArticleResponse(
    val status: String,
    val creator: String,
    @SerializedName("statusCode")
    val statusCode: Int,
    @SerializedName("statusMessage")
    val statusMessage: String,
    val message: String,
    val ok: Boolean,
    @SerializedName("updated_at")
    val updatedAt: String,
    val data: ArticleData
)

data class ArticleData(
    val articles: List<ArticlePreview>,
    val metadata: ArticleMetadata
)

data class ArticleMetadata(
    @SerializedName("total_results")
    val totalResults: Int,
    val page: Int,
    val limit: Int,
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("has_next")
    val hasNext: Boolean,
    @SerializedName("has_previous")
    val hasPrevious: Boolean,
    @SerializedName("filters_applied")
    val filtersApplied: FilterApplied?
)

data class FilterApplied(
    val category: String?
)

/**
 * Article preview for list
 */
data class ArticlePreview(
    val id: String,
    val title: String,
    val summary: String,
    val category: String,
    @SerializedName("category_display")
    val categoryDisplay: String,
    @SerializedName("cover_image")
    val coverImage: String,
    @SerializedName("read_time")
    val readTime: String,
    @SerializedName("published_date")
    val publishedDate: String
)

/**
 * Full article detail with content
 */
data class ArticleDetailResponse(
    val status: String,
    val creator: String,
    @SerializedName("statusCode")
    val statusCode: Int,
    @SerializedName("statusMessage")
    val statusMessage: String,
    val message: String,
    val ok: Boolean,
    @SerializedName("updated_at")
    val updatedAt: String,
    val data: ArticleDetail
)

data class ArticleDetail(
    val id: String,
    val title: String?,
    val summary: String?,
    val category: String?,
    @SerializedName("category_display")
    val categoryDisplay: String?,
    @SerializedName("cover_image")
    val coverImage: String?,
    @SerializedName("read_time")
    val readTime: String?,
    @SerializedName("published_date")
    val publishedDate: String?,
    val content: List<ContentBlock>?
)

/**
 * Sealed class for different article content block types
 */
sealed class ContentBlock {
    data class Paragraph(val text: String) : ContentBlock()
    
    data class Heading(val text: String, val level: Int = 2) : ContentBlock()
    
    data class BulletList(val items: List<String>) : ContentBlock()
    
    data class Image(
        val url: String,
        val caption: String?,
        val alt: String?
    ) : ContentBlock()
    
    data class Highlight(val text: String) : ContentBlock()
}

/**
 * Raw content block from API (will be parsed to sealed class)
 */
data class RawContentBlock(
    val type: String,
    val text: String? = null,
    val level: Int? = null,
    val items: List<String>? = null,
    val url: String? = null,
    val caption: String? = null,
    val alt: String? = null
) {
    /**
     * Convert raw block to sealed class
     */
    fun toContentBlock(): ContentBlock? {
        return when (type) {
            "paragraph" -> text?.let { ContentBlock.Paragraph(it) }
            "heading" -> text?.let { ContentBlock.Heading(it, level ?: 2) }
            "bulletList" -> items?.let { ContentBlock.BulletList(it) }
            "image" -> url?.let { ContentBlock.Image(it, caption, alt) }
            "highlight" -> text?.let { ContentBlock.Highlight(it) }
            else -> null
        }
    }
}
