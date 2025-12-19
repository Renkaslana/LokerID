package com.lokerid.app.data.repository

import com.lokerid.app.data.api.MockJobDataSource
import com.lokerid.app.data.api.RetrofitClient
import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Repository for handling job data operations
 * Uses mock data for demo purposes, can be switched to real API
 */
class JobRepository {
    
    private val apiService = RetrofitClient.jobApiService
    private val useMockData = true // Set to false when using real API
    
    /**
     * Get list of jobs with optional filters
     */
    suspend fun getJobs(
        query: String? = null,
        location: String? = null,
        category: String? = null
    ): Resource<List<Job>> = withContext(Dispatchers.IO) {
        try {
            if (useMockData) {
                // Simulate network delay
                delay(1000)
                val jobs = MockJobDataSource.getJobs(query, location, category)
                Resource.Success(jobs)
            } else {
                val response = apiService.getJobs(
                    query = query,
                    location = location,
                    category = category
                )
                if (response.isSuccessful) {
                    response.body()?.let {
                        Resource.Success(it.jobs)
                    } ?: Resource.Error("Data kosong")
                } else {
                    Resource.Error("Gagal memuat data: ${response.message()}")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }
    
    /**
     * Get job detail by ID
     */
    suspend fun getJobDetail(jobId: String): Resource<Job> = withContext(Dispatchers.IO) {
        try {
            if (useMockData) {
                delay(500)
                val job = MockJobDataSource.getJobById(jobId)
                if (job != null) {
                    Resource.Success(job)
                } else {
                    Resource.Error("Lowongan tidak ditemukan")
                }
            } else {
                val response = apiService.getJobDetail(jobId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        Resource.Success(it)
                    } ?: Resource.Error("Data kosong")
                } else {
                    Resource.Error("Gagal memuat detail: ${response.message()}")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }
    
    /**
     * Get available locations
     */
    fun getLocations(): List<String> {
        return MockJobDataSource.getLocations()
    }
    
    /**
     * Get available categories
     */
    fun getCategories(): List<String> {
        return MockJobDataSource.getCategories()
    }
}
