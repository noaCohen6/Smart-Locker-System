package com.example.smartlockersystem.Dialogs

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlockersystem.R
import com.example.smartlockersystem.adapters.LockerUnitAdapter
import com.example.smartlockersystem.models.Locker
import com.example.smartlockersystem.models.LockerBlock
import com.example.smartlockersystem.network.RetrofitClient
import com.example.smartlockersystem.serverData.CommandRequest
import com.example.smartlockersystem.ui.rental.CurrentReservationViewModel
import com.example.smartlockersystem.utils.CurrentUserStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class LockerUnitListDialog : DialogFragment() {

    companion object {
        private const val TAG = "LockerDialog"
    }

    var lockers: List<Locker> = emptyList()
    var selectedBlock: LockerBlock? = null
    private lateinit var adapter: LockerUnitAdapter
    var viewModel: CurrentReservationViewModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: lockers size=${lockers.size}")
        return inflater.inflate(R.layout.dialog_lockers_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(TAG, "onViewCreated: setting up RecyclerView with ${lockers.size} items")
        if (lockers.isEmpty()) {
            Toast.makeText(requireContext(), "No lockers available", Toast.LENGTH_SHORT).show()
        }
        viewModel = CurrentReservationViewModel(requireActivity().application)

        adapter = LockerUnitAdapter(lockers) { locker ->
            reserveLocker(locker)
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvLockerUnits)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun reserveLocker(locker: Locker) {
        val block = selectedBlock ?: return
        val user = CurrentUserStore.loadUser(requireContext())
            ?: return showToast("User not found")

        lifecycleScope.launch {
            try {
                if (hasActiveReservations(user.email)) {
                    showToast("You already have an active reservation. Please complete or cancel it before making a new one.")
                    return@launch
                }

                createNewReservation(locker, block, user.email)

            } catch (e: Exception) {
                Log.e(TAG, "Error in reserveLocker", e)
                showToast("Failed to check existing reservations: ${e.localizedMessage}")
            }
        }
    }

    private suspend fun hasActiveReservations(userEmail: String): Boolean {
        return try {
            val reservedReservations = getActiveReservationsByStatus(userEmail, "reserved")
            if (reservedReservations.isNotEmpty()) {
                Log.d(TAG, "Found ${reservedReservations.size} reserved reservations")
                return true
            }

            val activeReservations = getActiveReservationsByStatus(userEmail, "active")
            if (activeReservations.isNotEmpty()) {
                Log.d(TAG, "Found ${activeReservations.size} active reservations")
                return true
            }

            Log.d(TAG, "No active or reserved reservations found")
            false

        } catch (e: Exception) {
            Log.e(TAG, "Error checking active reservations", e)
            true
        }
    }

    private suspend fun getActiveReservationsByStatus(userEmail: String, status: String): List<Map<String, Any>> {
        val invokedBy = mapOf(
            "userId" to mapOf(
                "email" to userEmail,
                "systemID" to "2025b.Eden.Mendler"
            )
        )

        val request = CommandRequest(
            command = "getreservationsbystatus",
            targetObject = mapOf("id" to mapOf(
                "objectId" to "*",
                "systemID" to "2025b.Eden.Mendler"
            )),
            invokedBy = invokedBy,
            commandAttributes = mapOf(
                "email" to userEmail,
                "systemID" to "2025b.Eden.Mendler",
                "status" to status
            )
        )

        val rawBody = RetrofitClient.apiService.invokeCommandRaw(request)
        val rawJson = rawBody.string()
        Log.d(TAG, "getActiveReservationsByStatus($status) RAW JSON:\n$rawJson")

        val listOfMaps: List<Map<String, Any>> =
            Gson().fromJson(rawJson, object : TypeToken<List<Map<String, Any>>>() {}.type)

        Log.d(TAG, "Found ${listOfMaps.size} reservations with status: $status")
        return listOfMaps
    }

    private suspend fun createNewReservation(locker: Locker, block: LockerBlock, userEmail: String) {
        val invokedBy = mapOf(
            "userId" to mapOf(
                "email" to userEmail,
                "systemID" to "2025b.Eden.Mendler"
            )
        )

        val now = LocalDateTime.now()
        val time = now.format(DateTimeFormatter.ofPattern("HH:mm"))
        val date = now.format(DateTimeFormatter.ISO_LOCAL_DATE)

        val attrs = mapOf(
            "type" to "reservation",
            "alias" to "Reservation for Locker #${locker.number}",
            "status" to "reserved",
            "active" to true,
            "objectDetails" to mapOf(
                "reservationTime" to time,
                "reservationDate" to date,
                "duration" to "",                // start empty
                "lockerSize" to locker.size,
                "lockerNumber" to locker.number.toString(),
                "blockName" to block.name,
                "address" to block.address,
                "lockerId" to locker.id
            )
        )

        val request = CommandRequest(
            command = "create",
            targetObject = emptyMap(),
            invokedBy = invokedBy,
            commandAttributes = attrs
        )

        try {
            RetrofitClient.apiService.invokeCommandRaw(request)
            viewModel?.updateLockerStatus(locker.id, locker.number.toString(), "occupied",false)
            showToast("Reservation successful!")
            dismiss()
        } catch (e: Exception) {
            showToast("Reservation failed: ${e.localizedMessage}")
        }
    }

    private fun showToast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}