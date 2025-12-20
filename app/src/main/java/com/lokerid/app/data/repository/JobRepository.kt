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
     * Get jobs dari JobFinder API (JobStreet scraper)
     */
    suspend fun getJobs(
        query: String? = null,
        location: String? = null,
        category: String? = null
    ): Resource<List<Job>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "=== JobFinder API Call ===")
            Log.d(TAG, "Fetching jobs from JobStreet Indonesia...")
            
            val response = apiService.getJobs()
            
            if (response.isSuccessful) {
                var jobs = response.body()?.data?.jobs?.map { it.toJob() } ?: emptyList()
                Log.d(TAG, "API Success - Found ${jobs.size} jobs")
                
                // Filter lokal jika ada query
                if (!query.isNullOrBlank()) {
                    jobs = jobs.filter { job ->
                        job.title.contains(query, ignoreCase = true) ||
                        job.company.contains(query, ignoreCase = true) ||
                        job.description.contains(query, ignoreCase = true)
                    }
                    Log.d(TAG, "Filtered by query '$query': ${jobs.size} jobs")
                }
                
                // Filter lokal by location
                if (!location.isNullOrBlank() && location != "Semua Lokasi") {
                    jobs = jobs.filter { job ->
                        job.location.contains(location, ignoreCase = true)
                    }
                    Log.d(TAG, "Filtered by location '$location': ${jobs.size} jobs")
                }
                
                // Filter lokal by category
                if (!category.isNullOrBlank() && category != "Semua") {
                    jobs = jobs.filter { job ->
                        job.category.contains(category, ignoreCase = true)
                    }
                    Log.d(TAG, "Filtered by category '$category': ${jobs.size} jobs")
                }
                
                // Log sample
                jobs.firstOrNull()?.let { job ->
                    Log.d(TAG, "Sample job:")
                    Log.d(TAG, "  - Title: ${job.title}")
                    Log.d(TAG, "  - Company: ${job.company}")
                    Log.d(TAG, "  - Location: ${job.location}")
                }
                
                Resource.Success(jobs)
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
     */
    fun getLocations(): List<String> {
        return listOf(
            "Semua Lokasi",
            "Jakarta",
            "Bandung",
            "Surabaya",
            "Yogyakarta",
            "Semarang",
            "Medan",
            "Makassar",
            "Bali"
        )
    }
    
    /**
     * Get categories untuk filter UI
     */
    fun getCategories(): List<String> {
        return listOf(
            "Semua",
            "IT",
            "Design",
            "Marketing",
            "Finance",
            "Customer Service",
            "HR",
            "Sales"
        )
    }
}
