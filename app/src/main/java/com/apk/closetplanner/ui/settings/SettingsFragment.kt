package com.apk.closetplanner.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.apk.closetplanner.data.database.ClosetPlannerDatabase
import com.apk.closetplanner.data.repository.ClothingRepository
import com.apk.closetplanner.databinding.FragmentSettingsBinding
import com.apk.closetplanner.utils.SampleDataSeeder
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLoadSampleData.setOnClickListener {
            loadSampleData()
        }

        binding.btnClearData.setOnClickListener {
            clearAllData()
        }
    }

    private fun loadSampleData() {
        binding.btnLoadSampleData.isEnabled = false
        binding.btnLoadSampleData.text = "Loading..."

        lifecycleScope.launch {
            try {
                val database = ClosetPlannerDatabase.getDatabase(requireContext())
                val repository = ClothingRepository(
                    database.clothingItemDao(),
                    database.outfitDao()
                )
                val seeder = SampleDataSeeder(requireContext(), repository)

                val count = seeder.seedSampleData()

                Toast.makeText(
                    requireContext(),
                    "Successfully added $count sample items to your closet!",
                    Toast.LENGTH_LONG
                ).show()

                binding.btnLoadSampleData.text = "Load Sample Data"
                binding.btnLoadSampleData.isEnabled = true
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error loading sample data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                binding.btnLoadSampleData.text = "Load Sample Data"
                binding.btnLoadSampleData.isEnabled = true
            }
        }
    }

    private fun clearAllData() {
        binding.btnClearData.isEnabled = false
        binding.btnClearData.text = "Clearing..."

        lifecycleScope.launch {
            try {
                val database = ClosetPlannerDatabase.getDatabase(requireContext())
                val repository = ClothingRepository(
                    database.clothingItemDao(),
                    database.outfitDao()
                )

                repository.clearAllData()

                Toast.makeText(
                    requireContext(),
                    "All data cleared successfully!",
                    Toast.LENGTH_SHORT
                ).show()

                binding.btnClearData.text = "Clear All Data"
                binding.btnClearData.isEnabled = true
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error clearing data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                binding.btnClearData.text = "Clear All Data"
                binding.btnClearData.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}