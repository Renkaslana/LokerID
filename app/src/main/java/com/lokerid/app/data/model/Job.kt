package com.lokerid.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data class representing a job listing
 */
data class Job(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("company")
    val company: String,
    
    @SerializedName("location")
    val location: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("job_type")
    val jobType: String? = null,
    
    @SerializedName("posted_date")
    val postedDate: String,
    
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("qualifications")
    val qualifications: List<String>? = null,
    
    @SerializedName("salary_min")
    val salaryMin: Long? = null,
    
    @SerializedName("salary_max")
    val salaryMax: Long? = null,
    
    @SerializedName("salary_range")
    val salaryRange: String? = null,
    
    @SerializedName("benefits")
    val benefits: List<String>? = null,
    
    @SerializedName("source_url")
    val sourceUrl: String
)
