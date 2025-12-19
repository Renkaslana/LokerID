package com.lokerid.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.Resource
import com.lokerid.app.data.repository.JobRepository
import kotlinx.coroutines.Job as CoroutineJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel for Home screen
 * Handles job listing, search, and filtering
 */
class HomeViewModel : ViewModel() {
    
    private val repository = JobRepository()
    
    private val _jobs = MutableLiveData<Resource<List<Job>>>()
    val jobs: LiveData<Resource<List<Job>>> = _jobs
    
    private val _searchQuery = MutableLiveData<String>("")
    val searchQuery: LiveData<String> = _searchQuery
    
    private val _selectedLocation = MutableLiveData<String>("Semua Lokasi")
    val selectedLocation: LiveData<String> = _selectedLocation
    
    private val _selectedCategory = MutableLiveData<String>("Semua")
    val selectedCategory: LiveData<String> = _selectedCategory
    
    private var searchJob: CoroutineJob? = null
    
    val locations: List<String> = repository.getLocations()
    val categories: List<String> = repository.getCategories()
    
    init {
        loadJobs()
    }
    
    /**
     * Load jobs with current filters
     */
    fun loadJobs() {
        viewModelScope.launch {
            _jobs.value = Resource.Loading()
            
            val result = repository.getJobs(
                query = _searchQuery.value?.takeIf { it.isNotBlank() },
                location = _selectedLocation.value?.takeIf { it != "Semua Lokasi" },
                category = _selectedCategory.value?.takeIf { it != "Semua" }
            )
            
            _jobs.value = result
        }
    }
    
    /**
     * Search jobs with debounce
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
     * Set location filter
     */
    fun setLocation(location: String) {
        if (_selectedLocation.value != location) {
            _selectedLocation.value = location
            loadJobs()
        }
    }
    
    /**
     * Set category filter
     */
    fun setCategory(category: String) {
        if (_selectedCategory.value != category) {
            _selectedCategory.value = category
            loadJobs()
        }
    }
    
    /**
     * Refresh jobs list
     */
    fun refresh() {
        loadJobs()
    }
}
