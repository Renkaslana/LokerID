package com.lokerid.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.lokerid.app.R
import com.lokerid.app.data.model.Job
import com.lokerid.app.databinding.ItemJobBinding
import com.lokerid.app.utils.CurrencyUtils
import com.lokerid.app.utils.DateUtils
import com.lokerid.app.utils.gone
import com.lokerid.app.utils.visible
import com.lokerid.app.utils.visibleIf

/**
 * RecyclerView Adapter for job listings
 */
class JobAdapter(
    private val onJobClick: (Job) -> Unit
) : ListAdapter<Job, JobAdapter.JobViewHolder>(JobDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val binding = ItemJobBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return JobViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class JobViewHolder(
        private val binding: ItemJobBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onJobClick(getItem(position))
                }
            }
        }

        fun bind(job: Job) {
            binding.apply {
                tvCategory.text = job.category
                tvJobTitle.text = job.title
                tvCompany.text = job.company
                tvLocation.text = job.location
                tvPostedTime.text = DateUtils.getRelativeTimeSpan(job.postedDate)
                
                // Display salary if available - use salaryRange from API or format from min/max
                val salaryText = job.salaryRange ?: CurrencyUtils.formatSalaryRange(job.salaryMin, job.salaryMax)
                tvSalary.visibleIf(salaryText != null)
                tvSalary.text = salaryText
                
                // Display benefits if available
                if (!job.benefits.isNullOrEmpty()) {
                    chipGroupBenefits.visible()
                    chipGroupBenefits.removeAllViews()
                    
                    // Show max 3 benefits in preview
                    job.benefits.take(3).forEach { benefit ->
                        val chip = Chip(root.context).apply {
                            text = benefit
                            textSize = 11f
                            isClickable = false
                            isCheckable = false
                            setChipBackgroundColorResource(R.color.badge_background)
                            setTextColor(root.context.getColor(R.color.primary))
                        }
                        chipGroupBenefits.addView(chip)
                    }
                } else {
                    chipGroupBenefits.gone()
                }
            }
        }
    }

    private class JobDiffCallback : DiffUtil.ItemCallback<Job>() {
        override fun areItemsTheSame(oldItem: Job, newItem: Job): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Job, newItem: Job): Boolean {
            return oldItem == newItem
        }
    }
}
