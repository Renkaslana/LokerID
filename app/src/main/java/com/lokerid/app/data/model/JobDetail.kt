package com.lokerid.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Job Detail Response from JobFinder API
 * Endpoint: /api/job?url=...
 * 
 * Provides full job details including company name and complete description
 */
data class JobDetailResponse(
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("data")
    val data: JobDetail? = null,
    
    @SerializedName("message")
    val message: String? = null
)

/**
 * Detailed job information with full description and company name
 */
data class JobDetail(
    @SerializedName("job_title")
    val jobTitle: String = "",
    
    @SerializedName("company")
    val company: String = "",
    
    @SerializedName("location")
    val location: String = "",
    
    @SerializedName("salary_range")
    val salaryRange: String? = null,
    
    @SerializedName("job_type")
    val jobType: String = "",
    
    @SerializedName("posted_date")
    val postedDate: String = "",
    
    @SerializedName("description")
    val description: String = "",
    
    @SerializedName("requirements")
    val requirements: List<String>? = null,
    
    @SerializedName("source_name")
    val sourceName: String = "",
    
    @SerializedName("source_url")
    val sourceUrl: String = ""
)
