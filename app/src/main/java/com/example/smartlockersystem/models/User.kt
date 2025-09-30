package com.example.smartlockersystem.models

data class User(
    val id: String,
    var firstName: String,
    var lastName: String,
    var email: String,
    var avatar: String,
    var role: String
)
