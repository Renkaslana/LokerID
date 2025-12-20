package com.lokerid.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokerid.app.data.model.ArticlePreview
import com.lokerid.app.data.model.Resource
import com.lokerid.app.data.repository.ArticleRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for articles list (Tips Karir feed)
 */
class ArticleViewModel : ViewModel() {
    
    private val repository = ArticleRepository()
    
    private val _articles = MutableLiveData<Resource<List<ArticlePreview>>>()
    val articles: LiveData<Resource<List<ArticlePreview>>> = _articles
    
    private var currentCategory: String? = null
    private var currentPage = 1
    private val articlesCache = mutableListOf<ArticlePreview>()
    
    init {
        loadArticles()
    }
    
    /**
     * Load articles with optional category filter
     */
    fun loadArticles(category: String? = null, refresh: Boolean = false) {
        if (refresh) {
            currentPage = 1
            articlesCache.clear()
        }
        
        currentCategory = category
        
        viewModelScope.launch {
            _articles.value = Resource.Loading()
            
            val result = repository.getArticles(category, currentPage, 10)
            
            when (result) {
                is Resource.Success -> {
                    result.data?.let { response ->
                        if (refresh) {
                            articlesCache.clear()
                        }
                        articlesCache.addAll(response.data.articles)
                        _articles.value = Resource.Success(articlesCache.toList())
                    } ?: run {
                        _articles.value = Resource.Error("No data available")
                    }
                }
                is Resource.Error -> {
                    _articles.value = Resource.Error(result.message ?: "Failed to load articles")
                }
                is Resource.Loading -> {
                    // Already set above
                }
            }
        }
    }
    
    /**
     * Load more articles (pagination)
     */
    fun loadMore() {
        currentPage++
        loadArticles(currentCategory, refresh = false)
    }
    
    /**
     * Refresh articles
     */
    fun refresh() {
        loadArticles(currentCategory, refresh = true)
    }
    
    /**
     * Filter by category
     */
    fun filterByCategory(category: String?) {
        loadArticles(category, refresh = true)
    }
}
