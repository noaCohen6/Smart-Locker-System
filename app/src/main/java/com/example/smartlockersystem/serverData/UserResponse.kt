package com.example.smartlockersystem.serverData

import com.google.gson.annotations.SerializedName

data class UserResponse(
    @SerializedName("userId")   val userID: UserIdDto,
    @SerializedName("role")     val role: String,
    @SerializedName("username") val username: UsernameDto,
    @SerializedName("avatar")   val avatar: String
)

data class UserIdDto(
    @SerializedName("email")    val email: String,
    @SerializedName("systemID") val systemId: String
)

data class UsernameDto(
    @SerializedName("first") val first: String,
    @SerializedName("last")  val last: String
)
