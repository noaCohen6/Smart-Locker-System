package com.example.smartlockersystem.models

data class Reservation(
    val reservationId: String,
    val lockerId: String,
    val userEmail: String,
    val blockName: String,
    val address: String,
    val reservationTime: String,
    val reservationDate: String,
    val duration: String,
    val lockerSize: String,
    val lockerNumber: String,
    val creationTimestamp: Long
)
