package com.example.smartlockersystem.serverData

data class UserRequest(
    val username : UsernameDto,
    val email : String,
    val avatar : String,
    val role : String
)
