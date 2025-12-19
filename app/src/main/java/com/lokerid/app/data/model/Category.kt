package com.lokerid.app.data.model

/**
 * Data class for job categories
 */
data class Category(
    val id: String,
    val name: String,
    val icon: Int,
    var isSelected: Boolean = false
)
