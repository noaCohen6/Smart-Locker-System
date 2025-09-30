package com.example.smartlockersystem.network

import com.example.smartlockersystem.serverData.CommandRequest
import com.example.smartlockersystem.serverData.UserRequest
import com.example.smartlockersystem.serverData.UserResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("ambient-intelligence/users/login/{systemID}/{userEmail}")
    suspend fun loginUser(
        @Path("systemID") systemId: String,
        @Path("userEmail") userEmail: String
    ): UserResponse

    @POST("ambient-intelligence/users")
    suspend fun registerUser(@Body request: UserRequest): Response<UserResponse>

    @PUT("ambient-intelligence/users/{systemID}/{userEmail}")
    suspend fun updateUser(
        @Path("systemID")   systemID:   String,
        @Path("userEmail")  userEmail:  String,
        @Body               request:    UserRequest
    ): Response<ResponseBody>

    @POST("ambient-intelligence/commands")
    suspend fun invokeCommandRaw(
        @Body request: CommandRequest
    ): ResponseBody

}

