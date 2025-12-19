package com.lokerid.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * API Response wrapper for job listings
 */
data class JobResponse(
    @SerializedName("jobs")
    val jobs: List<Job>,
    
    @SerializedName("total")
    val total: Int? = null,
    
    @SerializedName("page")
    val page: Int? = null,
    
    @SerializedName("per_page")
    val perPage: Int? = null
)
