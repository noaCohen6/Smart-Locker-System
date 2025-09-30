package com.example.smartlockersystem.serverData

import com.google.gson.annotations.SerializedName

data class AvailableLockerBlockDto(
    @SerializedName("objectID") val objectID: ObjectID,
    val alias: String,
    val objectDetails: ObjectDetails
)

data class ObjectID(
    @SerializedName("id") val id: String,
    @SerializedName("systemID") val systemId: String
)

data class ObjectDetails(
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val availableLockers: List<LockerInfo>,
    val availableCount: Int
)

data class LockerInfo(
    val id: String,
    val number: Int,
    val size: String,
    val status: String
)