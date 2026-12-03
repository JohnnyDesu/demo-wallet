package com.hybrid.demowallet.testutil

import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.WalletAccount
import com.hybrid.demowallet.domain.repository.AuthRepository
import com.hybrid.demowallet.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.collections.filter
import kotlin.collections.find

class FakeAuthRepository(
    initialLoggedIn: Boolean = false
) : AuthRepository {

    private var loggedIn = initialLoggedIn
    var validUsername = "demo@example.com"
    var validPassword = "password123"

    override fun isLoggedIn(): Boolean = loggedIn

    override suspend fun login(username: String, password: String): Result<Unit> {
        return if (username.equals(validUsername, ignoreCase = true) && password == validPassword) {
            loggedIn = true
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Invalid username or password."))
        }
    }

    override suspend fun logout() {
        loggedIn = false
    }
}

class FakeWalletRepository : WalletRepository {

    private val accountsState = MutableStateFlow<List<WalletAccount>>(emptyList())
    private val transactionsState = MutableStateFlow<List<Transaction>>(emptyList())

    var refreshSnapshotAccounts: List<WalletAccount> = emptyList()
    var shouldFailRefresh: Boolean = false

    fun setTransactions(transactions: List<Transaction>) {
        transactionsState.value = transactions
    }

    override fun observeAccounts(): Flow<List<WalletAccount>> = accountsState

    override suspend fun refreshWalletData(): Result<Unit> {
        return if (shouldFailRefresh) {
            Result.failure(RuntimeException("Network unavailable"))
        } else {
            accountsState.value = refreshSnapshotAccounts
            Result.success(Unit)
        }
    }

    override suspend fun getAccountById(accountId: String): WalletAccount? {
        return accountsState.value.find { it.id == accountId }
    }

    override fun observeTransactions(accountId: String): Flow<List<Transaction>> {
        return transactionsState.map { list ->
            list.filter { it.accountId == accountId }
        }
    }
}
