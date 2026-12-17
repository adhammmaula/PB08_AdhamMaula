package com.example.tugasku_adhammaula_0102524001.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasku_adhammaula_0102524001.data.auth.AuthRepository
import com.example.tugasku_adhammaula_0102524001.data.auth.DefaultAuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository = DefaultAuthRepository()
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authStateStream
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AuthState.SignedOut
        )

    fun signIn(username: String, password: String) {
        viewModelScope.launch {
            authRepository.signIn(username, password)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun simulateSessionExpiry() {
        viewModelScope.launch {
            authRepository.simulateSessionExpiry()
        }
    }
}
