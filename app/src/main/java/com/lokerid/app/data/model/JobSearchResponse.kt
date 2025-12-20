package com.lokerid.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Job Search Response (Location-First Strategy)
 * 
 * NEW API Structure from /api/search endpoint
 * Base URL: https://fahren-api.vercel.app/
 * 
 * This response structure is used for the new location-first search strategy
 * which returns dynamic classifications based on actual search results.
 * 
 * Example:
 * GET /api/search?location=Tegal
 * GET /api/search?location=Tegal&category=Akuntansi
 * GET /api/search?q=developer&location=Jakarta
 */
data class JobSearchResponse(
    @SerializedName("query")
    val query: SearchQuery,
    
    @SerializedName("meta")
    val meta: SearchMeta,
    
    @SerializedName("classifications")
    val classifications: List<Classification>,
    
    @SerializedName("jobs")
    val jobs: List<JobSearchResult>
)

/**
 * Search query parameters that were used
 */
data class SearchQuery(
    @SerializedName("q")
    val keyword: String? = null,
    
    @SerializedName("location")
    val location: String? = null,
    
    @SerializedName("category")
    val category: String? = null,
    
    @SerializedName("page")
    val page: Int = 1
)

/**
 * Search metadata
 */
data class SearchMeta(
    @SerializedName("totalJobs")
    val totalJobs: Int,
    
    @SerializedName("source")
    val source: String,
    
    @SerializedName("scrapedAt")
    val scrapedAt: String
)

/**
 * Job classification with count
 * 
 * This represents dynamic categories extracted from search results.
 * Used for displaying filter chips with job counts.
 * 
 * Examples:
 * - "IT & Teknologi" (10 jobs)
 * - "Akuntansi" (5 jobs)
 * - "Penjualan" (3 jobs)
 */
data class Classification(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("count")
    val count: Int
)

/**
 * Job result from search endpoint
 * 
 * This is the simplified job object returned by /api/search.
 * Contains essential job information for list display.
 */
data class JobSearchResult(
    @SerializedName("title")
    val title: String? = null,
    
    @SerializedName("company")
    val company: String? = null,
    
    @SerializedName("location")
    val location: String? = null,
    
    @SerializedName("category")
    val category: String? = null,
    
    @SerializedName("salary")
    val salary: String? = null,
    
    @SerializedName("postedAgo")
    val postedAgo: String? = null,
    
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("detailUrl")
    val detailUrl: String? = null,
    
    @SerializedName("description")
    val description: String? = null
) {
    /**
     * Convert to Job model for UI compatibility
     */
    fun toJob(): Job {
        // Generate ID from URL with null-safe handling
        val id = try {
            detailUrl?.substringAfterLast("/")?.substringBefore("?") 
                ?: "job-${System.currentTimeMillis()}"
        } catch (e: Exception) {
            "job-${System.currentTimeMillis()}"
        }
        
        return Job(
            id = id,
            title = title ?: "Lowongan Kerja",
            company = if (!company.isNullOrBlank() && company != "N/A" && company != "Perusahaan Rahasia") 
                company else "Perusahaan",
            location = location?.ifBlank { "Indonesia" } ?: "Indonesia",
            category = category ?: "Umum",
            jobType = extractJobType(description),
            postedDate = postedAgo ?: "Baru saja",
            status = status,
            description = description ?: "Lihat detail untuk informasi lengkap",
            qualifications = null, // Available in detail endpoint
            salaryMin = extractSalaryMin(salary),
            salaryMax = extractSalaryMax(salary),
            salaryRange = salary,
            benefits = null, // Available in detail endpoint
            sourceUrl = detailUrl
        )
    }
    
    /**
     * Extract job type from description
     */
    private fun extractJobType(desc: String?): String {
        if (desc == null) return "Full Time"
        
        return when {
            desc.contains("kontrak", ignoreCase = true) -> "Contract"
            desc.contains("paruh waktu", ignoreCase = true) -> "Part Time"
            desc.contains("magang", ignoreCase = true) -> "Internship"
            desc.contains("freelance", ignoreCase = true) -> "Freelance"
            else -> "Full Time"
        }
    }
    
    /**
     * Extract minimum salary from salary range
     * Format: "Rp 5.000.000 - Rp 8.000.000"
     */
    private fun extractSalaryMin(salaryRange: String?): Long? {
        if (salaryRange.isNullOrBlank()) return null
        
        return try {
            val numbers = salaryRange
                .replace("Rp", "")
                .replace(".", "")
                .replace(",", "")
                .trim()
                .split("-")
                .firstOrNull()
                ?.trim()
                ?.toLongOrNull()
            
            numbers
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Extract maximum salary from salary range
     */
    private fun extractSalaryMax(salaryRange: String?): Long? {
        if (salaryRange.isNullOrBlank()) return null
        
        return try {
            val numbers = salaryRange
                .replace("Rp", "")
                .replace(".", "")
                .replace(",", "")
                .trim()
                .split("-")
                .getOrNull(1)
                ?.trim()
                ?.toLongOrNull()
            
            numbers
        } catch (e: Exception) {
            null
        }
    }
}
