package com.apk.closetplanner.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class PermissionHelper(
    private val fragment: Fragment,
    private val permissionLauncher: ActivityResultLauncher<Array<String>>
) {
    fun requestCameraPermission(onGranted: () -> Unit, onDenied: () -> Unit) {
        when {
            hasCameraPermission(fragment.requireContext()) -> {
                onGranted()
            }
            fragment.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                // Show rationale and request again
                requestPermissions(getCameraPermissions(), onGranted, onDenied)
            }
            else -> {
                requestPermissions(getCameraPermissions(), onGranted, onDenied)
            }
        }
    }

    fun requestStoragePermission(onGranted: () -> Unit, onDenied: () -> Unit) {
        when {
            hasStoragePermission(fragment.requireContext()) -> {
                onGranted()
            }
            else -> {
                requestPermissions(getStoragePermissions(), onGranted, onDenied)
            }
        }
    }

    private fun requestPermissions(
        permissions: Array<String>,
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        permissionLauncher.launch(permissions)
    }

    companion object {
        fun hasCameraPermission(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun hasStoragePermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }
        }

        fun getCameraPermissions(): Array<String> {
            return arrayOf(Manifest.permission.CAMERA)
        }

        fun getStoragePermissions(): Array<String> {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }
}
