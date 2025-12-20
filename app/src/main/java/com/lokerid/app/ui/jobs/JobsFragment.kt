package com.lokerid.app.ui.jobs

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.lokerid.app.R
import com.lokerid.app.data.model.Classification
import com.lokerid.app.data.model.Resource
import com.lokerid.app.databinding.FragmentJobsBinding
import com.lokerid.app.ui.detail.DetailActivity
import com.lokerid.app.ui.home.JobAdapter
import com.lokerid.app.utils.gone
import com.lokerid.app.utils.hideKeyboard
import com.lokerid.app.utils.visible
import com.lokerid.app.viewmodel.HomeViewModel

/**
 * Jobs Fragment - Dedicated search screen with dynamic category filters
 */
class JobsFragment : Fragment() {
    
    private var _binding: FragmentJobsBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var jobAdapter: JobAdapter
    
    // Categories are now dynamic from API response - no hard-coded list
    private var currentClassifications: List<Classification> = emptyList()
    
    // Store current search context to maintain when filtering by category
    private var currentLocation: String = ""
    private var currentKeyword: String = ""
    
    // Location removed - user can search location via keyword
    // Example: "developer Tegal", "marketing Jakarta", etc.
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJobsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupLocationSelector()
        setupSearch()
        setupSwipeRefresh()
        observeViewModel()
        
        // Don't auto-load or create chips - wait for user to search
        // Chips will be created dynamically after first search
        showEmptyState()
    }
    
    private fun setupRecyclerView() {
        jobAdapter = JobAdapter { job ->
            val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_JOB_ID, job.id)
                putExtra(DetailActivity.EXTRA_JOB_SOURCE_URL, job.sourceUrl)
                putExtra(DetailActivity.EXTRA_JOB_TITLE, job.title)
                putExtra(DetailActivity.EXTRA_JOB_COMPANY, job.company)
                putExtra(DetailActivity.EXTRA_JOB_LOCATION, job.location)
                putExtra(DetailActivity.EXTRA_JOB_SALARY_MIN, job.salaryMin ?: 0L)
                putExtra(DetailActivity.EXTRA_JOB_SALARY_MAX, job.salaryMax ?: 0L)
                putExtra(DetailActivity.EXTRA_JOB_TYPE, job.jobType)
                putExtra(DetailActivity.EXTRA_JOB_CATEGORY, job.category)
                putExtra(DetailActivity.EXTRA_JOB_POSTED_DATE, job.postedDate)
                putExtra(DetailActivity.EXTRA_JOB_DESCRIPTION, job.description)
            }
            startActivity(intent)
        }
        
        binding.rvJobs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = jobAdapter
        }
    }
    
    /**
     * Setup location input with suggestions
     * 
     * Users can:
     * 1. Select from dropdown suggestions (recommended cities)
     * 2. Type ANY location manually (any city/region in Indonesia)
     * 
     * Suggestions are ONLY helpers, not restrictions
     */
    private fun setupLocationSelector() {
        val locations = viewModel.locations
        
        // Create adapter for AutoCompleteTextView suggestions
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            locations
        )
        
        binding.actvLocation.setAdapter(adapter)
        binding.actvLocation.threshold = 1 // Show suggestions after 1 character
    }
    
    private fun setupSearch() {
        // Handle keyword input - trigger search on IME action
        binding.etKeyword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                binding.etKeyword.hideKeyboard()
                true
            } else false
        }
        
        // Handle search button click
        binding.btnSearch.setOnClickListener {
            performSearch()
            it.hideKeyboard()
        }
    }
    
    /**
     * Create classification chips dynamically from API response
     */
    private fun setupClassificationChips(classifications: List<Classification>) {
        currentClassifications = classifications
        binding.chipGroupCategories.removeAllViews()
        
        // Always add "Semua" chip first
        val semuaChip = createChip("Semua", null)
        semuaChip.isChecked = viewModel.selectedCategory.value == null
        binding.chipGroupCategories.addView(semuaChip)
        
        // Add dynamic classification chips
        classifications.forEach { classification ->
            val chip = createChip(classification.name, classification.count)
            chip.isChecked = viewModel.selectedCategory.value == classification.name
            binding.chipGroupCategories.addView(chip)
        }
        
        android.util.Log.d("JobsFragment", "Created ${classifications.size + 1} chips")
    }
    
    /**
     * Create a single chip with proper styling and click listener
     */
    private fun createChip(name: String, count: Int?): Chip {
        val chip = layoutInflater.inflate(
            R.layout.item_chip_category,
            binding.chipGroupCategories,
            false
        ) as Chip
        
        // Display name with count if available
        chip.text = if (count != null) {
            "$name ($count)"
        } else {
            name
        }
        
        chip.isCheckable = true
        
        chip.setOnClickListener {
            onCategoryChipSelected(name)
        }
        
        return chip
    }
    
    /**
     * Handle category chip selection
     * CRITICAL: Maintain search context (location + keyword) when filtering by category
     */
    private fun onCategoryChipSelected(category: String) {
        val categoryValue = if (category == "Semua") null else category
        
        android.util.Log.d("JobsFragment", "=== CATEGORY FILTER ===")
        android.util.Log.d("JobsFragment", "Category: $categoryValue")
        android.util.Log.d("JobsFragment", "Maintaining Location: $currentLocation")
        android.util.Log.d("JobsFragment", "Maintaining Keyword: $currentKeyword")
        
        // Maintain search context
        viewModel.setLocation(if (currentLocation.isNotBlank()) currentLocation else "Semua Lokasi")
        viewModel.setCategory(categoryValue)
        viewModel.searchJobsImmediate(currentKeyword)
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            performSearch()
        }
    }
    
    /**
     * CLEAN SEARCH LOGIC - TWO SEPARATE INPUTS
     * 
     * Read from two independent fields:
     * 1. Location input (actv_location)
     * 2. Keyword input (et_keyword)
     * 
     * NO parsing, NO guessing, NO merging
     * Just read and send to API
     */
    private fun performSearch() {
        val location = binding.actvLocation.text.toString().trim()
        val keyword = binding.etKeyword.text.toString().trim()
        
        android.util.Log.d("JobsFragment", "=== PERFORM SEARCH ===")
        android.util.Log.d("JobsFragment", "Location: $location")
        android.util.Log.d("JobsFragment", "Keyword: $keyword")
        
        // Validate: at least location or keyword must be provided
        if (location.isBlank() && keyword.isBlank()) {
            binding.tvEmptyState.visible()
            binding.tvEmptyState.text = "Minimal isi lokasi atau kata kunci untuk mencari"
            return
        }
        
        // Store current search context for category filtering
        currentLocation = location
        currentKeyword = keyword
        
        // Update ViewModel with location
        viewModel.setLocation(if (location.isNotBlank()) location else "Semua Lokasi")
        
        // Reset category to null (Semua) when doing a new search
        viewModel.setCategory(null)
        
        // Trigger search with keyword (can be empty)
        viewModel.searchJobsImmediate(keyword)
    }
    
    private fun showEmptyState() {
        binding.progressBar.gone()
        binding.rvJobs.gone()
        binding.tvEmptyState.visible()
        binding.tvEmptyState.text = "Minimal isi lokasi atau kata kunci, lalu klik 'Cari Lowongan'"
        binding.tvResultCount.text = "Mulai pencarian Anda"
    }
    
    private fun observeViewModel() {
        // Observe jobs
        viewModel.jobs.observe(viewLifecycleOwner) { resource ->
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
                    
                    resource.data?.let { jobs ->
                        jobAdapter.submitList(jobs)
                        
                        binding.tvResultCount.text = 
                            getString(R.string.job_result_count, jobs.size)
                        
                        // Show/hide UI based on data
                        if (jobs.isEmpty()) {
                            binding.rvJobs.gone()
                            binding.tvEmptyState.visible()
                            binding.tvEmptyState.text = "Tidak ada lowongan ditemukan"
                        } else {
                            binding.rvJobs.visible()
                            binding.tvEmptyState.gone()
                        }
                    }
                }
                
                is Resource.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.gone()
                    binding.layoutError.root.visible()
                    binding.layoutError.tvErrorMessage.text = resource.message
                    binding.layoutError.btnRetry.setOnClickListener {
                        performSearch()
                    }
                }
            }
        }
        
        // Observe classifications and update chips dynamically
        viewModel.classifications.observe(viewLifecycleOwner) { classifications ->
            if (classifications.isNotEmpty()) {
                setupClassificationChips(classifications)
                android.util.Log.d("JobsFragment", "Updated chips with ${classifications.size} classifications")
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
