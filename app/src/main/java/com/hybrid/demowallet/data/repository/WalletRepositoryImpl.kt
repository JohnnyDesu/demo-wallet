package com.hybrid.demowallet.data.repository

import com.hybrid.demowallet.data.local.TransactionEntity
import com.hybrid.demowallet.data.local.WalletAccountEntity
import com.hybrid.demowallet.data.local.WalletDao
import com.hybrid.demowallet.data.remote.service.MockWalletService
import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.WalletAccount
import com.hybrid.demowallet.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WalletRepositoryImpl(
    private val walletDao: WalletDao,
    private val remoteService: MockWalletService
) : WalletRepository {

    override fun observeAccounts(): Flow<List<WalletAccount>> {
        return walletDao.observeAccounts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refreshWalletData(): Result<Unit> = runCatching {
        val snapshot = remoteService.fetchWalletSnapshot()

        val accountEntities = snapshot.accounts.mapIndexed { index, account ->
            WalletAccountEntity(
                id = account.id,
                name = account.name,
                currencyCode = account.currencyCode,
                balance = account.balance.toPlainString(),
                displayOrder = index
            )
        }

        val transactionEntities = snapshot.transactions.map { tx ->
            TransactionEntity(
                id = tx.id,
                accountId = tx.accountId,
                description = tx.description,
                amount = tx.amount.toPlainString(),
                type = tx.type.name,
                timestampMillis = tx.timestampMillis,
                balanceAfter = tx.balanceAfter.toPlainString()
            )
        }

        walletDao.replaceWalletSnapshot(accountEntities, transactionEntities)
    }

    override suspend fun getAccountById(accountId: String): WalletAccount? {
        return walletDao.getAccountById(accountId)?.toDomain()
    }

    override fun observeTransactions(accountId: String): Flow<List<Transaction>> {
        return walletDao.observeTransactionsForAccount(accountId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
