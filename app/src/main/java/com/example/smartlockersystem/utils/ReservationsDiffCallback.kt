package com.example.smartlockersystem.utils

import androidx.recyclerview.widget.DiffUtil
import com.example.smartlockersystem.models.Reservation

class ReservationsDiffCallback(
    private val oldList: List<Reservation>,
    private val newList: List<Reservation>
): DiffUtil.Callback() {
    override fun getOldListSize() = oldList.size
    override fun getNewListSize() = newList.size

    override fun areItemsTheSame(oldPos: Int, newPos: Int) =
        oldList[oldPos].reservationId == newList[newPos].reservationId

    override fun areContentsTheSame(oldPos: Int, newPos: Int) =
        oldList[oldPos] == newList[newPos]
}