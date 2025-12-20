package com.lokerid.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokerid.app.data.model.Classification
import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.Resource
import com.lokerid.app.data.repository.JobRepository
import kotlinx.coroutines.Job as CoroutineJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel for Home screen
 * Displays:
 * - Urgent jobs section (jobs with status badge)
 * - All jobs section (sorted by posted_date)
 */
class HomeViewModel : ViewModel() {
    
    private val repository = JobRepository()
    
    // All jobs data
    private val _jobs = MutableLiveData<Resource<List<Job>>>()
    val jobs: LiveData<Resource<List<Job>>> = _jobs
    
    // Urgent jobs (filtered from all jobs)
    private val _urgentJobs = MutableLiveData<List<Job>>()
    val urgentJobs: LiveData<List<Job>> = _urgentJobs
    
    // Classifications for category chips
    private val _classifications = MutableLiveData<List<Classification>>()
    val classifications: LiveData<List<Classification>> = _classifications
    
    private val _searchQuery = MutableLiveData<String>("")
    val searchQuery: LiveData<String> = _searchQuery
    
    private val _selectedLocation = MutableLiveData<String>("Semua Lokasi")
    val selectedLocation: LiveData<String> = _selectedLocation
    
    private val _selectedCategory = MutableLiveData<String?>(null)
    val selectedCategory: LiveData<String?> = _selectedCategory
    
    private var searchJob: CoroutineJob? = null
    
    val locations: List<String> = repository.getLocations()
    
    init {
        // Auto-load home data
        loadHomeData()
    }
    
    /**
     * Load home data (all jobs from /api/jobs/all)
     * Then filter and sort for home sections
     */
    fun loadHomeData() {
        viewModelScope.launch {
            _jobs.value = Resource.Loading()
            
            android.util.Log.d("HomeViewModel", "=== Loading Home Data ===")
            
            val result = repository.getAllJobs()
            
            when (result) {
                is Resource.Success -> {
                    val (allJobs, classifications) = result.data!!
                    
                    // Filter urgent jobs (posted within 7 days or has urgent status)
                    val urgent = allJobs.filter { job ->
                        val daysAgo = parsePostedDate(job.postedDate)
                        daysAgo <= 7 || (!job.status.isNullOrBlank() && (
                            job.status.contains("segera", ignoreCase = true) ||
                            job.status.contains("berakhir", ignoreCase = true)
                        ))
                    }
                    
                    // Sort all jobs by posted date (newest first)
                    val sorted = allJobs.sortedBy { parsePostedDate(it.postedDate) }
                    
                    _urgentJobs.value = urgent
                    _jobs.value = Resource.Success(sorted)
                    _classifications.value = classifications
                    
                    android.util.Log.d("HomeViewModel", "Loaded ${sorted.size} jobs")
                    android.util.Log.d("HomeViewModel", "Found ${urgent.size} urgent jobs")
                    android.util.Log.d("HomeViewModel", "Got ${classifications.size} classifications")
                }
                is Resource.Error -> {
                    _jobs.value = Resource.Error(result.message ?: "Unknown error")
                    _urgentJobs.value = emptyList()
                    _classifications.value = emptyList()
                }
                is Resource.Loading -> {
                    // Already set above
                }
            }
        }
    }
    
    /**
     * Load jobs with filters (for advanced search)
     */
    fun loadJobs() {
        viewModelScope.launch {
            _jobs.value = Resource.Loading()
            
            val query = _searchQuery.value?.takeIf { it.isNotBlank() }
            val location = _selectedLocation.value?.takeIf { it != "Semua Lokasi" }
            val category = _selectedCategory.value // null means "Semua"
            
            android.util.Log.d("HomeViewModel", "=== SEARCH DEBUG ===")
            android.util.Log.d("HomeViewModel", "Query: $query")
            android.util.Log.d("HomeViewModel", "Location: $location")
            android.util.Log.d("HomeViewModel", "Category: $category")
            
            // Use new method that returns both jobs and classifications
            val result = repository.getJobsWithClassifications(
                query = query,
                location = location,
                category = category
            )
            
            when (result) {
                is Resource.Success -> {
                    val (jobs, classifications) = result.data!!
                    _jobs.value = Resource.Success(jobs)
                    _classifications.value = classifications
                    
                    android.util.Log.d("HomeViewModel", "Loaded ${jobs.size} jobs")
                    android.util.Log.d("HomeViewModel", "Got ${classifications.size} classifications")
                }
                is Resource.Error -> {
                    _jobs.value = Resource.Error(result.message ?: "Unknown error")
                    _classifications.value = emptyList()
                }
                is Resource.Loading -> {
                    // Already set above
                }
            }
        }
    }
    
    /**
     * Parse posted date string to integer for sorting
     * "Baru saja" -> 0
     * "2 hari yang lalu" -> 2
     * "3 minggu yang lalu" -> 21
     * "1 bulan yang lalu" -> 30
     */
    private fun parsePostedDate(dateStr: String): Int {
        return when {
            dateStr.contains("Baru", ignoreCase = true) -> 0
            dateStr.contains("Hari ini", ignoreCase = true) -> 0
            dateStr.contains("Kemarin", ignoreCase = true) -> 1
            
            dateStr.contains("hari", ignoreCase = true) -> {
                // Extract number from "24 hari yang lalu"
                val number = dateStr.replace(Regex("[^0-9]"), "")
                number.toIntOrNull() ?: 999
            }
            
            dateStr.contains("minggu", ignoreCase = true) -> {
                val number = dateStr.replace(Regex("[^0-9]"), "")
                val weeks = number.toIntOrNull() ?: 1
                weeks * 7
            }
            
            dateStr.contains("bulan", ignoreCase = true) -> {
                val number = dateStr.replace(Regex("[^0-9]"), "")
                val months = number.toIntOrNull() ?: 1
                months * 30
            }
            
            else -> 999 // Unknown format, put at end
        }
    }
    
    /**
     * Search jobs with debounce (for typing)
     */
    fun searchJobs(query: String) {
        _searchQuery.value = query
        
        // Cancel previous search job
        searchJob?.cancel()
        
        // Debounce search
        searchJob = viewModelScope.launch {
            delay(500) // 500ms debounce
            loadJobs()
        }
    }
    
    /**
     * Search jobs immediately (for button click)
     */
    fun searchJobsImmediate(query: String) {
        _searchQuery.value = query
        
        // Cancel previous debounce
        searchJob?.cancel()
        
        // Search immediately without debounce
        loadJobs()
    }
    
    /**
     * Set location filter
     */
    fun setLocation(location: String) {
        if (_selectedLocation.value != location) {
            _selectedLocation.value = location
            loadJobs()
        }
    }
    
    /**
     * Set category filter (null = "Semua")
     */
    fun setCategory(category: String?) {
        if (_selectedCategory.value != category) {
            _selectedCategory.value = category
            loadJobs()
        }
    }
    
    /**
     * Refresh home data
     */
    fun refresh() {
        loadHomeData()
    }
}
