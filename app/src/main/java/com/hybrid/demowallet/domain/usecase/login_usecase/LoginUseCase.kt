package com.hybrid.demowallet.domain.usecase.login_usecase

import com.hybrid.demowallet.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): LoginResult {
        val trimmedUser = username.trim()
        if (trimmedUser.isEmpty() || password.isEmpty()) {
            return LoginResult.ValidationError("Email/username and password cannot be empty.")
        }

        return authRepository.login(trimmedUser, password).fold(
            onSuccess = { LoginResult.Success },
            onFailure = { error ->
                LoginResult.AuthError(error.message ?: "Authentication failed. Please try again.")
            }
        )
    }
}