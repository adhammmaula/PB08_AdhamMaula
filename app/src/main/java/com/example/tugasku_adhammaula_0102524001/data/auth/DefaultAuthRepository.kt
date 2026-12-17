package com.example.tugasku_adhammaula_0102524001.data.auth

import com.example.tugasku_adhammaula_0102524001.ui.auth.AuthState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class DefaultAuthRepository : AuthRepository {

    private val _authStateStream = MutableStateFlow<AuthState>(AuthState.SignedOut)
    override val authStateStream: StateFlow<AuthState> = _authStateStream.asStateFlow()

    override suspend fun signIn(username: String, password: String): Result<UserSession> {
        _authStateStream.value = AuthState.Loading
        delay(800) // Simulasi network latency

        if (username.isBlank() || password.isBlank()) {
            val errorMsg = "Username dan password tidak boleh kosong."
            _authStateStream.value = AuthState.Error(errorMsg)
            return Result.failure(IllegalArgumentException(errorMsg))
        }

        if (password.length < 4) {
            val errorMsg = "Password minimal harus 4 karakter."
            _authStateStream.value = AuthState.Error(errorMsg)
            return Result.failure(IllegalArgumentException(errorMsg))
        }

        val generatedToken = "sec_token_" + UUID.randomUUID().toString().take(12)
        val email = "${username.lowercase().replace(" ", ".")}@student.uai.ac.id"
        val userSession = UserSession(
            username = username.trim(),
            email = email,
            token = generatedToken,
            isExpired = false
        )

        _authStateStream.value = AuthState.SignedIn(userSession)
        return Result.success(userSession)
    }

    override suspend fun signOut() {
        _authStateStream.value = AuthState.Loading
        delay(400)
        _authStateStream.value = AuthState.SignedOut
    }

    override suspend fun simulateSessionExpiry() {
        _authStateStream.value = AuthState.Error("Sesi Anda telah kadaluarsa (HTTP 401 Unauthorized). Silakan login kembali.")
        delay(1200)
        _authStateStream.value = AuthState.SignedOut
    }
}
