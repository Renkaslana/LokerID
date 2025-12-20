package com.lokerid.app.ui.pengaturan

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.lokerid.app.R
import com.lokerid.app.databinding.FragmentPengaturanBinding

/**
 * Pengaturan Fragment - Local preferences
 * - Default location
 * - Favorite category
 * - Salary preference
 * - Dark mode
 * - About app
 */
class PengaturanFragment : Fragment() {
    
    private var _binding: FragmentPengaturanBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var prefs: SharedPreferences
    
    companion object {
        private const val PREF_NAME = "lokerid_preferences"
        private const val KEY_DEFAULT_LOCATION = "default_location"
        private const val KEY_FAV_CATEGORY = "favorite_category"
        private const val KEY_MIN_SALARY = "min_salary"
        private const val KEY_DARK_MODE = "dark_mode"
    }
    
    private val locations = listOf(
        "Semua Lokasi", "Jakarta", "Bandung", "Surabaya",
        "Semarang", "Yogyakarta", "Medan", "Bali",
        "Makassar", "Palembang", "Batam", "Malang",
        "Solo", "Tegal", "Purwokerto", "Cirebon"
    )
    
    /**
     * Kategori favorit yang di-support oleh JobStreet
     * Match dengan backend classification
     */
    private val categories = listOf(
        "Semua", "IT", "Design", "Marketing", "Sales",
        "Finance", "HR", "Customer Service", "Operations",
        "Engineering", "Healthcare", "Education", "Legal",
        "Banking", "Retail", "Hospitality"
    )
    
    private val salaryOptions = listOf(
        "Tidak ada preferensi" to 0,
        "Min. Rp 3.000.000" to 3000000,
        "Min. Rp 5.000.000" to 5000000,
        "Min. Rp 8.000.000" to 8000000,
        "Min. Rp 10.000.000" to 10000000
    )
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPengaturanBinding.inflate(inflater, container, false)
        prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        loadPreferences()
        setupClickListeners()
    }
    
    private fun loadPreferences() {
        val defaultLocation = prefs.getString(KEY_DEFAULT_LOCATION, "Semua Lokasi")
        val favCategory = prefs.getString(KEY_FAV_CATEGORY, "Semua")
        val minSalary = prefs.getInt(KEY_MIN_SALARY, 0)
        val isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false)
        
        binding.tvLocationValue.text = defaultLocation
        binding.tvCategoryValue.text = favCategory
        
        val salaryText = salaryOptions.firstOrNull { it.second == minSalary }?.first 
            ?: "Tidak ada preferensi"
        binding.tvSalaryValue.text = salaryText
        
        binding.switchDarkMode.isChecked = isDarkMode
    }
    
    private fun setupClickListeners() {
        // Default location
        binding.layoutLocation.setOnClickListener {
            showLocationDialog()
        }
        
        // Favorite category
        binding.layoutCategory.setOnClickListener {
            showCategoryDialog()
        }
        
        // Salary preference
        binding.layoutSalary.setOnClickListener {
            showSalaryDialog()
        }
        
        // Dark mode toggle
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(KEY_DARK_MODE, isChecked).apply()
            
            val nightMode = if (isChecked) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
        
        // About app
        binding.layoutAbout.setOnClickListener {
            showAboutDialog()
        }
    }
    
    private fun showLocationDialog() {
        val currentLocation = prefs.getString(KEY_DEFAULT_LOCATION, "Semua Lokasi")
        val currentIndex = locations.indexOf(currentLocation).takeIf { it >= 0 } ?: 0
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Lokasi Default")
            .setSingleChoiceItems(locations.toTypedArray(), currentIndex) { dialog, which ->
                val selectedLocation = locations[which]
                prefs.edit().putString(KEY_DEFAULT_LOCATION, selectedLocation).apply()
                binding.tvLocationValue.text = selectedLocation
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
    
    private fun showCategoryDialog() {
        val currentCategory = prefs.getString(KEY_FAV_CATEGORY, "Semua")
        val currentIndex = categories.indexOf(currentCategory).takeIf { it >= 0 } ?: 0
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Kategori Favorit")
            .setSingleChoiceItems(categories.toTypedArray(), currentIndex) { dialog, which ->
                val selectedCategory = categories[which]
                prefs.edit().putString(KEY_FAV_CATEGORY, selectedCategory).apply()
                binding.tvCategoryValue.text = selectedCategory
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
    
    private fun showSalaryDialog() {
        val currentSalary = prefs.getInt(KEY_MIN_SALARY, 0)
        val currentIndex = salaryOptions.indexOfFirst { it.second == currentSalary }
            .takeIf { it >= 0 } ?: 0
        
        val optionLabels = salaryOptions.map { it.first }.toTypedArray()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Preferensi Gaji")
            .setSingleChoiceItems(optionLabels, currentIndex) { dialog, which ->
                val (label, value) = salaryOptions[which]
                prefs.edit().putInt(KEY_MIN_SALARY, value).apply()
                binding.tvSalaryValue.text = label
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
    
    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tentang Aplikasi")
            .setMessage("""
                LokerID - Job Finder App
                Version 2.1.0
                
                Platform pencari kerja yang membantu Anda menemukan lowongan kerja terbaru dari berbagai sumber.
                
                Fitur:
                • Pencarian lowongan kerja
                • Filter berdasarkan lokasi & kategori
                • Tips Karir & Artikel
                • Pengaturan preferensi
                
                © 2025 LokerID
            """.trimIndent())
            .setPositiveButton("OK", null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
