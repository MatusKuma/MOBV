package com.example.mobvzadanie.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.signature.ObjectKey
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.broadcastReceivers.GeofenceBroadcastReceiver
import com.example.mobvzadanie.util.PhotoHelper
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentProfileBinding
import com.example.mobvzadanie.viewmodels.FeedViewModel
import com.example.mobvzadanie.viewmodels.MapViewModel
import com.example.mobvzadanie.viewmodels.ProfileViewModel
import com.example.mobvzadanie.workers.MyWorker
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.google.android.material.snackbar.Snackbar
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorPositionChangedListener
import com.mapbox.maps.plugin.locationcomponent.location
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit

class ProfileFragment : Fragment(R.layout.fragment_profile) {
    private lateinit var viewModel: ProfileViewModel
    private lateinit var authViewModel: AuthViewModel
    private lateinit var mapViewModel: MapViewModel
    private lateinit var repository: DataRepository
    private var binding: FragmentProfileBinding? = null
    private var lastLocation: Point? = null
    private lateinit var mapView: MapView
    private val photoHelper = PhotoHelper()


    // ---------- PREVENCIU FALOŠNÝCH SPÚŠŤANÍ ----------
    private var firstSharingObserver = true


    private val PERMISSIONS_REQUIRED = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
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

    private val PHOTO_PERMISSIONS = if (Build.VERSION.SDK_INT < 33) {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    } else {
        arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->

            Log.d("ProfileFragment", "Permission callback invoked")

            permissions.forEach { (permission, granted) ->
                Log.d(
                    "ProfileFragment",
                    "Permission result -> $permission : ${if (granted) "GRANTED" else "DENIED"}"
                )
            }

            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            val bgGranted = permissions[Manifest.permission.ACCESS_BACKGROUND_LOCATION] == true

            Log.d("ProfileFragment", "Fine location granted = $fineGranted")
            Log.d("ProfileFragment", "Coarse location granted = $coarseGranted")
            Log.d("ProfileFragment", "Background location granted = $bgGranted")

            // Môžeš sem prípadne spustiť geofence ak sú splnené podmienky
            if (fineGranted) {
                Log.d("ProfileFragment", "All required permissions granted → continuing")
                // napr: enableLocationSharing()
            } else {
                Log.d("ProfileFragment", "Required permissions missing → cannot continue")
            }
        }

    fun hasPermissions(context: Context) = PERMISSIONS_REQUIRED.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
        repository = DataRepository.Companion.getInstance(requireContext())
        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[ProfileViewModel::class.java]

        authViewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[AuthViewModel::class.java]

        mapViewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MapViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[MapViewModel::class.java]

    }

    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            return@registerForActivityResult
        }
        lifecycleScope.launch {
            val file = photoHelper.inputStreamToFile(this@ProfileFragment, uri)
            file?.let { f ->
                Glide.with(this@ProfileFragment).load(f).circleCrop()
                    .into(binding!!.iconProfileLarge)
                uploadPhoto(f)
            }
        }
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentProfileBinding.bind(view).apply {
            lifecycleOwner = viewLifecycleOwner
            model = viewModel
        }

        val localUser = PreferenceData.Companion.getInstance().getUser(requireContext())

        // ak máme ID → tak hneď načítame full user z API (vrátane správnej fotky)
        localUser?.let {
            viewModel.loadUser(it.id)
        }

        observeUser()
        loadUserPhoto()
        setupProfile(binding!!)
        val user = PreferenceData.Companion.getInstance().getUser(requireContext())
        user?.let { viewModel.loadUser(it.id) }

        binding?.apply {
            uploadPhotoBtn.setOnClickListener {
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            binding?.deletePhotoBtn?.setOnClickListener {
                lifecycleScope.launch {
                    // Zavoláme ViewModel na vymazanie
                    viewModel.deletePhoto()

                    // Vymažeme URL z PreferenceData
                    PreferenceData.Companion.getInstance().saveProfilePhoto(requireContext(), "")

                    // Obnovíme ImageView
                    loadUserPhoto()

                    // Refresh feedu
                    val feedViewModel = ViewModelProvider(requireActivity())[FeedViewModel::class.java]
                    feedViewModel.updateItems()
                }
            }

            logoutButton.setOnClickListener {
                PreferenceData.Companion.getInstance().clearData(requireContext())
                PreferenceData.Companion.getInstance().saveProfilePhoto(requireContext(), "")
                viewModel.resetUserResult()
                authViewModel.resetUserResult()
                binding?.iconProfileLarge?.let { imageView ->
                    Glide.with(requireContext()).clear(imageView)
                    imageView.setImageResource(R.drawable.icon_profile)
                }
                findNavController().navigate(R.id.introFragment)
            }

            changePasswordButton.setOnClickListener {
                findNavController().navigate(R.id.changePasswordFragment)
            }
        }

        // Načítaj stav switchu
        viewModel.sharingLocation.postValue(
            PreferenceData.Companion.getInstance().getSharing(requireContext())
        )


        authViewModel.userResult.observe(viewLifecycleOwner) { user ->
            viewModel.updateUserInfo(user) // aktualizuje meno, email a ID vo viewModeli profilu
            val profilePhoto = PreferenceData.Companion.getInstance().getProfilePhoto(requireContext())
            if (!profilePhoto.isNullOrEmpty()) {
                loadUserPhoto() // načíta fotku aktuálneho používateľa
            } else {
                binding?.iconProfileLarge?.setImageResource(R.drawable.icon_profile)
            }
        }


        viewModel.sharingLocation.observe(viewLifecycleOwner) { enabled ->
            if (firstSharingObserver) {
                firstSharingObserver = false
                Log.d("ProfileFragment", "Ignoring first sharingLocation update (initial load)")
                return@observe
            }

            Log.d("ProfileFragment", "sharingLocation CHANGED by USER: $enabled")

            if (enabled == true) {
                PreferenceData.Companion.getInstance().putSharing(requireContext(), true)

                if (!hasPermissions(requireContext())) {
                    requestLocationPermissions()
                    viewModel.sharingLocation.postValue(false)
                    return@observe
                }

                getCurrentLocation()
            } else {
                PreferenceData.Companion.getInstance().putSharing(requireContext(), false)
                lifecycleScope.launch {
                    viewModel.deleteGeofence()
                    cancelWorker()
                }
            }
        }

        mapView = binding!!.map
        onMapReady(true)
    }

    // ------------------ GEOFENCE SETUP --------------------

    @SuppressLint("MissingPermission")
    private fun setupGeofence(location: Location) {
        if (!hasPermissions(requireContext())) {
            Log.e("ProfileFragment", "setupGeofence: missing location permissions, aborting")
            return
        }

        val geofencingClient = LocationServices.getGeofencingClient(requireContext())

        // Použijeme jednotný ID pre geofence
        val geofenceId = "my-geofence"

        val intent = Intent(requireContext(), GeofenceBroadcastReceiver::class.java)
        val geofencePendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Najprv odstránime všetky staré geofences pre tento PendingIntent
        geofencingClient.removeGeofences(geofencePendingIntent)
            .addOnCompleteListener {
                Log.d("ProfileFragment", "Old geofences removed (if existed)")

                // Teraz pridáme nový geofence
                val geofence = Geofence.Builder()
                    .setRequestId(geofenceId)
                    .setCircularRegion(location.latitude, location.longitude, 100f)
                    .setExpirationDuration(Geofence.NEVER_EXPIRE)
                    .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
                    .build()

                val geofencingRequest = GeofencingRequest.Builder()
                    .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                    .addGeofence(geofence)
                    .build()

                geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent)
                    .addOnSuccessListener {
                        Log.d("ProfileFragment", "Geofence successfully added at ${location.latitude}, ${location.longitude}")
                        viewModel.updateGeofence(location.latitude, location.longitude, 100.0)
                        runWorker() // spustenie workeru
                    }
                    .addOnFailureListener { e ->
                        Log.e("ProfileFragment", "Failed to add geofence: ${e.message}")
                        e.printStackTrace()
                        binding?.locationSwitch?.isChecked = false
                        PreferenceData.Companion.getInstance().putSharing(requireContext(), false)
                    }
            }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        if (!hasPermissions(requireContext())) {
            requestPermissionLauncher.launch(PERMISSIONS_REQUIRED)
            return
        }

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                Log.d("ProfileFragment", "Aktuálna poloha: ${location.latitude}, ${location.longitude}")
                if (canUseGeofencing()){
                    setupGeofence(location)
                }
            } else {
                Log.d("ProfileFragment", "Posledná poloha je null")
            }
        }

    }

    // ------------------ WORKER --------------------
    private fun runWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val req = PeriodicWorkRequestBuilder<MyWorker>(1, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .addTag("myworker-tag")
            .build()

        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            "myworker",
            ExistingPeriodicWorkPolicy.UPDATE,
            req
        )
    }

    private fun cancelWorker() {
        WorkManager.getInstance(requireContext()).cancelUniqueWork("myworker")
    }



    private suspend fun uploadPhoto(file: File) {
        try {
            val photoUrl = repository.uploadImage(Uri.fromFile(file))
            PreferenceData.Companion.getInstance().saveProfilePhoto(requireContext(), photoUrl)
            viewModel.updateUserPhotoFromFragment(photoUrl)
            val feedViewModel = ViewModelProvider(requireActivity())[FeedViewModel::class.java]
            feedViewModel.updateItems()
            // obnovíme ImageView
            loadUserPhoto()
        } catch (ex: Exception) {
            Log.e("ProfileFragment", "uploadPhoto failed: ${ex.message}", ex)
        }
    }

    private fun requestLocationPermissions() {
        val missing = PERMISSIONS_REQUIRED.filter {
            ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()

        if (missing.isNotEmpty()) {
            requestPermissionLauncher.launch(missing) // ✅ celé pole
        }
    }

    // ------------------ MAPBOX --------------------
    private fun onMapReady(enabled: Boolean) {
        mapView.getMapboxMap().setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(14.3539484, 49.8001304))
                .zoom(2.0)
                .build()
        )

        mapView.getMapboxMap().loadStyleUri(Style.Companion.MAPBOX_STREETS) {
            if (enabled) {
                initLocationComponent()
                addLocationListeners()
            }
        }
    }

    private fun initLocationComponent() {
        mapView.location.updateSettings {
            enabled = true
            pulsingEnabled = true
        }
    }

    private fun addLocationListeners() {
        mapView.location.addOnIndicatorPositionChangedListener(onIndicator)
    }

    private val onIndicator = OnIndicatorPositionChangedListener {
        refreshLocation(it)
    }

    private fun refreshLocation(point: Point) {
        lastLocation = point
        mapView.getMapboxMap()
            .setCamera(CameraOptions.Builder().center(point).zoom(14.0).build())
    }

    private fun canUseGeofencing(): Boolean {
        val serviceStatus = GoogleApiAvailability.getInstance()
            .isGooglePlayServicesAvailable(requireContext())
        if (serviceStatus != ConnectionResult.SUCCESS) {
            Log.d("ProfileFragment", "Google Play Services unavailable: $serviceStatus")
            return false
        }

        val lm = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!lm.isProviderEnabled(LocationManager.GPS_PROVIDER) && !lm.isProviderEnabled(
                LocationManager.NETWORK_PROVIDER)) {
            Log.d("ProfileFragment", "Location is OFF — cannot add geofence")
            return false
        }

        return true
    }

    private fun loadUserPhoto() {
        val raw = PreferenceData.Companion.getInstance().getProfilePhoto(requireContext()) ?: ""
        val photoUrl = if (raw.startsWith("http")) raw else if (raw.isNotBlank()) "https://upload.mcomputing.eu/$raw" else ""

        if (photoUrl.isNotBlank()) {
            binding?.iconProfileLarge?.let {
                Glide.with(requireContext())
                    .load(photoUrl)
                    .signature(ObjectKey(System.currentTimeMillis())) // force refresh
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .placeholder(R.drawable.icon_profile)
                    .circleCrop()
                    .into(it)
            }
        } else {
            binding?.iconProfileLarge?.setImageResource(R.drawable.icon_profile)
        }
    }
    override fun onResume() {
        super.onResume()
        Log.d("ProfileFragment", "onResume: called, loading user info")
        loadUserPhoto()
    }


    private fun setupProfile(bnd: FragmentProfileBinding) {
        bnd.uploadPhotoBtn.setOnClickListener {
            if (checkPermissions(PHOTO_PERMISSIONS)) {
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } else {
                requestPermissions(PHOTO_PERMISSIONS)
            }
        }
        bnd.deletePhotoBtn.setOnClickListener {
            viewModel.deletePhoto()
        }
        observeProfileResult(bnd)
    }
    private fun observeProfileResult(bnd: FragmentProfileBinding) {
        viewModel.profileResult.observe(viewLifecycleOwner) { result ->
            if (result.isNotEmpty()) {
                Snackbar.make(bnd.root, result, Snackbar.LENGTH_SHORT).show()
            }
        }
    }
    private fun checkPermissions(permissions: Array<String>): Boolean {
        return permissions.all {
            ContextCompat.checkSelfPermission(requireContext(), it) == PackageManager.PERMISSION_GRANTED
        }
    }
    private fun requestPermissions(permissions: Array<String>) {
        requestPermissionLauncher.launch(permissions)
    }

    private fun observeUser() {
        viewModel.userResult.observe(viewLifecycleOwner) { user ->
            if (user != null) {

                // uložíme správnu fotku
                if (!user.photo.isNullOrEmpty()) {
                    PreferenceData.Companion.getInstance().saveProfilePhoto(
                        requireContext(),
                        user.photo
                    )
                }

                // refresh UI
                loadUserPhoto()
                viewModel.updateUserInfo(user)
            }
        }
    }






}