package com.example.smartlockersystem.models

data class ReservationUi(
    val data:            Reservation,
    var status:          String,
    val reservedUntilMs: Long
)
