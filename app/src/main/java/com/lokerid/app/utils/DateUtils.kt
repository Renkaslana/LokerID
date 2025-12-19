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
     */
    fun getRelativeTimeSpan(dateString: String): String {
        return try {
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
                dateString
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
