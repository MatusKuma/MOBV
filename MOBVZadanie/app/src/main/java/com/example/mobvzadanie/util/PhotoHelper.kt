package com.example.mobvzadanie.util

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import java.io.File

class PhotoHelper {

    fun launchGallery(pickMediaLauncher: ActivityResultLauncher<PickVisualMediaRequest>) {
        val mimeType = "image/jpeg"
        pickMediaLauncher.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.SingleMimeType(mimeType)
            )
        )
    }

    fun inputStreamToFile(fragment: Fragment, uri: Uri): File? {
        val resolver = fragment.requireContext().contentResolver
        resolver.openInputStream(uri)?.use { inputStream ->
            val file = File(fragment.requireContext().filesDir, "photo_copied.jpg")
            file.outputStream().use { out -> inputStream.copyTo(out) }
            return file
        }
        return null
    }
}