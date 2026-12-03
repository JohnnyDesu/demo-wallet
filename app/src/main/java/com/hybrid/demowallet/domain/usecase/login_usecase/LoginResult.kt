package com.hybrid.demowallet.domain.usecase.login_usecase

sealed interface LoginResult {
    data object Success : LoginResult
    data class ValidationError(val message: String) : LoginResult
    data class AuthError(val message: String) : LoginResult
}
