package com.example.smartlockersystem.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlockersystem.databinding.ItemLockerBlockCardBinding
import com.example.smartlockersystem.models.LockerBlock
import com.example.smartlockersystem.utils.LockerBlockDiffCallback

class LockerBlockAdapter(
    private var items: List<LockerBlock>,
    private val onBlockClick: (LockerBlock) -> Unit,
    private val onLockerClick: (LockerBlock) -> Unit
) : RecyclerView.Adapter<LockerBlockAdapter.VH>() {

    inner class VH(val binding: ItemLockerBlockCardBinding)
        : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LockerBlock) {
            binding.txtPlaceTitle.text       = item.name
            binding.txtAddressOfLocker.text  = item.address
            binding.txtOpenHours.text        = "Open 24/7"
            binding.root.setOnClickListener { onBlockClick(item) }
            binding.reserveButton.setOnClickListener { onLockerClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemLockerBlockCardBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    fun updateList(newList: List<LockerBlock>) {
        val diff = DiffUtil.calculateDiff(LockerBlockDiffCallback(items, newList))
        items = newList
        diff.dispatchUpdatesTo(this)
    }
}