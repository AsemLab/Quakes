package com.asemlab.quakes.ui.details

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.asemlab.quakes.BuildConfig
import com.asemlab.quakes.R
import com.asemlab.quakes.databinding.FragmentEventDetailsBinding
import com.asemlab.quakes.utils.AdMobUtils
import com.asemlab.quakes.utils.isNightModeOn
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EventDetailsFragment : Fragment(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private val viewModel by viewModels<EventDetailsViewModel>()
    private val args: EventDetailsFragmentArgs by navArgs()
    private lateinit var binding: FragmentEventDetailsBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEventDetailsBinding.inflate(inflater, container, false)

        with(binding) {
            event = args.event
            backButton.setOnClickListener {
                findNavController().navigateUp()
            }
            loadBannerAd()
//            loadInterstitialAd()
        }

        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
        return binding.root
    }

    private fun loadBannerAd() {
        with(binding.adView) {
            val bannerAd = AdMobUtils.getBannerAd(requireContext())
            addView(bannerAd)
        }
    }

    private fun loadInterstitialAd() {
        AdMobUtils.pollAndShowInterstitialAd(
            requireActivity(), BuildConfig.INTERSTITIAL_ID
        )
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        val latitude = args.event?.coordinates?.get(1)!!
        val longitude = args.event?.coordinates?.get(0)!!
        val zoom = 5f

        val eventPosition = LatLng(latitude, longitude)

        with(map) {
            moveCamera(CameraUpdateFactory.newLatLngZoom(eventPosition, zoom))
            addMarker(MarkerOptions().position(eventPosition))
            if (isNightModeOn()) {
                setMapStyle(
                    MapStyleOptions.loadRawResourceStyle(
                        requireContext().applicationContext,
                        R.raw.map_night_style
                    )
                )
            }
            uiSettings.isMapToolbarEnabled = false
            uiSettings.isMyLocationButtonEnabled = false
            if (ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                LocationServices.getFusedLocationProviderClient(requireContext())
                    .getCurrentLocation(CurrentLocationRequest.Builder().build(), null)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            isMyLocationEnabled = true
                        }
                    }

            }
            setupCompassButton()
        }
    }

    private fun setupCompassButton() {
        val viewGroup = binding.map.findViewById<ViewGroup>("1".toInt()).parent as ViewGroup
        val compassButton = viewGroup.getChildAt(4)
        /* position compass */
        val compRlp = compassButton.layoutParams as RelativeLayout.LayoutParams
        compRlp.addRule(RelativeLayout.ALIGN_PARENT_TOP, 0)
        compRlp.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE)
        compRlp.setMargins(0, 240, 240, 0)
        compassButton.layoutParams = compRlp
    }

}