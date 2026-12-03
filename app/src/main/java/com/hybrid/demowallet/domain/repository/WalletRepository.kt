package com.hybrid.demowallet.domain.repository

import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.WalletAccount
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    fun observeAccounts(): Flow<List<WalletAccount>>
    suspend fun refreshWalletData(): Result<Unit>
    suspend fun getAccountById(accountId: String): WalletAccount?
    fun observeTransactions(accountId: String): Flow<List<Transaction>>
}
