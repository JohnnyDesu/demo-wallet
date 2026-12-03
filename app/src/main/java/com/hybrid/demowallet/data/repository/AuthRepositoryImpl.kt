package com.hybrid.demowallet.data.repository

import com.hybrid.demowallet.data.local.SessionManager
import com.hybrid.demowallet.data.local.WalletDao
import com.hybrid.demowallet.data.remote.service.MockWalletService
import com.hybrid.demowallet.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val remoteService: MockWalletService,
    private val sessionManager: SessionManager,
    private val walletDao: WalletDao
) : AuthRepository {

    override fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    override suspend fun login(username: String, password: String): Result<Unit> = runCatching {
        val token = remoteService.authenticate(username, password)
        sessionManager.saveAuthToken(token)
    }

    override suspend fun logout() {
        sessionManager.clearSession()
        walletDao.clearAll()
    }
}
