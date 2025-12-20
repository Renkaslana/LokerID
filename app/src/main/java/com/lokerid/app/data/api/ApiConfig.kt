package com.lokerid.app.data.api

/**
 * Konfigurasi JobFinder API untuk LokerID
 * 
 * API: https://jobfinder-api.vercel.app/
 */
object ApiConfig {
    
    // Default country untuk display
    const val DEFAULT_COUNTRY = "id"
    
    /**
     * Negara yang didukung
     * Note: Saat ini API hanya support JobStreet Indonesia
     */
    val SUPPORTED_COUNTRIES = listOf(
        "id" to "í·®í·© Indonesia"
    )
    
    /**
     * Get country name by code
     */
    fun getCountryName(code: String): String {
        return SUPPORTED_COUNTRIES.find { it.first == code }?.second ?: "í·®í·© Indonesia"
    }
}
