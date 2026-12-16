package com.example.rateyourbook.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/v1/auth/authenticate")
    suspend fun login(
        @Body request: LoginRequest
    ): AuthResponse

    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): AuthResponse

    @POST("api/v1/auth/refresh-token")
    suspend fun refreshToken(
        @retrofit2.http.Header("Authorization") authorization: String
    ): Response<AuthResponse>
}