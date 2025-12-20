package com.lokerid.app.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.lokerid.app.R
import com.lokerid.app.data.model.Job
import com.lokerid.app.data.model.Resource
import com.lokerid.app.databinding.ActivityDetailBinding
import com.lokerid.app.utils.CurrencyUtils
import com.lokerid.app.utils.DateUtils
import com.lokerid.app.utils.gone
import com.lokerid.app.utils.showToast
import com.lokerid.app.utils.visible
import com.lokerid.app.utils.visibleIf
import com.lokerid.app.viewmodel.DetailViewModel
import android.util.Log

/**
 * Detail activity showing job details
 * Features: Full job information, link to source
 */
class DetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()
    
    private var sourceUrl: String? = null
    
    companion object {
        const val EXTRA_JOB_ID = "extra_job_id"
        const val EXTRA_JOB_TITLE = "extra_job_title"
        const val EXTRA_JOB_COMPANY = "extra_job_company"
        const val EXTRA_JOB_LOCATION = "extra_job_location"
        const val EXTRA_JOB_CATEGORY = "extra_job_category"
        const val EXTRA_JOB_TYPE = "extra_job_type"
        const val EXTRA_JOB_POSTED_DATE = "extra_job_posted_date"
        const val EXTRA_JOB_DESCRIPTION = "extra_job_description"
        const val EXTRA_JOB_SOURCE_URL = "extra_job_source_url"
        const val EXTRA_JOB_SALARY_MIN = "extra_job_salary_min"
        const val EXTRA_JOB_SALARY_MAX = "extra_job_salary_max"
        const val EXTRA_JOB_QUALIFICATIONS = "extra_job_qualifications"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupApplyButton()
        setupRetryButton()
        observeViewModel()
        
        // Load job from intent extras first (for quick preview)
        loadJobFromIntent()
        
        // Then fetch full details from API
        fetchFullJobDetail()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun setupApplyButton() {
        binding.btnApply.setOnClickListener {
            openSourceUrl()
        }
    }
    
    private fun setupRetryButton() {
        binding.btnRetry.setOnClickListener {
            fetchFullJobDetail()
        }
    }
    
    private fun fetchFullJobDetail() {
        val sourceUrl = intent.getStringExtra(EXTRA_JOB_SOURCE_URL)
        if (sourceUrl != null) {
            viewModel.loadJobDetail(sourceUrl)
        }
    }
    
    private fun observeViewModel() {
        viewModel.jobDetail.observe(this) { resource ->
            when (resource) {
                is Resource.Loading<*> -> {
                    // Keep showing preview, add loading indicator if needed
                }
                is Resource.Success<*> -> {
                    resource.data?.let { jobDetail ->
                        displayJobDetail(jobDetail as com.lokerid.app.data.model.JobDetail)
                    }
                }
                is Resource.Error<*> -> {
                    // Keep showing preview from intent, API fetch failed
                    Log.e("DetailActivity", "Failed to fetch detail: ${resource.message}")
                }
            }
        }
    }
    
    private fun loadJobFromIntent() {
        val jobId = intent.getStringExtra(EXTRA_JOB_ID)
        val title = intent.getStringExtra(EXTRA_JOB_TITLE)
        
        if (jobId != null && title != null) {
            // Create job from intent extras
            val job = Job(
                id = jobId,
                title = title,
                company = intent.getStringExtra(EXTRA_JOB_COMPANY) ?: "",
                location = intent.getStringExtra(EXTRA_JOB_LOCATION) ?: "",
                category = intent.getStringExtra(EXTRA_JOB_CATEGORY) ?: "",
                jobType = intent.getStringExtra(EXTRA_JOB_TYPE),
                postedDate = intent.getStringExtra(EXTRA_JOB_POSTED_DATE) ?: "",
                description = intent.getStringExtra(EXTRA_JOB_DESCRIPTION) ?: "",
                sourceUrl = intent.getStringExtra(EXTRA_JOB_SOURCE_URL) ?: "",
                salaryMin = if (intent.hasExtra(EXTRA_JOB_SALARY_MIN)) {
                    intent.getLongExtra(EXTRA_JOB_SALARY_MIN, 0L)
                } else null,
                salaryMax = if (intent.hasExtra(EXTRA_JOB_SALARY_MAX)) {
                    intent.getLongExtra(EXTRA_JOB_SALARY_MAX, 0L)
                } else null,
                qualifications = intent.getStringArrayListExtra(EXTRA_JOB_QUALIFICATIONS)
            )
            
            displayJob(job)
        } else {
            showError(getString(R.string.job_not_found))
        }
    }
    
    private fun showLoading() {
        binding.layoutLoading.visible()
        binding.scrollView.gone()
        binding.layoutError.gone()
        binding.cardBottom.gone()
    }
    
    private fun displayJob(job: Job) {
        sourceUrl = job.sourceUrl
        
        binding.layoutLoading.gone()
        binding.layoutError.gone()
        binding.scrollView.visible()
        binding.cardBottom.visible()
        
        binding.apply {
            tvCategory.text = job.category
            tvJobTitle.text = job.title
            tvCompany.text = job.company
            tvLocation.text = job.location
            tvJobType.text = job.jobType ?: getString(R.string.full_time)
            tvPostedDate.text = getString(R.string.posted_format, DateUtils.getRelativeTimeSpan(job.postedDate))
            tvDescription.text = job.description
            
            // Salary
            val salaryText = CurrencyUtils.formatSalaryRange(job.salaryMin, job.salaryMax)
            layoutSalary.visibleIf(salaryText != null)
            tvSalary.text = salaryText
            
            // Qualifications
            if (!job.qualifications.isNullOrEmpty()) {
                cardQualifications.visible()
                layoutQualifications.removeAllViews()
                
                job.qualifications.forEach { qualification ->
                    val itemView = LayoutInflater.from(this@DetailActivity)
                        .inflate(R.layout.item_qualification, layoutQualifications, false)
                    itemView.findViewById<TextView>(R.id.tvQualification).text = qualification
                    layoutQualifications.addView(itemView)
                }
            } else {
                cardQualifications.gone()
            }
        }
    }
    
    private fun displayJobDetail(jobDetail: com.lokerid.app.data.model.JobDetail) {
        sourceUrl = jobDetail.sourceUrl
        
        binding.layoutLoading.gone()
        binding.layoutError.gone()
        binding.scrollView.visible()
        binding.cardBottom.visible()
        
        binding.apply {
            // Update with full details from API
            tvJobTitle.text = jobDetail.jobTitle
            tvCompany.text = jobDetail.company // Full company name from API
            tvLocation.text = jobDetail.location
            tvJobType.text = jobDetail.jobType.ifEmpty { getString(R.string.full_time) }
            tvPostedDate.text = getString(R.string.posted_format, DateUtils.getRelativeTimeSpan(jobDetail.postedDate))
            tvDescription.text = jobDetail.description // Full description from API
            
            // Salary from API
            if (!jobDetail.salaryRange.isNullOrEmpty()) {
                layoutSalary.visible()
                tvSalary.text = jobDetail.salaryRange
            } else {
                layoutSalary.gone()
            }
            
            // Requirements/Qualifications from API
            if (!jobDetail.requirements.isNullOrEmpty()) {
                cardQualifications.visible()
                layoutQualifications.removeAllViews()
                
                jobDetail.requirements.forEach { requirement ->
                    val itemView = LayoutInflater.from(this@DetailActivity)
                        .inflate(R.layout.item_qualification, layoutQualifications, false)
                    itemView.findViewById<TextView>(R.id.tvQualification).text = requirement
                    layoutQualifications.addView(itemView)
                }
            } else {
                cardQualifications.gone()
            }
        }
    }
    
    private fun showError(message: String?) {
        binding.layoutLoading.gone()
        binding.scrollView.gone()
        binding.cardBottom.gone()
        binding.layoutError.visible()
        binding.tvError.text = message ?: getString(R.string.error_message)
    }
    
    private fun openSourceUrl() {
        sourceUrl?.let { url ->
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (e: Exception) {
                showToast(getString(R.string.cannot_open_link))
            }
        } ?: showToast(getString(R.string.link_not_available))
    }
    
    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
