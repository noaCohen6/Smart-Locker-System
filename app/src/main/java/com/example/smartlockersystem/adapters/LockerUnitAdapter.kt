package com.example.smartlockersystem.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlockersystem.R
import com.example.smartlockersystem.models.Locker

class LockerUnitAdapter(
    private val items: List<Locker>,
    private val onReserveClicked: (Locker) -> Unit
) : RecyclerView.Adapter<LockerUnitAdapter.ViewHolder>() {

    companion object {
        private const val TAG = "LockerAdapter"
    }

    init {
        Log.d(TAG, "Adapter init with ${items.size} items")
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "getItemCount() = ${items.size}")
        return items.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        Log.d(TAG, "onCreateViewHolder(viewType=$viewType)")
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_locker_unit_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        Log.d(TAG, "onBindViewHolder(position=$position)")
        holder.bind(items[position])
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val numberTv: AppCompatTextView = view.findViewById(R.id.locker_number)
        private val sizeTv:   AppCompatTextView = view.findViewById(R.id.locker_size)
        private val reserveBtn: Button          = view.findViewById(R.id.reserveButton)

        fun bind(unit: Locker) {
            numberTv.text = "Locker number: ${unit.number}"
            sizeTv.text   = "Locker size: ${unit.size}"
            reserveBtn.setOnClickListener {
                Log.d(TAG, "Reserve clicked for locker: ${unit.id}")
                onReserveClicked(unit)
            }
        }
    }
}