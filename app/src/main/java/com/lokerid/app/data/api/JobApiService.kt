package com.lokerid.app.data.api

import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.JobResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API Service interface for job listings
 */
interface JobApiService {
    
    @GET("jobs")
    suspend fun getJobs(
        @Query("query") query: String? = null,
        @Query("location") location: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<JobResponse>
    
    @GET("jobs/{id}")
    suspend fun getJobDetail(
        @Path("id") jobId: String
    ): Response<Job>
    
    @GET("jobs/categories")
    suspend fun getCategories(): Response<List<String>>
    
    @GET("jobs/locations")
    suspend fun getLocations(): Response<List<String>>
}
