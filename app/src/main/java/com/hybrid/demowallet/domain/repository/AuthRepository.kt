package com.hybrid.demowallet.domain.repository

interface AuthRepository {
    fun isLoggedIn(): Boolean
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun logout()
}
