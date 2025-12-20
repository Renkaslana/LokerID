package com.lokerid.app.data.repository

import com.lokerid.app.data.api.RetrofitClient
import com.lokerid.app.data.model.ArticleDetailResponse
import com.lokerid.app.data.model.ArticleResponse
import com.lokerid.app.data.model.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * Repository for article-related API calls
 */
class ArticleRepository {
    
    private val api = RetrofitClient.jobApiService
    
    /**
     * Get articles list with optional category filter
     */
    suspend fun getArticles(
        category: String? = null,
        page: Int = 1,
        limit: Int = 10
    ): Resource<ArticleResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.getArticles(category, page, limit)
            handleResponse(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error occurred")
        }
    }
    
    /**
     * Get article detail by ID
     */
    suspend fun getArticleDetail(id: String): Resource<ArticleDetailResponse> = 
        withContext(Dispatchers.IO) {
            try {
                val response = api.getArticleDetail(id)
                handleResponse(response)
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Unknown error occurred")
            }
        }
    
    /**
     * Handle retrofit response and convert to Resource
     */
    private fun <T> handleResponse(response: Response<T>): Resource<T> {
        return if (response.isSuccessful) {
            response.body()?.let {
                Resource.Success(it)
            } ?: Resource.Error("Empty response body")
        } else {
            Resource.Error("HTTP ${response.code()}: ${response.message()}")
        }
    }
}
