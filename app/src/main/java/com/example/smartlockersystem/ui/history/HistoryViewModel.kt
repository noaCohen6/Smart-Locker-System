package com.example.smartlockersystem.ui.history

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.smartlockersystem.models.Reservation
import com.example.smartlockersystem.network.RetrofitClient
import com.example.smartlockersystem.serverData.CommandRequest
import com.example.smartlockersystem.utils.CurrentUserStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.time.OffsetDateTime

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "HistoryViewModel"

    private val _reservations = MutableLiveData<List<Reservation>>(emptyList())
    val reservations: LiveData<List<Reservation>> = _reservations

    init {
        loadHistory()
    }

    fun loadHistory() = viewModelScope.launch {
        val user = CurrentUserStore.loadUser(getApplication())
        if (user == null) {
            Log.e(TAG, "loadHistory: no user in store")
            _reservations.postValue(emptyList())
            return@launch
        }

        val request = CommandRequest(
            command = "getreservationsbystatus",
            targetObject = mapOf("id" to mapOf(
                "objectId" to "*",
                "systemID" to "2025b.Eden.Mendler"
            )),
            invokedBy = mapOf("userId" to mapOf(
                "email"    to user.email,
                "systemID" to "2025b.Eden.Mendler"
            )),
            commandAttributes = mapOf(
                "email"  to user.email,
                "systemID" to "2025b.Eden.Mendler",
                "status" to "done"
            )
        )

        try {
            val raw = RetrofitClient.apiService.invokeCommandRaw(request).string()
            Log.d(TAG, "loadHistory RAW JSON:\n$raw")

            val listOfMaps: List<Map<String, Any>> =
                Gson().fromJson(raw, object: TypeToken<List<Map<String,Any>>>(){}.type)

            val mapped = listOfMaps.mapNotNull { m ->
                try {
                    val reservationId = m["reservationId"] as? String ?: return@mapNotNull null
                    val lockerId      = m["lockerId"] as? String ?: return@mapNotNull null
                    val tsString      = m["creationTimestamp"] as? String ?: return@mapNotNull null
                    val creationTimestamp =
                        OffsetDateTime.parse(tsString).toInstant().toEpochMilli()

                    val reservationDate   = m["reservationDate"]   as? String ?: ""
                    val reservationTime   = m["reservationTime"]   as? String ?: ""
                    val duration          = m["duration"]          as? String ?: ""
                    val lockerSize        = m["lockerSize"]        as? String ?: ""
                    val lockerNumber      = m["lockerNumber"]      as? String ?: ""
                    val blockName         = m["blockName"]         as? String ?: ""
                    val address           = m["address"]           as? String ?: ""

                    Reservation(
                        reservationId     = reservationId,
                        lockerId          = lockerId,
                        userEmail         = user.email,
                        blockName         = blockName,
                        address           = address,
                        reservationTime   = reservationTime,
                        reservationDate   = reservationDate,
                        duration          = duration,
                        lockerSize        = lockerSize,
                        lockerNumber      = lockerNumber,
                        creationTimestamp = creationTimestamp
                    )
                } catch (ex: Exception) {
                    Log.e(TAG, "loadHistory: failed mapping entry $m", ex)
                    null
                }
            }

            Log.d(TAG, "loadHistory: mapped ${mapped.size} reservations")
            _reservations.postValue(mapped)

        } catch (e: Exception) {
            Log.e(TAG, "loadHistory failed", e)
            _reservations.postValue(emptyList())
        }
    }
}