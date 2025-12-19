package com.lokerid.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.lokerid.app.R
import com.lokerid.app.databinding.ItemLocationBinding

/**
 * RecyclerView Adapter for location selection dialog
 */
class LocationAdapter(
    private val locations: List<String>,
    private var selectedLocation: String,
    private val onLocationSelected: (String) -> Unit
) : RecyclerView.Adapter<LocationAdapter.LocationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val binding = ItemLocationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        holder.bind(locations[position])
    }

    override fun getItemCount(): Int = locations.size

    inner class LocationViewHolder(
        private val binding: ItemLocationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val oldSelected = selectedLocation
                    selectedLocation = locations[position]
                    
                    // Update previous selected item
                    val oldPosition = locations.indexOf(oldSelected)
                    if (oldPosition != -1) {
                        notifyItemChanged(oldPosition)
                    }
                    notifyItemChanged(position)
                    
                    onLocationSelected(locations[position])
                }
            }
        }

        fun bind(location: String) {
            binding.apply {
                tvLocation.text = location
                
                val isSelected = location == selectedLocation
                ivCheck.visibility = if (isSelected) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.INVISIBLE
                }
                
                ivCheck.setColorFilter(
                    ContextCompat.getColor(root.context, R.color.primary)
                )
                
                tvLocation.setTextColor(
                    ContextCompat.getColor(
                        root.context,
                        if (isSelected) R.color.primary else R.color.text_primary
                    )
                )
            }
        }
    }
}
