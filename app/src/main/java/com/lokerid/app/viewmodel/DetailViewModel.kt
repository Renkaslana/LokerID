package com.lokerid.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokerid.app.data.model.JobDetail
import com.lokerid.app.data.model.Resource
import com.lokerid.app.data.repository.JobRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Detail screen
 * Handles fetching full job details from API
 */
class DetailViewModel : ViewModel() {
    
    private val repository = JobRepository()
    
    private val _jobDetail = MutableLiveData<Resource<JobDetail>>()
    val jobDetail: LiveData<Resource<JobDetail>> = _jobDetail
    
    /**
     * Fetch full job detail from API
     * This will get real company name and full description
     */
    fun loadJobDetail(jobUrl: String) {
        viewModelScope.launch {
            _jobDetail.value = Resource.Loading()
            _jobDetail.value = repository.getJobDetail(jobUrl)
        }
    }
}
