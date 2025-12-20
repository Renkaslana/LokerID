package com.lokerid.app.ui.tipskarir

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.lokerid.app.R
import com.lokerid.app.data.model.Resource
import com.lokerid.app.databinding.ActivityArticleDetailBinding
import com.lokerid.app.utils.gone
import com.lokerid.app.utils.visible
import com.lokerid.app.viewmodel.ArticleDetailViewModel

/**
 * Article Detail Activity - Quora-style reading experience
 * Renders article content with multiple block types
 */
class ArticleDetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityArticleDetailBinding
    private val viewModel: ArticleDetailViewModel by viewModels()
    
    private lateinit var contentAdapter: ArticleContentAdapter
    
    companion object {
        const val EXTRA_ARTICLE_ID = "article_id"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArticleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        val articleId = intent.getStringExtra(EXTRA_ARTICLE_ID)
        if (articleId == null) {
            finish()
            return
        }
        
        setupToolbar()
        setupRecyclerView()
        observeViewModel()
        
        viewModel.loadArticleDetail(articleId)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = ""
        }
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun setupRecyclerView() {
        contentAdapter = ArticleContentAdapter()
        
        binding.rvContent.apply {
            layoutManager = LinearLayoutManager(this@ArticleDetailActivity)
            adapter = contentAdapter
        }
    }
    
    private fun observeViewModel() {
        viewModel.articleDetail.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visible()
                    binding.scrollView.gone()
                    binding.layoutError.root.gone()
                }
                
                is Resource.Success -> {
                    binding.progressBar.gone()
                    binding.layoutError.root.gone()
                    binding.scrollView.visible()
                    
                    resource.data?.let { article ->
                        // Hero image with null safety
                        article.coverImage?.let { coverUrl ->
                            binding.ivHero.load(coverUrl) {
                                crossfade(true)
                                placeholder(R.drawable.img_placeholder)
                                error(R.drawable.img_placeholder)
                            }
                        } ?: run {
                            binding.ivHero.setImageResource(R.drawable.img_placeholder)
                        }
                        
                        // Title with null safety
                        binding.tvTitle.text = article.title ?: "Artikel"
                        
                        // Category chip with null safety
                        binding.chipCategory.text = article.categoryDisplay ?: article.category ?: "Umum"
                        
                        // Read time with null safety
                        binding.tvReadTime.text = article.readTime ?: "5 min read"
                        
                        // Content blocks with null safety
                        val contentList = article.content?.filterNotNull() ?: emptyList()
                        contentAdapter.submitList(contentList)
                    }
                }
                
                is Resource.Error -> {
                    binding.progressBar.gone()
                    binding.scrollView.gone()
                    binding.layoutError.root.visible()
                    binding.layoutError.tvErrorMessage.text = resource.message
                    binding.layoutError.btnRetry.setOnClickListener {
                        val articleId = intent.getStringExtra(EXTRA_ARTICLE_ID)
                        articleId?.let { viewModel.loadArticleDetail(it) }
                    }
                }
            }
        }
    }
}
