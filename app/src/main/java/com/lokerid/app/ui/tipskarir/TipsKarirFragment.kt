package com.lokerid.app.ui.tipskarir

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.lokerid.app.R
import com.lokerid.app.data.model.Resource
import com.lokerid.app.databinding.FragmentTipsKarirBinding
import com.lokerid.app.utils.gone
import com.lokerid.app.utils.visible
import com.lokerid.app.viewmodel.ArticleViewModel

/**
 * Tips Karir Fragment - Article feed (Quora-style)
 */
class TipsKarirFragment : Fragment() {
    
    private var _binding: FragmentTipsKarirBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ArticleViewModel by viewModels()
    private lateinit var articleAdapter: ArticleAdapter
    
    private val categories = listOf(
        null to "Semua",
        "career-development" to "Pengembangan Karir",
        "salary-advice" to "Gaji & Negosiasi",
        "workplace-wellbeing" to "Work-Life Balance"
    )
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTipsKarirBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupCategoryChips()
        setupSwipeRefresh()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        articleAdapter = ArticleAdapter { article ->
            val intent = Intent(requireContext(), ArticleDetailActivity::class.java).apply {
                putExtra(ArticleDetailActivity.EXTRA_ARTICLE_ID, article.id)
            }
            startActivity(intent)
        }
        
        binding.rvArticles.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = articleAdapter
        }
    }
    
    private fun setupCategoryChips() {
        categories.forEach { (category, label) ->
            val chip = layoutInflater.inflate(
                R.layout.item_chip_category,
                binding.chipGroupCategories,
                false
            ) as Chip
            
            chip.text = label
            chip.isCheckable = true
            chip.isChecked = category == null // "Semua" selected by default
            
            chip.setOnClickListener {
                viewModel.filterByCategory(category)
            }
            
            binding.chipGroupCategories.addView(chip)
        }
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }
    }
    
    private fun observeViewModel() {
        viewModel.articles.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    if (!binding.swipeRefresh.isRefreshing) {
                        binding.progressBar.visible()
                    }
                    binding.layoutError.root.gone()
                }
                
                is Resource.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.gone()
                    binding.layoutError.root.gone()
                    
                    resource.data?.let { articles ->
                        articleAdapter.submitList(articles)
                        
                        binding.tvEmptyState.visibility = 
                            if (articles.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
                
                is Resource.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.gone()
                    binding.layoutError.root.visible()
                    binding.layoutError.tvErrorMessage.text = resource.message
                    binding.layoutError.btnRetry.setOnClickListener {
                        viewModel.refresh()
                    }
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
