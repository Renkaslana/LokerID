package com.lokerid.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.lokerid.app.data.model.Resource
import com.lokerid.app.databinding.FragmentHomeBinding
import com.lokerid.app.ui.detail.DetailActivity
import com.lokerid.app.utils.gone
import com.lokerid.app.utils.visible
import com.lokerid.app.viewmodel.HomeViewModel

/**
 * Home Fragment - Displays home screen with 2 sections:
 * 1. Urgent Jobs (horizontal scroll) - jobs with status badge
 * 2. All Jobs (vertical list) - sorted by posted_date
 */
class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var urgentJobsAdapter: JobAdapter
    private lateinit var allJobsAdapter: JobAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupAdapters()
        setupSwipeRefresh()
        observeViewModel()
        
        // Data auto-loads in ViewModel init
    }
    
    private fun setupAdapters() {
        // Urgent jobs adapter (horizontal scroll)
        urgentJobsAdapter = JobAdapter { job ->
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
        
        binding.rvUrgentJobs.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = urgentJobsAdapter
        }
        
        // All jobs adapter (vertical list)
        allJobsAdapter = JobAdapter { job ->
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
        
        binding.rvAllJobs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = allJobsAdapter
        }
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }
    }
    
    private fun observeViewModel() {
        // Observe urgent jobs
        viewModel.urgentJobs.observe(viewLifecycleOwner) { urgentJobs ->
            urgentJobsAdapter.submitList(urgentJobs)
            
            // Show/hide urgent section
            binding.layoutUrgent.visibility = if (urgentJobs.isEmpty()) View.GONE else View.VISIBLE
        }
        
        // Observe all jobs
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
                        // Show first 10 jobs in home
                        allJobsAdapter.submitList(jobs.take(10))
                        
                        // Show/hide empty state
                        binding.tvAllEmpty.visibility = 
                            if (jobs.isEmpty()) View.VISIBLE else View.GONE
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
