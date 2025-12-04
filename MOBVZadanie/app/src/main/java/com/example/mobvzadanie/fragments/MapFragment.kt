package com.example.mobvzadanie.fragments

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.R
import com.example.mobvzadanie.db.entities.UserEntity
import com.example.mobvzadanie.databinding.FragmentMapBinding
import com.example.mobvzadanie.viewmodels.MapViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.mapbox.android.gestures.MoveGestureDetector
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.gestures.OnMoveListener
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.toCameraOptions
import kotlin.random.Random

class MapFragment : Fragment(R.layout.fragment_map) {

    private lateinit var binding: FragmentMapBinding
    private lateinit var mapViewModel: MapViewModel
    private var lastLocation: Point? = null
    private lateinit var userAnnotationManager: PointAnnotationManager
    private var userAnnotations = mutableListOf<PointAnnotationOptions>()
    private var userMovedCamera = false
    private val PERMISSIONS_REQUIRED = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    private val gson = Gson()
    private var savedCamera: CameraOptions? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMapBinding.inflate(inflater, container, false)

        mapViewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MapViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[MapViewModel::class.java]

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.apply { lifecycleOwner = viewLifecycleOwner }

        // Vytvorenie PointAnnotationManager
        userAnnotationManager = binding.mapView.annotations.createPointAnnotationManager()

        userAnnotationManager.addClickListener { annotation ->

            val userJson = annotation.getData()
            if (userJson != null) {
                val user = gson.fromJson(userJson, UserEntity::class.java)

                // Navigácia cez NavController a predanie argumentov
                val action = MapFragmentDirections.actionMapFragmentToUserDetail(
                    userName = user.name,
                    profileUrl = "https://upload.mcomputing.eu/${user.photo}",
                    profileUpdated = user.updated
                )
                findNavController().navigate(action)
            }

            true
        }

        binding.mapView.getMapboxMap().loadStyleUri(Style.Companion.MAPBOX_STREETS) {
            if(savedCamera != null) {
                binding.mapView.getMapboxMap().setCamera(savedCamera!!)
            } else {
                initMap()
            }
        }

        mapViewModel.users.observe(viewLifecycleOwner) { users ->
            Log.d("MapFragment", "Observed users: $users")
            users?.let { showUserAnnotations(it) }
        }

        mapViewModel.updateResult.observe(viewLifecycleOwner) {
            if (it.isNotEmpty()) {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.myLocation.setOnClickListener {
            if (hasPermissions(requireContext())) {
                lastLocation?.let { refreshLocation(it) }
            } else {
                requestPermissions(PERMISSIONS_REQUIRED, 123)
            }
        }
    }

    private fun initMap() {
        binding.mapView.getMapboxMap().setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(14.3539484, 49.8001304))
                .zoom(12.0)
                .build()
        )

        binding.mapView.location.updateSettings {
            enabled = true
            pulsingEnabled = true
        }

        binding.mapView.location.addOnIndicatorPositionChangedListener { point ->
            refreshLocation(point)
        }

        binding.mapView.gestures.addOnMoveListener(object : OnMoveListener {
            override fun onMoveBegin(detector: MoveGestureDetector) {
                userMovedCamera = true
            }
            override fun onMove(detector: MoveGestureDetector) = false
            override fun onMoveEnd(detector: MoveGestureDetector) {}
        })
    }

    private fun refreshLocation(point: Point) {
        lastLocation = point
        if(!userMovedCamera) {
            binding.mapView.getMapboxMap().setCamera(
                CameraOptions.Builder()
                    .center(point)
                    .zoom(14.0)
                    .build()
            )
        }
        Log.d("MapFragment", "Current location: ${point.latitude()}, ${point.longitude()}")
        mapViewModel.setLatLon(point.latitude(), point.longitude())
    }

    private fun showUserAnnotations(users: List<UserEntity>) {
        Log.d("MapFragment", "Showing ${users.size} user annotations")
        userAnnotationManager.deleteAll()
        userAnnotations.clear()

        val centerLat = mapViewModel.lat.value ?: 49.8001304
        val centerLon = mapViewModel.lon.value ?: 14.3539484
        val radiusMeters = mapViewModel.radius.value ?: 100.0

        users.forEach { user ->
            val offsetLat = Random.Default.nextDouble(-radiusMeters / 111000.0, radiusMeters / 111000.0)
            val offsetLon = Random.Default.nextDouble(-radiusMeters / 111000.0, radiusMeters / 111000.0)
            val userPoint = Point.fromLngLat(centerLon + offsetLon, centerLat + offsetLat)

            val photoUrl = if (!user.photo.isNullOrBlank()) {
                if (user.photo.startsWith("http")) user.photo else "https://upload.mcomputing.eu/${user.photo}"
            } else {
                null
            }

            Glide.with(this)
                .asBitmap()
                .load(photoUrl ?: R.drawable.icon_profile)
                .circleCrop()
                .into(object : CustomTarget<Bitmap>(80, 80) {
                    override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                        val jsonData: JsonElement = gson.toJsonTree(user)


                        val annotationOptions = PointAnnotationOptions()
                            .withPoint(userPoint)
                            .withIconImage(resource)
                            .withData(jsonData)

                        userAnnotationManager.create(annotationOptions)
                        userAnnotations.add(annotationOptions)
                        Log.d("MapFragment", "Added annotation for user ${user.name} at $userPoint")
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
        }
    }

    private fun hasPermissions(context: Context) = PERMISSIONS_REQUIRED.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
    override fun onPause() {
        super.onPause()
        savedCamera = binding.mapView.getMapboxMap().cameraState.toCameraOptions()
    }
    override fun onResume() {
        super.onResume()

        // Aktivuj location component
        binding.mapView.location.updateSettings {
            enabled = true
            pulsingEnabled = true
        }

        // Reattach listener, ak treba
        binding.mapView.location.addOnIndicatorPositionChangedListener { point ->
            refreshLocation(point)
        }
    }

}