package com.example.smartlockersystem.repository

import com.example.smartlockersystem.network.RetrofitClient
import com.example.smartlockersystem.serverData.UserRequest
import com.example.smartlockersystem.serverData.UserResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Response

class UserRepository {
    private val api = RetrofitClient.apiService

    suspend fun fetchUser(systemId: String, email: String): UserResponse =
        withContext(Dispatchers.IO) {
            api.loginUser(systemId, email)
        }

    suspend fun registerUser(request: UserRequest): Response<UserResponse> =
        withContext(Dispatchers.IO) {
            api.registerUser(request)
        }

    suspend fun updateUser(systemId: String, email: String, request: UserRequest): Response<ResponseBody> =
        withContext(Dispatchers.IO) {
            api.updateUser(systemId, email, request)
        }
}