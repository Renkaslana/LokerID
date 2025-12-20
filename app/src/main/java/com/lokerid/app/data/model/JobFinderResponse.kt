package com.lokerid.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * JobStreet API Response
 * Endpoint: https://jobfinder-api.vercel.app/api/jobs
 * 
 * Response dari REST API Job Finder yang scrape JobStreet Indonesia
 */
data class JobFinderResponse(
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("data")
    val data: JobFinderData? = null
)

data class JobFinderData(
    @SerializedName("jobs")
    val jobs: List<JobPreview>? = null,
    
    @SerializedName("metadata")
    val metadata: JobMetadata? = null
)

data class JobMetadata(
    @SerializedName("total")
    val total: Int? = null,
    
    @SerializedName("scraping_method")
    val scrapingMethod: String? = null,
    
    @SerializedName("cache_duration")
    val cacheDuration: String? = null
)

/**
 * Job Preview from list API
 */
data class JobPreview(
    @SerializedName("job_title")
    val title: String = "",
    
    @SerializedName("company")
    val company: String = "",
    
    @SerializedName("location")
    val location: String = "",
    
    @SerializedName("posted_date")
    val posted: String = "",
    
    @SerializedName("description")
    val description: String = "",
    
    @SerializedName("salary_range")
    val salaryRange: String? = null,
    
    @SerializedName("benefits")
    val benefits: List<String>? = null,
    
    @SerializedName("source_name")
    val sourceName: String = "",
    
    @SerializedName("source_url")
    val url: String = ""
) {
    /**
     * Convert to Job model for UI compatibility
     */
    fun toJob(): Job {
        // Generate ID from URL
        val id = url.substringAfterLast("/").substringBefore("?")
        
        return Job(
            id = id,
            title = title,
            company = if (company.isNotBlank() && company != "N/A" && company != "Perusahaan Rahasia") company else "Perusahaan",
            location = location.ifBlank { "Indonesia" },
            category = "Umum", // JobStreet doesn't provide category in preview
            jobType = "Full Time", // Default
            postedDate = posted,
            description = description,
            qualifications = null, // Not available in preview
            salaryMin = null, // Parse from salaryRange if needed
            salaryMax = null, // Parse from salaryRange if needed
            salaryRange = salaryRange,
            benefits = benefits,
            sourceUrl = url
        )
    }
}
