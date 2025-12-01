package eu.mcomputing.mobv.mobvzadanie.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException


class PhotoFragment : Fragment(R.layout.fragment_profile) {

    private var binding: FragmentProfileBinding? = null


    val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        // Callback is invoked after the user selects a media item or closes the
        // photo picker.
        if (uri != null) {
            Log.d("PhotoPicker", "Selected URI: $uri")
            changePhoto(uri)
        } else {
            Log.d("PhotoPicker", "No media selected")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)



    }


    fun openGallery() {
        lifecycleScope.launch {
            val mimeType = "image/jpeg"
            pickMedia.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.SingleMimeType(
                        mimeType
                    )
                )
            )
        }
    }

    fun permissionsGranted() {
        openGallery()
    }

    fun permissionsDenied() {
        Toast.makeText(
            requireContext(),
            "Permissions not granted by the user.",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun checkPermissions(ask: Boolean = false): Boolean {
        val check = allPermissionsGranted()
        // Request camera permissions
        Log.d("povolenia", "je $check  ask $ask")
        if (ask && !check) {
            //vyziadajte povolenia REQUIRED_PERMISSIONS od pouzivatela ak ich este nepovolil
        }
        return check
    }


    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS().all {
        ContextCompat.checkSelfPermission(
            requireContext(), it
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun REQUIRED_PERMISSIONS(): Array<String> {

        return if (Build.VERSION.SDK_INT < 33) {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
            ).toTypedArray()
        } else if (Build.VERSION.SDK_INT == 33) {
            listOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
            ).toTypedArray()
        } else {
            listOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            ).toTypedArray()
        }
    }

    fun inputStreamToFile(
        uri: Uri,
    ): File? {
        val resolver = requireContext().applicationContext.contentResolver
        resolver.openInputStream(uri).use { inputStream ->
            var orig = File(requireContext().filesDir, "photo_copied.jpg")
            if (orig.exists()) {
                orig.delete()
            }
            orig = File(requireContext().filesDir, "photo_copied.jpg")

            FileOutputStream(orig).use { fileOutputStream ->
                if (inputStream == null) {
                    Log.d("vybrane", "stream null")
                    return null
                }
                try {
                    Log.d("vybrane", "copied")
                    inputStream.copyTo(fileOutputStream)
                } catch (e: IOException) {
                    e.printStackTrace()
                    return null
                }
            }
            Log.d("vybrane", orig.absolutePath)
            return orig
        }

    }

    private fun changePhoto(file: Uri) {
        inputStreamToFile(file)?.let {
            Log.d("vybrane", "vybrane je $it")
        }

    }
}