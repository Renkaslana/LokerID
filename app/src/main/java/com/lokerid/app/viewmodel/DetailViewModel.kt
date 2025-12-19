package com.lokerid.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.Resource
import com.lokerid.app.data.repository.JobRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Detail screen
 * Handles loading job detail
 */
class DetailViewModel : ViewModel() {
    
    private val repository = JobRepository()
    
    private val _job = MutableLiveData<Resource<Job>>()
    val job: LiveData<Resource<Job>> = _job
    
    private var currentJobId: String? = null
    
    /**
     * Load job detail by ID
     */
    fun loadJobDetail(jobId: String) {
        if (currentJobId == jobId && _job.value is Resource.Success) {
            return // Already loaded
        }
        
        currentJobId = jobId
        
        viewModelScope.launch {
            _job.value = Resource.Loading()
            _job.value = repository.getJobDetail(jobId)
        }
    }
    
    /**
     * Set job directly (when passed from list)
     */
    fun setJob(job: Job) {
        currentJobId = job.id
        _job.value = Resource.Success(job)
    }
    
    /**
     * Retry loading job detail
     */
    fun retry() {
        currentJobId?.let { loadJobDetail(it) }
    }
}
