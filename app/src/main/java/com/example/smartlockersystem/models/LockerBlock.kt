package com.example.smartlockersystem.models

data class LockerBlock(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val availableCount: Int,
    val lockers: List<Locker>
)
