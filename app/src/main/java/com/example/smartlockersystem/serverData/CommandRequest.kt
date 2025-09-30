package com.example.smartlockersystem.serverData

data class CommandRequest(
    val command: String,
    val targetObject: Map<String,Any>,
    val invokedBy: Map<String,Any>,
    val commandAttributes: Map<String,Any>
)