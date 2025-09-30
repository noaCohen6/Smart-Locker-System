package com.example.smartlockersystem.ui.mainMap

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartlockersystem.Dialogs.LockerUnitListDialog
import com.example.smartlockersystem.adapters.LockerBlockAdapter
import com.example.smartlockersystem.databinding.FragmentMapBinding
import com.example.smartlockersystem.models.LockerBlock
import com.example.smartlockersystem.utils.CurrentUserStore
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private lateinit var mapViewModel: MapViewModel
    private var googleMap: GoogleMap? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var adapter: LockerBlockAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        mapViewModel = ViewModelProvider(this)[MapViewModel::class.java]
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d("MapFragment", "onViewCreated called")

        binding.mapView.onCreate(savedInstanceState)
        binding.mapView.getMapAsync(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        adapter = LockerBlockAdapter(
            emptyList(),
            onBlockClick = { block ->
                googleMap?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(block.latitude, block.longitude),
                        15f
                    )
                )
            },
            onLockerClick = { block ->
                Log.d("MapFragment", "Opening dialog for block: ${block.id} with ${block.lockers.size} lockers")
                LockerUnitListDialog().apply {
                    lockers = block.lockers
                    selectedBlock = block
                }.show(parentFragmentManager, "locker_list")
            }
        )
        binding.recyclerViewEvents.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = this@MapFragment.adapter
        }

        mapViewModel.userLocation.observe(viewLifecycleOwner) { latLng ->
            Log.d("MapFragment", "Observed userLocation: $latLng")
            val user = CurrentUserStore.loadUser(requireContext())
            if (user != null) {
                mapViewModel.fetchNearbyLockers(
                    latLng.latitude,
                    latLng.longitude,
                    user.email,
                    "2025b.Eden.Mendler"
                )
            } else {
                Log.w("MapFragment", "No user in prefs to fetch lockers")
            }
        }

        mapViewModel.nearbyLockers.observe(viewLifecycleOwner) { blocks ->
            Log.d("MapFragment", "nearbyLockers updated: ${blocks.size} blocks")
            adapter.updateList(blocks)
            showLockerMarkers(blocks)
        }

        mapViewModel.address.observe(viewLifecycleOwner) {
            Log.d("MapFragment", "Address updated: $it")
            binding.tvAddress.text = it
        }

        binding.searchBar.setOnClickListener { showAddressSearchDialog() }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        Log.d("MapFragment", "onMapReady called")
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            map.isMyLocationEnabled = true
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    location?.let {
                        val latLng = LatLng(it.latitude, it.longitude)
                        Log.d("MapFragment", "GPS location: $latLng")
                        mapViewModel.setUserLocation(latLng)
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                    } ?: run {
                        Toast.makeText(
                            requireContext(),
                            "Unable to fetch location",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(
                        requireContext(),
                        "Error getting location",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        } else {
            Toast.makeText(
                requireContext(),
                "Location permission not granted",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showAddressSearchDialog() {
        val input = EditText(requireContext()).apply {
            hint = "Enter address"
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            isFocusable = true
            isFocusableInTouchMode = true
        }
        Log.d("MapFragment", "showAddressSearchDialog called")
        AlertDialog.Builder(requireContext())
            .setTitle("Search Address")
            .setView(input)
            .setPositiveButton("Search") { _, _ ->
                val query = input.text.toString().trim()
                Log.d("MapFragment", "Searching address: '$query'")
                if (query.isNotEmpty()) geocodeAndFetch(query)
            }
            .setNegativeButton("Cancel", null)
            .show().apply {
                window?.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                )
            }
    }

    private fun geocodeAndFetch(query: String) {
        Log.d("MapFragment", "geocodeAndFetch: $query")
        val results = Geocoder(requireContext())
            .getFromLocationName(query, 1)
        if (!results.isNullOrEmpty()) {
            val addr = results[0]
            val latLng = LatLng(addr.latitude, addr.longitude)
            Log.d("MapFragment", "Geocoded '$query' to $latLng")
            binding.tvAddress.text = addr.getAddressLine(0)
            googleMap?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(latLng, 15f)
            )
            mapViewModel.setSearchAddress(addr.getAddressLine(0))
            mapViewModel.setUserLocation(latLng)
        } else {
            Toast.makeText(
                requireContext(),
                "Location not found",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showLockerMarkers(blocks: List<LockerBlock>) {
        googleMap?.clear()
        blocks.forEach { block ->
            googleMap?.addMarker(
                MarkerOptions()
                    .position(LatLng(block.latitude, block.longitude))
                    .title(block.name)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.mapView.onDestroy()
        _binding = null
    }
}