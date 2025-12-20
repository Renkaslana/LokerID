package com.lokerid.app.data.api

import com.lokerid.app.data.model.JobDetailResponse
import com.lokerid.app.data.model.JobFinderResponse
import com.lokerid.app.data.model.JobSearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * JobStreet API Service (JobFinder API)
 * 
 * Base URL: https://fahren-api.vercel.app/
 * Endpoints:
 * - /api/jobs - List 30 jobs (preview) - OLD STRUCTURE
 * - /api/search - Search & filter jobs - NEW STRUCTURE (Location-First)
 * - /api/job?url=... - Full job detail
 */
interface JobApiService {
    
    /**
     * Get jobs list from JobStreet Indonesia (OLD ENDPOINT)
     * 
     * This endpoint uses the old response structure.
     * Use searchJobs() for better results with location-first strategy.
     */
    @GET("api/jobs")
    suspend fun getJobs(): Response<JobFinderResponse>
    
    /**
     * Search and filter jobs (NEW ENDPOINT - Location-First Strategy)
     * 
     * This endpoint uses the new response structure with:
     * - Location-first search
     * - Dynamic classifications
     * - Better alignment with JobStreet behavior
     * 
     * @param query Search keyword (title, company, description)
     * @param location Location filter (e.g., "Tegal", "Jakarta") - PRIMARY
     * @param category Classification filter (e.g., "Akuntansi", "IT & Teknologi")
     * @param page Page number for pagination (default: 1)
     * 
     * @return JobSearchResponse with query, meta, classifications, and jobs
     * 
     * Examples:
     * - searchJobs(location = "Tegal") → All jobs in Tegal
     * - searchJobs(location = "Tegal", category = "Akuntansi") → Accounting jobs in Tegal
     * - searchJobs(query = "developer", location = "Jakarta") → Developer jobs in Jakarta
     */
    @GET("api/search")
    suspend fun searchJobs(
        @Query("q") query: String? = null,
        @Query("location") location: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1
    ): Response<JobSearchResponse>
    
    /**
     * Get all jobs (Home Screen Endpoint)
     * 
     * This endpoint returns 30 general job listings from JobStreet.
     * Perfect for home screen display.
     * 
     * Features:
     * - Returns real data from JobStreet (not sample)
     * - Includes posted_date and status badge
     * - Dynamic classifications
     * - Can be sorted/filtered on client-side
     * 
     * @param page Page number (default: 1)
     * @return JobSearchResponse with jobs, classifications, and metadata
     */
    @GET("api/jobs/all")
    suspend fun getAllJobs(
        @Query("page") page: Int = 1
    ): Response<JobSearchResponse>
    
    /**
     * Get full job detail by JobStreet URL
     */
    @GET("api/job")
    suspend fun getJobDetail(
        @Query("url") url: String
    ): Response<JobDetailResponse>
    
    /**
     * Get articles list
     * @param category Filter by category (optional)
     * @param page Page number (default: 1)
     * @param limit Items per page (default: 10)
     */
    @GET("api/articles")
    suspend fun getArticles(
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<com.lokerid.app.data.model.ArticleResponse>
    
    /**
     * Get article detail by ID
     * @param id Article ID
     */
    @GET("api/articles/{id}")
    suspend fun getArticleDetail(
        @retrofit2.http.Path("id") id: String
    ): Response<com.lokerid.app.data.model.ArticleDetailResponse>
}
