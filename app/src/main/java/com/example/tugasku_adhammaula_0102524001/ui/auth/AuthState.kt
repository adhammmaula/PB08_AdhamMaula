package com.example.tugasku_adhammaula_0102524001.ui.auth

import com.example.tugasku_adhammaula_0102524001.data.auth.UserSession

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val user: UserSession) : AuthState
    data class Error(val message: String) : AuthState
}
