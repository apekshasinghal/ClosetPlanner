package com.apk.closetplanner.ui.reflow

import android.Manifest
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.load
import com.apk.closetplanner.R
import com.apk.closetplanner.data.model.*
import com.apk.closetplanner.databinding.FragmentReflowBinding
import com.apk.closetplanner.ui.additem.ImagePickerBottomSheet
import com.apk.closetplanner.utils.ImagePickerHelper
import com.apk.closetplanner.utils.ImageUtils
import com.apk.closetplanner.utils.PermissionHelper
import kotlinx.coroutines.launch
import java.io.File

class ReflowFragment : Fragment() {

    private var _binding: FragmentReflowBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ReflowViewModel
    private lateinit var imagePickerHelper: ImagePickerHelper
    private lateinit var permissionHelper: PermissionHelper

    private var selectedImageUri: Uri? = null
    private var savedImagePath: String? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            showImagePickerBottomSheet()
        } else {
            Toast.makeText(requireContext(), R.string.permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[ReflowViewModel::class.java]

        imagePickerHelper = ImagePickerHelper(this) { uri ->
            uri?.let {
                selectedImageUri = it
                displaySelectedImage(it)
            }
        }

        permissionHelper = PermissionHelper(this, permissionLauncher)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReflowBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        setupClickListeners()

        // Show bottom sheet only if no image is selected (but it's optional now)
        if (selectedImageUri == null && savedInstanceState == null) {
            // Show bottom sheet but allow dismissal - image is now optional
            showImagePickerBottomSheet()
        }

        // Set placeholder image if none selected
        if (selectedImageUri == null) {
            binding.imageViewSelected.setImageResource(R.drawable.ic_camera_black_24dp)
            binding.btnChangeImage.text = "Add Image (Optional)"
        }
    }

    private fun showImagePickerBottomSheet() {
        val bottomSheet = ImagePickerBottomSheet.newInstance(
            onCameraClick = {
                if (PermissionHelper.hasCameraPermission(requireContext())) {
                    imagePickerHelper.takePhoto(requireContext())
                } else {
                    permissionHelper.requestCameraPermission(
                        onGranted = { imagePickerHelper.takePhoto(requireContext()) },
                        onDenied = {
                            Toast.makeText(requireContext(), R.string.camera_permission_required, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            },
            onGalleryClick = {
                if (PermissionHelper.hasStoragePermission(requireContext())) {
                    imagePickerHelper.pickFromGallery()
                } else {
                    permissionHelper.requestStoragePermission(
                        onGranted = { imagePickerHelper.pickFromGallery() },
                        onDenied = {
                            Toast.makeText(requireContext(), R.string.storage_permission_required, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        )
        bottomSheet.show(childFragmentManager, "ImagePickerBottomSheet")
    }

    private fun displaySelectedImage(uri: Uri) {
        binding.imageViewSelected.load(uri) {
            crossfade(true)
        }
        binding.btnChangeImage.text = "Change Image"
    }

    private fun setupDropdowns() {
        // Category dropdown
        val categories = Category.values().map { it.displayName }
        binding.actvCategory.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        )

        binding.actvCategory.setOnItemClickListener { _, _, position, _ ->
            val selectedCategory = Category.values()[position]
            updateSubCategoryDropdown(selectedCategory)
        }

        // Colors dropdown
        val colors = ClothingColor.values().map { it.displayName }
        binding.actvPrimaryColor.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, colors)
        )

        // Season dropdown
        val seasons = Season.values().map { it.displayName }
        binding.actvSeason.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, seasons)
        )

        // Occasion dropdown
        val occasions = Occasion.values().map { it.displayName }
        binding.actvOccasion.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, occasions)
        )
    }

    private fun updateSubCategoryDropdown(category: Category) {
        val subCategories = SubCategory.forCategory(category).map { it.displayName }
        binding.actvSubCategory.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, subCategories)
        )
        binding.actvSubCategory.setText("", false)
    }

    private fun setupClickListeners() {
        binding.btnChangeImage.setOnClickListener {
            showImagePickerBottomSheet()
        }

        binding.btnSave.setOnClickListener {
            saveClothingItem()
        }
    }

    private fun saveClothingItem() {
        // All fields are optional - get values if provided
        val name = binding.etItemName.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            ?: "Unlabeled Item ${System.currentTimeMillis()}"

        val categoryText = binding.actvCategory.text.toString()
        val category = if (categoryText.isNotEmpty()) {
            Category.values().find { it.displayName == categoryText }
        } else null

        val subCategoryText = binding.actvSubCategory.text.toString()
        val subCategory = if (subCategoryText.isNotEmpty()) {
            SubCategory.values().find { it.displayName == subCategoryText }
        } else null

        val colorText = binding.actvPrimaryColor.text.toString()
        val primaryColor = if (colorText.isNotEmpty()) {
            ClothingColor.values().find { it.displayName == colorText }
        } else null

        val seasonText = binding.actvSeason.text.toString()
        val season = if (seasonText.isNotEmpty()) {
            Season.values().find { it.displayName == seasonText } ?: Season.ALL_SEASON
        } else Season.ALL_SEASON

        val occasionText = binding.actvOccasion.text.toString()
        val occasion = if (occasionText.isNotEmpty()) {
            Occasion.values().find { it.displayName == occasionText } ?: Occasion.ANY
        } else Occasion.ANY

        val brand = binding.etBrand.text?.toString()?.trim()
        val notes = binding.etNotes.text?.toString()?.trim()

        // Show loading state
        binding.btnSave.isEnabled = false
        binding.btnSave.text = "Saving..."

        // Save image and create item
        lifecycleScope.launch {
            try {
                // Save image to internal storage if provided, otherwise use placeholder path
                val imagePath = if (selectedImageUri != null) {
                    ImageUtils.saveImageToInternalStorage(requireContext(), selectedImageUri!!)
                } else {
                    // No image provided - store empty path for batch processing later
                    ""
                }

                if (imagePath != null) {
                    val item = ClothingItem(
                        name = name,
                        imagePath = imagePath,
                        category = category ?: Category.TOPS, // Default for now, will be updated by batch job
                        subCategory = subCategory,
                        primaryColor = primaryColor ?: ClothingColor.BLACK, // Default for now, will be updated by batch job
                        season = season,
                        occasions = listOf(occasion),
                        brand = brand,
                        notes = notes
                    )

                    viewModel.insertItem(item)

                    Toast.makeText(requireContext(), R.string.item_saved, Toast.LENGTH_SHORT).show()

                    // Navigate back to closet
                    findNavController().navigate(R.id.nav_transform)
                } else {
                    Toast.makeText(requireContext(), "Failed to save image", Toast.LENGTH_SHORT).show()
                    binding.btnSave.isEnabled = true
                    binding.btnSave.text = getString(R.string.save)
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSave.isEnabled = true
                binding.btnSave.text = getString(R.string.save)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}