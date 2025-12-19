package com.lokerid.app.utils

import java.text.NumberFormat
import java.util.*

/**
 * Utility class for currency formatting
 */
object CurrencyUtils {
    
    private val indonesianFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    
    /**
     * Format salary range to Indonesian Rupiah format
     */
    fun formatSalaryRange(min: Long?, max: Long?): String? {
        if (min == null && max == null) return null
        
        val formattedMin = min?.let { formatRupiah(it) }
        val formattedMax = max?.let { formatRupiah(it) }
        
        return when {
            formattedMin != null && formattedMax != null -> "$formattedMin - $formattedMax"
            formattedMin != null -> "Mulai dari $formattedMin"
            formattedMax != null -> "Hingga $formattedMax"
            else -> null
        }
    }
    
    /**
     * Format number to Indonesian Rupiah format
     */
    fun formatRupiah(amount: Long): String {
        return indonesianFormat.format(amount).replace("Rp", "Rp ").replace(",00", "")
    }
}
