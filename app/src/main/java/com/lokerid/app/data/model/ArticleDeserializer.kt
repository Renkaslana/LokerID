package com.lokerid.app.data.model

import com.google.gson.*
import java.lang.reflect.Type

/**
 * Custom deserializer for ArticleDetail to properly parse content blocks
 */
class ArticleDetailDeserializer : JsonDeserializer<ArticleDetail> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): ArticleDetail {
        val jsonObject = json.asJsonObject
        
        val id = jsonObject.get("id").asString
        val title = jsonObject.get("title").asString
        val summary = jsonObject.get("summary").asString
        val category = jsonObject.get("category").asString
        val categoryDisplay = jsonObject.get("category_display").asString
        val coverImage = jsonObject.get("cover_image").asString
        val readTime = jsonObject.get("read_time").asString
        val publishedDate = jsonObject.get("published_date").asString
        
        // Parse content array
        val contentArray = jsonObject.getAsJsonArray("content")
        val contentBlocks = mutableListOf<ContentBlock>()
        
        contentArray.forEach { element ->
            val blockObject = element.asJsonObject
            val type = blockObject.get("type").asString
            
            val block = when (type) {
                "paragraph" -> {
                    val text = blockObject.get("text").asString
                    ContentBlock.Paragraph(text)
                }
                "heading" -> {
                    val text = blockObject.get("text").asString
                    val level = blockObject.get("level")?.asInt ?: 2
                    ContentBlock.Heading(text, level)
                }
                "bulletList" -> {
                    val items = blockObject.getAsJsonArray("items")
                        .map { it.asString }
                    ContentBlock.BulletList(items)
                }
                "image" -> {
                    val url = blockObject.get("url").asString
                    val caption = blockObject.get("caption")?.asString
                    val alt = blockObject.get("alt")?.asString
                    ContentBlock.Image(url, caption, alt)
                }
                "highlight" -> {
                    val text = blockObject.get("text").asString
                    ContentBlock.Highlight(text)
                }
                else -> null
            }
            
            block?.let { contentBlocks.add(it) }
        }
        
        return ArticleDetail(
            id = id,
            title = title,
            summary = summary,
            category = category,
            categoryDisplay = categoryDisplay,
            coverImage = coverImage,
            readTime = readTime,
            publishedDate = publishedDate,
            content = contentBlocks
        )
    }
}
