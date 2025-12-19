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
        
        // Load job from intent extras
        loadJobFromIntent()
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
            val jobId = intent.getStringExtra(EXTRA_JOB_ID)
            if (jobId != null) {
                viewModel.loadJobDetail(jobId)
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
    
    private fun observeViewModel() {
        viewModel.job.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> showLoading()
                is Resource.Success -> resource.data?.let { displayJob(it) }
                is Resource.Error -> showError(resource.message)
            }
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
