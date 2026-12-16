package com.example.rateyourbook.data.remote

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenManager: com.example.rateyourbook.data.local.TokenManager
) {

    suspend fun login(login: String, password: String): AuthResponse {
        val response = authApi.login(
            LoginRequest(login, password)
        )

        tokenManager.saveToken(response.access_token)
        tokenManager.saveRefreshToken(response.refresh_token)

        return response
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): AuthResponse {
        val response = authApi.register(
            RegisterRequest(username, email, password)
        )

        tokenManager.saveToken(response.access_token)
        tokenManager.saveRefreshToken(response.refresh_token)

        return response
    }

    suspend fun refreshToken(): AuthResponse {
        val refreshToken = tokenManager.getRefreshToken()
            ?: throw IllegalStateException("Refresh token lipsă")

        val response = authApi.refreshToken("Bearer $refreshToken")

        if (!response.isSuccessful || response.body() == null) {
            throw Exception("Nu s-a putut reînnoi token-ul")
        }

        val authResponse = response.body()!!

        tokenManager.saveToken(authResponse.access_token)
        tokenManager.saveRefreshToken(authResponse.refresh_token)

        return authResponse
    }

    fun logout() {
        tokenManager.clearToken()
    }
}