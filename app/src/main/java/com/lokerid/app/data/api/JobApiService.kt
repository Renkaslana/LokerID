package com.lokerid.app.data.api

import com.lokerid.app.data.model.JobDetailResponse
import com.lokerid.app.data.model.JobFinderResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * JobStreet API Service (JobFinder API)
 * 
 * Base URL: https://jobfinder-api.vercel.app/
 * Endpoints:
 * - /api/jobs - List 30 jobs (preview)
 * - /api/job?url=... - Full job detail
 */
interface JobApiService {
    
    /**
     * Get jobs list from JobStreet Indonesia
     */
    @GET("api/jobs")
    suspend fun getJobs(): Response<JobFinderResponse>
    
    /**
     * Get full job detail by JobStreet URL
     */
    @GET("api/job")
    suspend fun getJobDetail(
        @Query("url") url: String
    ): Response<JobDetailResponse>
}
