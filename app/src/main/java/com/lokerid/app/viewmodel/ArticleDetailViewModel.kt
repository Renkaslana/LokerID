package com.lokerid.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokerid.app.data.model.ArticleDetail
import com.lokerid.app.data.model.Resource
import com.lokerid.app.data.repository.ArticleRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for article detail screen
 */
class ArticleDetailViewModel : ViewModel() {
    
    private val repository = ArticleRepository()
    
    private val _articleDetail = MutableLiveData<Resource<ArticleDetail>>()
    val articleDetail: LiveData<Resource<ArticleDetail>> = _articleDetail
    
    /**
     * Load article detail by ID
     */
    fun loadArticleDetail(articleId: String) {
        viewModelScope.launch {
            _articleDetail.value = Resource.Loading()
            
            val result = repository.getArticleDetail(articleId)
            
            when (result) {
                is Resource.Success -> {
                    result.data?.let { response ->
                        _articleDetail.value = Resource.Success(response.data)
                    } ?: run {
                        _articleDetail.value = Resource.Error("Article not found")
                    }
                }
                is Resource.Error -> {
                    _articleDetail.value = Resource.Error(result.message ?: "Failed to load article")
                }
                is Resource.Loading -> {
                    // Already set above
                }
            }
        }
    }
}
