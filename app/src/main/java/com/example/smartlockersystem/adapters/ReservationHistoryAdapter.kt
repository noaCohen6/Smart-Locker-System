package com.example.smartlockersystem.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlockersystem.databinding.ItemPastReservationBinding
import com.example.smartlockersystem.models.Reservation
import com.example.smartlockersystem.utils.ReservationsDiffCallback

class ReservationHistoryAdapter(
    private var reservations: List<Reservation>
) : RecyclerView.Adapter<ReservationHistoryAdapter.ReservationHistoryViewHolder>(){

    inner class ReservationHistoryViewHolder(val binding: ItemPastReservationBinding) :
        RecyclerView.ViewHolder(binding.root){
        fun bind(reservation: Reservation){
            binding.lockerBlockName.text = reservation.blockName
            binding.lockerBlockAddress.text = reservation.address
            binding.reservationDate.text = reservation.reservationDate
            binding.reservationTime.text = reservation.reservationTime
            binding.lockerNumber.text = "Locker #${reservation.lockerNumber}"
            binding.lockerSize.text = "Locker Size: ${reservation.lockerSize}"
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ) = ReservationHistoryViewHolder(
        ItemPastReservationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    )

    override fun onBindViewHolder(
        holder: ReservationHistoryViewHolder,
        position: Int
    ) {
        holder.bind(reservations[position])
    }

    override fun getItemCount() = reservations.size

    fun updateList(newList: List<Reservation>) {
        val diff = DiffUtil.calculateDiff(ReservationsDiffCallback(reservations, newList))
        reservations = newList
        diff.dispatchUpdatesTo(this)
    }
}