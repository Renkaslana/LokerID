package com.lokerid.app.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Utility class for date formatting
 */
object DateUtils {
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    /**
     * Convert date string to relative time span (e.g., "2 hari lalu")
     * Handles both ISO dates and JobStreet text formats
     */
    fun getRelativeTimeSpan(dateString: String): String {
        return try {
            // Handle JobStreet text formats
            when {
                dateString.contains("Baru saja", ignoreCase = true) ||
                dateString.contains("Just now", ignoreCase = true) -> 
                    "Baru saja"
                    
                dateString.contains("menit", ignoreCase = true) -> {
                    // Extract number from "30 menit yang lalu" or "30 menit lalu"
                    val minutes = dateString.filter { it.isDigit() }.toIntOrNull() ?: 0
                    "$minutes menit lalu"
                }
                
                dateString.contains("jam", ignoreCase = true) ||
                dateString.contains("hour", ignoreCase = true) -> {
                    val hours = dateString.filter { it.isDigit() }.toIntOrNull() ?: 1
                    "$hours jam lalu"
                }
                
                dateString.contains("hari", ignoreCase = true) ||
                dateString.contains("day", ignoreCase = true) -> {
                    val days = dateString.filter { it.isDigit() }.toIntOrNull() ?: 1
                    "$days hari lalu"
                }
                
                dateString.contains("minggu", ignoreCase = true) ||
                dateString.contains("week", ignoreCase = true) -> {
                    val weeks = dateString.filter { it.isDigit() }.toIntOrNull() ?: 1
                    val days = weeks * 7
                    "$days hari lalu"
                }
                
                dateString.contains("bulan", ignoreCase = true) ||
                dateString.contains("month", ignoreCase = true) -> {
                    val months = dateString.filter { it.isDigit() }.toIntOrNull() ?: 1
                    "$months bulan lalu"
                }
                
                // JobStreet "Akan segera berakhir" = job posted more than 30 days ago
                dateString.contains("berakhir", ignoreCase = true) ||
                dateString.contains("expire", ignoreCase = true) -> 
                    "30+ hari lalu"
                
                else -> {
                    // Try to parse as ISO date
                    val date = dateFormat.parse(dateString)
                    val now = Date()
                    
                    if (date != null) {
                        val diffInMillis = now.time - date.time
                        val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                        val diffInHours = TimeUnit.MILLISECONDS.toHours(diffInMillis)
                        val diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis)
                        
                        when {
                            diffInDays > 30 -> {
                                val months = diffInDays / 30
                                "$months bulan lalu"
                            }
                            diffInDays > 0 -> "$diffInDays hari lalu"
                            diffInHours > 0 -> "$diffInHours jam lalu"
                            diffInMinutes > 0 -> "$diffInMinutes menit lalu"
                            else -> "Baru saja"
                        }
                    } else {
                        // If cannot parse, return as-is
                        dateString
                    }
                }
            }
        } catch (e: Exception) {
            dateString
        }
    }
    
    /**
     * Format date string to display format
     */
    fun formatDate(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString)
            val displayFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            date?.let { displayFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }
}
