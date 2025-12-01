package com.example.mobvzadanie.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bumptech.glide.Glide
import com.example.mobvzadanie.R
import com.example.mobvzadanie.broadcastReceivers.GeofenceBroadcastReceiver
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.data.api.helper.PhotoHelper
import com.example.mobvzadanie.databinding.FragmentProfileBinding
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.example.mobvzadanie.viewmodels.ProfileViewModel
import com.example.mobvzadanie.workers.MyWorker
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AuthViewModel
    private lateinit var repository: DataRepository
    private lateinit var viewModelGeo: ProfileViewModel
    private val photoHelper = PhotoHelper()
    private val TAG = "ProfileFragment"

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Launchers
    private val pickMediaLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            Toast.makeText(requireContext(), "No photo selected", Toast.LENGTH_SHORT).show()
            Log.d(TAG, "No photo selected")
            return@registerForActivityResult
        }
        Log.d(TAG, "Photo selected: $uri")
        lifecycleScope.launch {
            val file = photoHelper.inputStreamToFile(this@ProfileFragment, uri)
            file?.let { f ->
                Glide.with(this@ProfileFragment).load(f).circleCrop()
                    .into(binding.imgProfilePhoto)
                Log.d(TAG, "Uploading photo: ${f.absolutePath}")
                uploadPhoto(f)
            }
        }
    }

    private val PERMISSIONS_REQUIRED = when {
        Build.VERSION.SDK_INT >= 33 -> { // android 13
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION,
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        Build.VERSION.SDK_INT >= 29 -> { // android 10
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            )
        }
        else -> {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (!isGranted) {
                viewModelGeo.sharingLocation.postValue(false)
            }
        }

    fun hasPermissions(context: Context) = PERMISSIONS_REQUIRED.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        repository = DataRepository.getInstance(requireContext())
        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(repository) as T
            }
        })[AuthViewModel::class.java]

        viewModelGeo = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(repository) as T
            }
        })[ProfileViewModel::class.java]
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        loadUserInfo()

        binding.btnProfileLogout.setOnClickListener {
            Log.d(TAG, "User clicked logout")
            viewModel.clear()
            PreferenceData.getInstance().clearData(requireContext())
            findNavController().navigate(R.id.welcomeFragment)
        }

        binding.btnChangePassword.setOnClickListener {
            Log.d(TAG, "User clicked change password")
            findNavController().navigate(R.id.changePasswordFragment)
        }

        binding.btnUploadPhoto.setOnClickListener {
            Log.d(TAG, "User clicked upload photo")
            photoHelper.launchGallery(pickMediaLauncher)
        }

        binding.btnDeletePhoto.setOnClickListener {
            Log.d(TAG, "User clicked delete photo")
            lifecycleScope.launch {
                val (msg, success) = repository.deleteUserPhoto(requireContext())
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                Log.d(TAG, "Delete photo result: $success, message: $msg")
                if (success) {
                    PreferenceData.getInstance().saveProfilePhoto(requireContext(), "")
                    loadUserInfo()
                }
            }
        }


        viewModelGeo.sharingLocation.postValue(
            PreferenceData.getInstance().getSharing(requireContext())
        )

        viewModelGeo.sharingLocation.observe(viewLifecycleOwner) {
            it?.let {
                if (it) {
                    if (!hasPermissions(requireContext())) {
                        viewModelGeo.sharingLocation.postValue(false)
                        requestPermissionLauncher.launch(
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    } else {
                        PreferenceData.getInstance().putSharing(requireContext(), true)
                    }
                } else {
                    PreferenceData.getInstance().putSharing(requireContext(), false)
                }
            }
        }
    }



    @SuppressLint("MissingPermission")
    private fun setupGeofence(location: Location) {
        val geofencingClient = LocationServices.getGeofencingClient(requireActivity())
        val geofence = Geofence.Builder()
            .setRequestId("my-geofence")
            .setCircularRegion(location.latitude, location.longitude, 100f) // 100m polomer
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()
        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        val intent = Intent(requireActivity(), GeofenceBroadcastReceiver::class.java)
        val geofencePendingIntent =
            PendingIntent.getBroadcast(
                requireActivity(),
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )
        geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent).run {
            addOnSuccessListener {
                // Geofences boli úspešne pridané
                viewModelGeo.updateGeofence(location.latitude, location.longitude, 100.0)
                runWorker()
            }
            addOnFailureListener {
                PreferenceData.getInstance().putSharing(requireContext(), false)
                viewLifecycleOwner.lifecycleScope.launch {
                    viewModelGeo.deleteGeofence()
                }
            }
        }
    }



    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called - loading user info")
        loadUserInfo()
    }

    private fun loadUserInfo() {
        val user = PreferenceData.getInstance().getUser(requireContext())
        user?.let {
            binding.tvProfileUsername.text = it.username
            binding.tvProfileUid.text = it.id
            Log.d(TAG, "Loaded user: ${it.username}, ID: ${it.id}")
        }

        val photoUrl = PreferenceData.getInstance().getProfilePhoto(requireContext())
        Log.d(TAG, "Loading profile photo: $photoUrl")
        Glide.with(this)
            .load(photoUrl?.plus("?t=${System.currentTimeMillis()}") ?: R.drawable.ic_launcher_background)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .circleCrop()
            .into(binding.imgProfilePhoto)
    }

    private suspend fun uploadPhoto(file: File) {
        try {
            val photoUrl = repository.uploadImage(Uri.fromFile(file))
            Log.d(TAG, "Photo uploaded successfully: $photoUrl")
            PreferenceData.getInstance().saveProfilePhoto(requireContext(), photoUrl)
            Glide.with(this)
                .load(photoUrl + "?t=" + System.currentTimeMillis())
                .circleCrop()
                .into(binding.imgProfilePhoto)
            Toast.makeText(requireContext(), "Photo uploaded successfully", Toast.LENGTH_SHORT).show()
        } catch (ex: Exception) {
            ex.printStackTrace()
            Log.e(TAG, "Upload failed: ${ex.message}")
            Toast.makeText(requireContext(), "Upload failed: ${ex.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun runWorker() {
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val repeatingRequest = PeriodicWorkRequestBuilder<MyWorker>(15, TimeUnit.MINUTES, 5, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .addTag("myworker-tag")
            .build()

        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            "myworker",
            ExistingPeriodicWorkPolicy.KEEP,
            repeatingRequest
        )
    }

    private fun cancelWorker() {
        WorkManager.getInstance(requireContext()).cancelUniqueWork("myworker")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
