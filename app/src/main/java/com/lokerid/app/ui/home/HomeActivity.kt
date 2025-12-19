package com.lokerid.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.lokerid.app.R
import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.Resource
import com.lokerid.app.databinding.ActivityHomeBinding
import com.lokerid.app.databinding.DialogLocationBinding
import com.lokerid.app.ui.detail.DetailActivity
import com.lokerid.app.utils.gone
import com.lokerid.app.utils.hideKeyboard
import com.lokerid.app.utils.visible
import com.lokerid.app.viewmodel.HomeViewModel

/**
 * Home activity displaying job listings
 * Features: Search, category filter, location filter
 */
class HomeActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHomeBinding
    private val viewModel: HomeViewModel by viewModels()
    
    private lateinit var jobAdapter: JobAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        setupSearch()
        setupCategoryChips()
        setupLocationSelector()
        setupSwipeRefresh()
        setupRetryButton()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        jobAdapter = JobAdapter { job ->
            navigateToDetail(job)
        }
        
        binding.rvJobs.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = jobAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { text ->
            viewModel.searchJobs(text?.toString() ?: "")
        }
        
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                binding.etSearch.hideKeyboard()
                true
            } else {
                false
            }
        }
    }
    
    private fun setupCategoryChips() {
        val categories = viewModel.categories
        
        binding.chipGroupCategory.removeAllViews()
        
        categories.forEachIndexed { index, category ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = category
                isCheckable = true
                isChecked = index == 0 // First chip selected by default
                
                setChipBackgroundColorResource(R.color.chip_background_selector)
                setTextColor(resources.getColorStateList(R.color.chip_text_selector, theme))
                chipStrokeWidth = 0f
                
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        viewModel.setCategory(category)
                    }
                }
            }
            binding.chipGroupCategory.addView(chip)
        }
    }
    
    private fun setupLocationSelector() {
        binding.cardLocation.setOnClickListener {
            showLocationDialog()
        }
        
        viewModel.selectedLocation.observe(this) { location ->
            binding.tvLocation.text = location
        }
    }
    
    private fun showLocationDialog() {
        val dialogBinding = DialogLocationBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this, R.style.BottomSheetDialogTheme)
        dialog.setContentView(dialogBinding.root)
        
        val locationAdapter = LocationAdapter(
            locations = viewModel.locations,
            selectedLocation = viewModel.selectedLocation.value ?: "Semua Lokasi"
        ) { location ->
            viewModel.setLocation(location)
            dialog.dismiss()
        }
        
        dialogBinding.rvLocations.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = locationAdapter
        }
        
        dialog.show()
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary)
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }
    }
    
    private fun setupRetryButton() {
        binding.btnRetry.setOnClickListener {
            viewModel.loadJobs()
        }
    }
    
    private fun observeViewModel() {
        viewModel.jobs.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> showLoading()
                is Resource.Success -> showJobs(resource.data)
                is Resource.Error -> showError(resource.message)
            }
        }
    }
    
    private fun showLoading() {
        binding.swipeRefresh.isRefreshing = false
        binding.shimmerLayout.visible()
        binding.shimmerLayout.startShimmer()
        binding.rvJobs.gone()
        binding.layoutEmpty.gone()
        binding.layoutError.gone()
    }
    
    private fun showJobs(jobs: List<Job>?) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.swipeRefresh.isRefreshing = false
        binding.layoutError.gone()
        
        if (jobs.isNullOrEmpty()) {
            binding.rvJobs.gone()
            binding.layoutEmpty.visible()
        } else {
            binding.layoutEmpty.gone()
            binding.rvJobs.visible()
            jobAdapter.submitList(jobs)
        }
    }
    
    private fun showError(message: String?) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.swipeRefresh.isRefreshing = false
        binding.rvJobs.gone()
        binding.layoutEmpty.gone()
        binding.layoutError.visible()
        binding.tvError.text = message ?: getString(R.string.error_message)
    }
    
    private fun navigateToDetail(job: Job) {
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_JOB_ID, job.id)
            putExtra(DetailActivity.EXTRA_JOB_TITLE, job.title)
            putExtra(DetailActivity.EXTRA_JOB_COMPANY, job.company)
            putExtra(DetailActivity.EXTRA_JOB_LOCATION, job.location)
            putExtra(DetailActivity.EXTRA_JOB_CATEGORY, job.category)
            putExtra(DetailActivity.EXTRA_JOB_TYPE, job.jobType)
            putExtra(DetailActivity.EXTRA_JOB_POSTED_DATE, job.postedDate)
            putExtra(DetailActivity.EXTRA_JOB_DESCRIPTION, job.description)
            putExtra(DetailActivity.EXTRA_JOB_SOURCE_URL, job.sourceUrl)
            job.salaryMin?.let { putExtra(DetailActivity.EXTRA_JOB_SALARY_MIN, it) }
            job.salaryMax?.let { putExtra(DetailActivity.EXTRA_JOB_SALARY_MAX, it) }
            job.qualifications?.let { putExtra(DetailActivity.EXTRA_JOB_QUALIFICATIONS, ArrayList(it)) }
        }
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
}
