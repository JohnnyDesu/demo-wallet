package com.hybrid.demowallet.data.remote.response

data class LoginResponse(
    val token: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val accountNumber: String,
    val initialBalance: Double
)
