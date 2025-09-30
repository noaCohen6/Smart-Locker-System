package com.example.smartlockersystem.ui.mainMap

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlockersystem.models.Locker
import com.example.smartlockersystem.models.LockerBlock
import com.example.smartlockersystem.network.RetrofitClient
import com.example.smartlockersystem.network.invokeCommandGeneric
import com.example.smartlockersystem.serverData.AvailableLockerBlockDto
import com.example.smartlockersystem.serverData.CommandRequest
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch

class MapViewModel : ViewModel() {

    private val _userLocation = MutableLiveData<LatLng>()
    val userLocation: LiveData<LatLng> = _userLocation

    private val _address = MutableLiveData<String>()
    val address: LiveData<String> = _address

    private val _nearbyLockers = MutableLiveData<List<LockerBlock>>(emptyList())
    val nearbyLockers: LiveData<List<LockerBlock>> = _nearbyLockers

    fun setUserLocation(latLng: LatLng) {
        Log.d("MapViewModel", "setUserLocation: $latLng")
        _userLocation.value = latLng
    }

    fun setSearchAddress(input: String) {
        Log.d("MapViewModel", "setSearchAddress: $input")
        _address.value = input
    }

    fun fetchNearbyLockers(
        latitude: Double,
        longitude: Double,
        userEmail: String,
        userSystemId: String
    ) {
        viewModelScope.launch {
            try {
                Log.d("MapViewModel", "Fetching lockers for lat=$latitude, lon=$longitude, user=$userEmail, systemId=$userSystemId")
                val invokedBy = mapOf("userId" to mapOf(
                    "email" to userEmail,
                    "systemID" to userSystemId
                ))
                val attrs = mapOf(
                    "latitude" to latitude,
                    "longitude" to longitude
                )
                val request = CommandRequest(
                    command = "getavailablelockers",
                    targetObject = emptyMap(),
                    invokedBy = invokedBy,
                    commandAttributes = attrs
                )

                val response: List<AvailableLockerBlockDto> =
                    RetrofitClient.apiService
                        .invokeCommandGeneric(request)

                Log.d("MapViewModel", "Server returned ${response.size} blocks: $response")

                val blocks = response.map { dto ->
                    LockerBlock(
                        id = dto.objectID.id,
                        name = dto.alias,
                        address = dto.objectDetails.address,
                        latitude = dto.objectDetails.latitude,
                        longitude = dto.objectDetails.longitude,
                        availableCount = dto.objectDetails.availableCount,
                        lockers = dto.objectDetails.availableLockers.map { li ->
                            Locker(
                                id     = li.id,
                                number = li.number,
                                size   = li.size,
                                status = "available"
                            )
                        }
                    )
                }

                Log.d("MapViewModel", "Mapped to UI blocks: $blocks")
                _nearbyLockers.postValue(blocks)

            } catch (e: Exception) {
                Log.e("MapViewModel", "fetchNearbyLockers failed", e)
            }
        }
    }
}