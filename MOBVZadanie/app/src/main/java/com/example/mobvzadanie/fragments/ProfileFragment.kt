package com.example.mobvzadanie.fragments

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mobvzadanie.R
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.databinding.FragmentProfileBinding
import com.example.mobvzadanie.data.api.helper.PhotoHelper
import com.example.mobvzadanie.viewmodels.AuthViewModel
import kotlinx.coroutines.launch
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AuthViewModel
    private lateinit var repository: DataRepository
    private val photoHelper = PhotoHelper()

    // ✅ ActivityResultLauncher registrovaný pred onCreate
    private val pickMediaLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri == null) {
                Toast.makeText(requireContext(), "No photo selected", Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }

            lifecycleScope.launch {
                val file = photoHelper.inputStreamToFile(this@ProfileFragment, uri)
                file?.let { f ->
                    // Zobrazenie fotky
                    Glide.with(this@ProfileFragment)
                        .load(f)
                        .circleCrop()
                        .into(binding.imgProfilePhoto)

                    // Upload fotky na server
                    uploadPhoto(f)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = DataRepository.getInstance(requireContext())
        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(repository) as T
            }
        })[AuthViewModel::class.java]
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        loadUserInfo()

        // Logout
        binding.btnProfileLogout.setOnClickListener {
            viewModel.clear()
            PreferenceData.getInstance().clearData(requireContext())
            findNavController().navigate(R.id.welcomeFragment)
        }

        // Change password
        binding.btnChangePassword.setOnClickListener {
            findNavController().navigate(R.id.changePasswordFragment)
        }

        // Upload photo
        binding.btnUploadPhoto.setOnClickListener {
            val user = PreferenceData.getInstance().getUser(requireContext())
            val token = PreferenceData.getInstance().getAccessToken(requireContext())
            Log.d("TOKEN user", "Access token: ${user?.access}")
            Log.d("access TOKEN", "Access token: ${token.toString()}")
            photoHelper.launchGallery(pickMediaLauncher)
        }
    }

    private fun loadUserInfo() {
        val user = PreferenceData.getInstance().getUser(requireContext())
        user?.let {
            binding.tvProfileUsername.text = it.username
            binding.tvProfileUid.text = it.id
        }

        val photoUrl = PreferenceData.getInstance().getProfilePhoto(requireContext())
        Glide.with(this)
            .load(photoUrl ?: R.drawable.ic_launcher_background)
            .circleCrop()
            .into(binding.imgProfilePhoto)
    }

    private suspend fun uploadPhoto(file: java.io.File) {
        try {
            repository.uploadImage(Uri.fromFile(file))
            PreferenceData.getInstance().saveProfilePhoto(requireContext(), Uri.fromFile(file).toString())
            Toast.makeText(requireContext(), "Photo uploaded successfully", Toast.LENGTH_SHORT).show()
        } catch (ex: Exception) {
            ex.printStackTrace()
            Toast.makeText(requireContext(), "Upload failed: ${ex.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
