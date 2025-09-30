package com.example.smartlockersystem.network

import com.example.smartlockersystem.serverData.CommandRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.ResponseBody

suspend inline fun <reified T> ApiService.invokeCommandGeneric(
    request: CommandRequest
): List<T> {
    val body: ResponseBody = invokeCommandRaw(request)
    val json = body.string()

    return Gson().fromJson(
        json,
        object : TypeToken<List<T>>() {}.type
    )
}