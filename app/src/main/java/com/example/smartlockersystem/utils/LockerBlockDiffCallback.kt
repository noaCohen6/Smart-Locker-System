package com.example.smartlockersystem.utils

import androidx.recyclerview.widget.DiffUtil
import com.example.smartlockersystem.models.LockerBlock

// LockerBlockDiffCallback.kt
class LockerBlockDiffCallback(
    private val oldList: List<LockerBlock>,
    private val newList: List<LockerBlock>
) : DiffUtil.Callback() {
    override fun getOldListSize() = oldList.size
    override fun getNewListSize() = newList.size

    override fun areItemsTheSame(oldPos: Int, newPos: Int) =
        oldList[oldPos].id == newList[newPos].id

    override fun areContentsTheSame(oldPos: Int, newPos: Int) =
        oldList[oldPos] == newList[newPos]
}
