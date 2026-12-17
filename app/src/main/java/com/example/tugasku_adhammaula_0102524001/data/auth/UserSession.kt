package com.example.tugasku_adhammaula_0102524001.data.auth

data class UserSession(
    val username: String,
    val email: String,
    val token: String,
    val isExpired: Boolean = false
)
