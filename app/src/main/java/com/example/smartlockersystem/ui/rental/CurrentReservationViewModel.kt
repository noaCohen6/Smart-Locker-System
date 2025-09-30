package com.example.smartlockersystem.ui.rental

import android.app.Application
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.smartlockersystem.models.Reservation
import com.example.smartlockersystem.models.ReservationUi
import com.example.smartlockersystem.network.RetrofitClient
import com.example.smartlockersystem.network.invokeCommandGeneric
import com.example.smartlockersystem.serverData.CommandRequest
import com.example.smartlockersystem.utils.CurrentUserStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.time.OffsetDateTime

class CurrentReservationViewModel(
    application: Application
) : AndroidViewModel(application) {

    private var lastReservationId: String? = null

    private val TAG = "CurrentReservationVM"
    private val appContext = getApplication<Application>()

    private val _current = MutableLiveData<ReservationUi?>()
    val currentReservation: LiveData<ReservationUi?> = _current

    private val _timeLeft = MutableLiveData<Long>()
    val timeLeftMillis: LiveData<Long> = _timeLeft

    private val _eventToast = MutableLiveData<String>()
    val eventToast: LiveData<String> = _eventToast

    private var timer: CountDownTimer? = null

    init {
        loadReservation()
    }

    fun loadReservation() = viewModelScope.launch {
        Log.d(TAG, "loadReservation: starting")

        val user = CurrentUserStore.loadUser(appContext)
        if (user == null) {
            Log.e(TAG, "loadReservation: no user → clearing")
            _current.postValue(null)
            return@launch
        }

        Log.d(TAG, "loadReservation: trying status=reserved")
        if (fetchAndUse("reserved")) {
            Log.d(TAG, "loadReservation: got RESERVED, stop")
            return@launch
        }

        Log.d(TAG, "loadReservation: trying status=active")
        if (fetchAndUse("active")) {
            Log.d(TAG, "loadReservation: got ACTIVE, stop")
            return@launch
        }

        Log.d(TAG, "loadReservation: no reservations")
        _current.postValue(null)
    }

    private suspend fun fetchAndUse(statusKey: String): Boolean {
        Log.d(TAG, "❯ fetchAndUse($statusKey) start")
        return try {
            val list = fetchReservations(statusKey)
            Log.d(TAG, "fetchAndUse: got ${list.size} for $statusKey")

            if (list.isNotEmpty()) {
                val dto = list.first()
                Log.d(TAG, "fetchAndUse: mapping DTO → $dto")

                // Compute expiration
                val untilMs = dto.creationTimestamp + 60 * 60 * 1000L
                // Compute how many millis remain right now
                val millisLeft = (untilMs - System.currentTimeMillis()).coerceAtLeast(0L)
                Log.d(TAG, "fetchAndUse: untilMs=$untilMs, millisLeft=$millisLeft")

                val ui = ReservationUi(dto, statusKey, untilMs)
                _current.postValue(ui)

                // Only start/refresh a timer if it's a new reservation
                if (statusKey == "reserved" && dto.reservationId != lastReservationId) {
                    lastReservationId = dto.reservationId
                    startTimer(untilMs)
                }

                true
            } else {
                Log.d(TAG, "fetchAndUse: no entries for $statusKey")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "fetchAndUse($statusKey) failed", e)
            false
        }
    }

private suspend fun fetchReservations(status: String): List<Reservation> {
    val user = CurrentUserStore.loadUser(appContext)
    if (user == null) {
        Log.e(TAG, "fetchReservations: no user in store")
        return emptyList()
    }

    val request = CommandRequest(
        command      = "getreservationsbystatus",
        targetObject = mapOf("id" to mapOf(
            "objectId" to "*",
            "systemID" to "2025b.Eden.Mendler"
        )),
        invokedBy    = mapOf("userId" to mapOf(
            "email"    to user.email,
            "systemID" to "2025b.Eden.Mendler"
        )),
        commandAttributes = mapOf(
            "email"    to user.email,
            "systemID" to "2025b.Eden.Mendler",
            "status"   to status
        )
    )

    val rawBody = RetrofitClient.apiService.invokeCommandRaw(request)
    val rawJson = rawBody.string()
    Log.d(TAG, "fetchReservations($status) RAW JSON:\n$rawJson")

    val listOfMaps: List<Map<String, Any>> =
        Gson().fromJson(rawJson, object : TypeToken<List<Map<String, Any>>>() {}.type)

    val mapped = listOfMaps.mapNotNull { m ->
        try {
            val reservationId      = m["reservationId"]   as? String ?: return@mapNotNull null
            val lockerId           = m["lockerId"]        as? String ?: return@mapNotNull null
            val tsString           = m["creationTimestamp"] as? String ?: return@mapNotNull null
            val creationTimestamp  = OffsetDateTime.parse(tsString)
                .toInstant().toEpochMilli()

            val reservationDate    = m["reservationDate"]   as? String ?: ""
            val reservationTime    = m["reservationTime"]   as? String ?: ""
            val duration           = m["duration"]          as? String ?: ""
            val lockerSize         = m["lockerSize"]        as? String ?: ""
            val lockerNumber       = m["lockerNumber"]      as? String ?: ""
            val blockName          = m["blockName"]         as? String ?: ""
            val address            = m["address"]           as? String ?: ""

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
            Log.e(TAG, "fetchReservations: failed mapping entry $m", ex)
            null
        }
    }

    val sorted = mapped.sortedByDescending { it.creationTimestamp }
    Log.d(TAG, "fetchReservations($status) → mapped ${sorted.size} reservations (newest-first)")
    return sorted
}

    private fun startTimer(untilMs: Long) {
        timer?.cancel()
        val millisLeft = (untilMs - System.currentTimeMillis()).coerceAtLeast(0L)
        timer = object : CountDownTimer(millisLeft, 1_000L) {
            override fun onTick(millis: Long) {
                _timeLeft.postValue(millis)
            }

            override fun onFinish() {
                _timeLeft.postValue(0L)
                cancelReservation()
            }
        }.start()
    }

    fun markArrived() = viewModelScope.launch {
        updateServerStatus(_current.value!!.data.reservationId, "active",true)
        timer?.cancel()
        _current.value = _current.value!!.apply { status = "active" }
    }

    fun finishReservation() = viewModelScope.launch {
        val dto = _current.value?.data ?: return@launch
        Log.d(TAG, "finishReservation() DTO = ${dto.lockerId}")
        // Free the locker ensure that the locker is open
        updateLockerStatus(dto.lockerId,dto.lockerNumber, "available",true)
        changeLockerStatus(dto.lockerId)
        // Complete the reservation
        updateServerStatus(dto.reservationId, "done",true)
        timer?.cancel()
        _current.postValue(null)
    }

    fun cancelReservation() = viewModelScope.launch {
        val dto = _current.value?.data ?: return@launch
        updateLockerStatus(dto.lockerId,dto.lockerNumber, "available",false)
        updateServerStatus(dto.reservationId, "done", false) // your existing reservation‐deactivate
        timer?.cancel()
        _current.postValue(null)
    }

    internal suspend fun updateLockerStatus(lockerId: String, lockerNum: String, newStatus: String,isLocked: Boolean) {
        val user = CurrentUserStore.loadUser(appContext) ?: return

        val req = CommandRequest(
            command = "update",
            targetObject = mapOf("id" to mapOf(
                "objectId" to lockerId,
                "systemID" to "2025b.Eden.Mendler"
            )),
            invokedBy = mapOf("userId" to mapOf(
                "email"    to user.email,
                "systemID" to "2025b.Eden.Mendler"
            )),
            commandAttributes = mapOf(
                "type"   to "locker",
                "status" to newStatus,
                "alias" to "Locker #$lockerNum",
                "objectDetails" to mapOf(
                    "isLocked" to isLocked
                )
            )
        )

        Log.d(TAG, "updateLockerStatus($newStatus) JSON = ${Gson().toJson(req)}")
        try {
            RetrofitClient.apiService.invokeCommandGeneric<Any>(req)
            Log.d(TAG, "updateLockerStatus($newStatus) succeeded")
        } catch (e: Exception) {
            Log.e(TAG, "updateLockerStatus($newStatus) failed", e)
        }
    }

    fun changeLockerStatus(scannedLockerId: String) = viewModelScope.launch {
        val user = CurrentUserStore.loadUser(getApplication()) ?: return@launch

        // Build the command
        val req = CommandRequest(
            command      = "changelockerstatus",
            targetObject = mapOf("id" to mapOf(
                "objectId" to scannedLockerId,
                "systemID" to "2025b.Eden.Mendler"
            )),
            invokedBy    = mapOf("userId" to mapOf(
                "email"    to user.email,
                "systemID" to "2025b.Eden.Mendler"
            )),
            commandAttributes = mapOf(
                "reservationId" to currentReservation.value!!.data.reservationId
            )
        )

        try {
            RetrofitClient.apiService.invokeCommandGeneric<Any>(req)
        } catch (e: Exception) {
            _eventToast.postValue("Failed to unlock: ${e.localizedMessage}")
        }
    }

    private suspend fun updateServerStatus(id: String, newStatus: String,newActive: Boolean) {
        val user = CurrentUserStore.loadUser(appContext) ?: return

        val currentUi = _current.value
        val alias = currentUi?.data?.lockerNumber
            ?.let { "Reservation for Locker #$it" }
            ?: "Reservation"

        val req = CommandRequest(
            command = "update",
            targetObject = mapOf(
                "id" to mapOf(
                    "objectId" to id,
                    "systemID" to "2025b.Eden.Mendler"
                )
            ),
            invokedBy = mapOf(
                "userId" to mapOf(
                    "email" to user.email,
                    "systemID" to "2025b.Eden.Mendler"
                )
            ),
            commandAttributes = mapOf(
                "email" to user.email,
                "systemID" to "2025b.Eden.Mendler",
                "type" to "reservation",
                "alias" to alias,
                "status" to newStatus,
                "active" to newActive
            )
        )

        Log.d(TAG, "updateServerStatus() JSON = ${Gson().toJson(req)}")

        try {
            RetrofitClient.apiService.invokeCommandGeneric<Any>(req)
            Log.d(TAG, "updateServerStatus($newStatus) succeeded")
        } catch (e: Exception) {
            Log.e(TAG, "updateServerStatus($newStatus) failed", e)
        }
    }
}