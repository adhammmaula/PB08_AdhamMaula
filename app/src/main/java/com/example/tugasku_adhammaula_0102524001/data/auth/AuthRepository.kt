package com.example.tugasku_adhammaula_0102524001.data.auth

import com.example.tugasku_adhammaula_0102524001.ui.auth.AuthState
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authStateStream: StateFlow<AuthState>
    suspend fun signIn(username: String, password: String): Result<UserSession>
    suspend fun signOut()
    suspend fun simulateSessionExpiry()
}
