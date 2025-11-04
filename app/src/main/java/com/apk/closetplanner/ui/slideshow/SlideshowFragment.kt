package com.apk.closetplanner.ui.slideshow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.apk.closetplanner.R
import com.apk.closetplanner.data.OutfitSuggestion
import com.apk.closetplanner.data.model.ClothingItem
import com.apk.closetplanner.databinding.FragmentSlideshowBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import java.io.File

class SlideshowFragment : Fragment() {

    private var _binding: FragmentSlideshowBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SlideshowViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSlideshowBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[SlideshowViewModel::class.java]

        setupUI()
        observeViewModel()

        // Generate initial outfits
        viewModel.generateOutfits()
    }

    private fun setupUI() {
        binding.btnGenerateMore.setOnClickListener {
            viewModel.generateOutfits()
        }
    }

    private fun observeViewModel() {
        viewModel.suggestions.observe(viewLifecycleOwner) { suggestions ->
            displayOutfits(suggestions)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
            binding.scrollView.isVisible = !isLoading
            binding.btnGenerateMore.isEnabled = !isLoading
        }

        viewModel.emptyState.observe(viewLifecycleOwner) { isEmpty ->
            binding.emptyState.isVisible = isEmpty
            binding.scrollView.isVisible = !isEmpty
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            binding.textError.isVisible = error != null
            binding.textError.text = error
        }
    }

    private fun displayOutfits(suggestions: List<OutfitSuggestion>) {
        binding.containerOutfits.removeAllViews()

        if (suggestions.isEmpty()) {
            return
        }

        suggestions.forEach { suggestion ->
            val outfitCard = layoutInflater.inflate(
                R.layout.item_outfit_suggestion,
                binding.containerOutfits,
                false
            )

            // Set match score and reason
            val textMatchScore = outfitCard.findViewById<TextView>(R.id.text_match_score)
            val textReason = outfitCard.findViewById<TextView>(R.id.text_reason)
            val containerItems = outfitCard.findViewById<LinearLayout>(R.id.container_items)
            val btnSave = outfitCard.findViewById<MaterialButton>(R.id.btn_save_outfit)

            textMatchScore.text = "${suggestion.matchScore}% Match"
            textReason.text = suggestion.reason

            // Add items to the outfit
            suggestion.items.forEach { item ->
                val itemView = layoutInflater.inflate(
                    R.layout.item_outfit_clothing,
                    containerItems,
                    false
                )

                val imageItem = itemView.findViewById<ImageView>(R.id.image_item)
                val textItemName = itemView.findViewById<TextView>(R.id.text_item_name)
                val textItemCategory = itemView.findViewById<TextView>(R.id.text_item_category)

                textItemName.text = item.name
                textItemCategory.text = item.category.displayName

                // Load image
                if (item.imagePath.isNotEmpty()) {
                    imageItem.load(File(item.imagePath)) {
                        crossfade(true)
                        placeholder(R.drawable.ic_camera_black_24dp)
                        error(R.drawable.ic_camera_black_24dp)
                    }
                } else {
                    imageItem.setImageResource(R.drawable.ic_camera_black_24dp)
                }

                containerItems.addView(itemView)
            }

            // Save button
            btnSave.setOnClickListener {
                showSaveOutfitDialog(suggestion)
            }

            binding.containerOutfits.addView(outfitCard)
        }
    }

    private fun showSaveOutfitDialog(outfit: OutfitSuggestion) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_save_outfit, null)
        val editText = dialogView.findViewById<TextInputEditText>(R.id.edit_outfit_name)

        // Generate default name
        val defaultName = "Outfit ${System.currentTimeMillis() / 1000}"
        editText.setText(defaultName)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Save Outfit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = editText.text?.toString()?.trim()
                if (!name.isNullOrEmpty()) {
                    viewModel.saveOutfit(outfit, name)
                    Toast.makeText(
                        requireContext(),
                        "Outfit saved successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
