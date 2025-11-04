package com.apk.closetplanner.ui.additem

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.apk.closetplanner.databinding.BottomSheetImagePickerBinding

class ImagePickerBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetImagePickerBinding? = null
    private val binding get() = _binding!!

    private var onCameraSelected: (() -> Unit)? = null
    private var onGallerySelected: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetImagePickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardCamera.setOnClickListener {
            onCameraSelected?.invoke()
            dismiss()
        }

        binding.cardGallery.setOnClickListener {
            onGallerySelected?.invoke()
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(
            onCameraClick: () -> Unit,
            onGalleryClick: () -> Unit
        ): ImagePickerBottomSheet {
            return ImagePickerBottomSheet().apply {
                this.onCameraSelected = onCameraClick
                this.onGallerySelected = onGalleryClick
            }
        }
    }
}
