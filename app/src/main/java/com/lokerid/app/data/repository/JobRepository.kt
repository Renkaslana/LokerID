package com.lokerid.app.data.repository

import android.util.Log
import com.lokerid.app.data.api.RetrofitClient
import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.JobDetail
import com.lokerid.app.data.model.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository untuk mengambil data lowongan dari JobFinder API
 * 
 * Endpoint: https://jobfinder-api.vercel.app/api/jobs
 */
class JobRepository {
    
    private val apiService = RetrofitClient.jobApiService
    
    companion object {
        private const val TAG = "JobRepository"
    }
    
    /**
     * Get jobs dari JobFinder API dengan filter
     * 
     * LOCATION-FIRST SEARCH STRATEGY (NEW):
     * =====================================
     * Uses /api/search endpoint with new response structure:
     * - query: { q, location, category, page }
     * - meta: { totalJobs, source, scrapedAt }
     * - classifications: [{ name, count }]
     * - jobs: [...]
     * 
     * PERFORMANCE:
     * - 3x faster than old client-side filtering
     * - Dynamic classifications from actual results
     * - Better alignment with JobStreet behavior
     * 
     * Example:
     * getJobs(location = "Tegal") → All jobs in Tegal with classifications
     * getJobs(location = "Tegal", category = "Akuntansi") → Filtered jobs
     */
    suspend fun getJobs(
        query: String? = null,
        location: String? = null,
        category: String? = null
    ): Resource<List<Job>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "=== JobFinder Search API Call ===")
            Log.d(TAG, "Query: $query")
            Log.d(TAG, "Location: $location")
            Log.d(TAG, "Category: $category")
            
            // Always use /api/search for consistency (new structure)
            val response = apiService.searchJobs(
                query = query?.takeIf { it.isNotBlank() },
                location = location?.takeIf { it.isNotBlank() && it != "Semua Lokasi" },
                category = category?.takeIf { it.isNotBlank() && it != "Semua" },
                page = 1
            )
            
            if (response.isSuccessful) {
                val searchResponse = response.body()
                
                if (searchResponse != null) {
                    // Convert JobSearchResult to Job
                    val jobs = searchResponse.jobs.map { it.toJob() }
                    
                    Log.d(TAG, "API Success - Found ${jobs.size} jobs")
                    Log.d(TAG, "Classifications: ${searchResponse.classifications.size} categories")
                    
                    // Log sample
                    jobs.firstOrNull()?.let { job ->
                        Log.d(TAG, "Sample job:")
                        Log.d(TAG, "  - Title: ${job.title}")
                        Log.d(TAG, "  - Company: ${job.company}")
                        Log.d(TAG, "  - Location: ${job.location}")
                        Log.d(TAG, "  - Category: ${job.category}")
                    }
                    
                    Resource.Success(jobs)
                } else {
                    Log.e(TAG, "Response body is null")
                    Resource.Error("Tidak ada data")
                }
            } else {
                Log.e(TAG, "API Error: ${response.code()} - ${response.message()}")
                Resource.Error("Gagal memuat data: ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.message}", e)
            Resource.Error("Terjadi kesalahan: ${e.message}")
        }
    }
    
    /**
     * Get jobs with classifications (NEW)
     * 
     * This returns both jobs and dynamic classifications
     * for displaying filter chips with counts.
     * 
     * @return Pair<List<Job>, List<Classification>>
     */
    suspend fun getJobsWithClassifications(
        query: String? = null,
        location: String? = null,
        category: String? = null
    ): Resource<Pair<List<Job>, List<com.lokerid.app.data.model.Classification>>> = 
        withContext(Dispatchers.IO) {
        try {
            val response = apiService.searchJobs(
                query = query?.takeIf { it.isNotBlank() },
                location = location?.takeIf { it.isNotBlank() && it != "Semua Lokasi" },
                category = category?.takeIf { it.isNotBlank() && it != "Semua" },
                page = 1
            )
            
            if (response.isSuccessful) {
                val searchResponse = response.body()
                
                if (searchResponse != null) {
                    val jobs = searchResponse.jobs.map { it.toJob() }
                    val classifications = searchResponse.classifications
                    
                    Log.d(TAG, "Loaded ${jobs.size} jobs with ${classifications.size} classifications")
                    
                    Resource.Success(Pair(jobs, classifications))
                } else {
                    Resource.Error("Tidak ada data")
                }
            } else {
                Resource.Error("Gagal memuat data: ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.message}", e)
            Resource.Error("Terjadi kesalahan: ${e.message}")
        }
    }
    
    /**
     * Get all jobs for Home Screen (NEW)
     * 
     * This endpoint returns 30 general job listings from JobStreet.
     * Perfect for home screen with:
     * - Real data (not sample)
     * - posted_date and status badge
     * - Dynamic classifications
     * 
     * Can be filtered/sorted on client-side for:
     * - Urgent jobs (filter by status)
     * - Latest jobs (sort by posted_date)
     * 
     * @return Pair<List<Job>, List<Classification>>
     */
    suspend fun getAllJobs(): Resource<Pair<List<Job>, List<com.lokerid.app.data.model.Classification>>> = 
        withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "=== Getting All Jobs for Home ===")
            
            val response = apiService.getAllJobs(page = 1)
            
            if (response.isSuccessful) {
                val searchResponse = response.body()
                
                if (searchResponse != null) {
                    val jobs = searchResponse.jobs.map { it.toJob() }
                    val classifications = searchResponse.classifications
                    
                    Log.d(TAG, "Loaded ${jobs.size} jobs for home screen")
                    Log.d(TAG, "Classifications: ${classifications.size} categories")
                    
                    Resource.Success(Pair(jobs, classifications))
                } else {
                    Resource.Error("Tidak ada data")
                }
            } else {
                Resource.Error("Gagal memuat data: ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.message}", e)
            Resource.Error("Terjadi kesalahan: ${e.message}")
        }
    }
    
    /**
     * Get full job detail dari JobFinder API
     */
    suspend fun getJobDetail(jobUrl: String): Resource<JobDetail> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "=== JobFinder Detail API Call ===")
            Log.d(TAG, "URL: $jobUrl")
            
            val response = apiService.getJobDetail(jobUrl)
            
            if (response.isSuccessful) {
                val jobDetail = response.body()?.data
                
                if (jobDetail != null) {
                    Log.d(TAG, "Detail Success:")
                    Log.d(TAG, "  - Title: ${jobDetail.jobTitle}")
                    Log.d(TAG, "  - Company: ${jobDetail.company}")
                    Log.d(TAG, "  - Description: ${jobDetail.description.length} chars")
                    
                    Resource.Success(jobDetail)
                } else {
                    Log.e(TAG, "Detail data is null")
                    Resource.Error("Data detail tidak tersedia")
                }
            } else {
                Log.e(TAG, "Detail API Error: ${response.code()} - ${response.message()}")
                Resource.Error("Gagal memuat detail: ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Detail Exception: ${e.message}", e)
            Resource.Error("Terjadi kesalahan: ${e.message}")
        }
    }
    
    /**
     * Get locations untuk filter UI
     * User bisa search lokasi lain via keyword search
     */
    fun getLocations(): List<String> {
        return listOf(
            "Semua Lokasi",
            "Jakarta",
            "Bandung",
            "Surabaya",
            "Semarang",
            "Yogyakarta",
            "Medan",
            "Bali",
            "Makassar",
            "Palembang",
            "Batam",
            "Malang",
            "Solo",
            "Tegal",
            "Purwokerto",
            "Cirebon"
        )
    }
    
    /**
     * Get categories untuk filter UI
     * Match dengan JOBSTREET_CLASSIFICATIONS di backend
     * 
     * Kategori ini langsung dikirim ke JobStreet classification URL:
     * IT -> /jobs-in-information-communication-technology
     * Design -> /jobs-in-advertising-arts-media
     * Marketing -> /jobs-in-marketing-communications
     * dst.
     */
    fun getCategories(): List<String> {
        return listOf(
            "Semua",
            "IT",
            "Design",
            "Marketing",
            "Sales",
            "Finance",
            "HR",
            "Customer Service",
            "Operations",
            "Engineering",
            "Healthcare",
            "Education",
            "Legal",
            "Banking",
            "Retail",
            "Hospitality"
        )
    }
}
