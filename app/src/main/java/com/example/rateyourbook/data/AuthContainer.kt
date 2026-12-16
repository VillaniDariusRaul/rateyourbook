package com.example.rateyourbook.data

import android.content.Context
import com.example.rateyourbook.data.local.TokenManager
import com.example.rateyourbook.data.remote.AuthRepository
import com.example.rateyourbook.data.remote.RetrofitClient

object AuthContainer {

    fun provideAuthRepository(context: Context): AuthRepository {
        val tokenManager = TokenManager(context.applicationContext)

        return AuthRepository(
            RetrofitClient.authApi,
            tokenManager
        )
    }
}