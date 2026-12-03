package com.hybrid.demowallet.domain.usecase.statement_usecase

import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class GetAccountStatementUseCase(
    private val walletRepository: WalletRepository,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    operator fun invoke(accountId: String, days: Int = 30): Flow<List<Transaction>> {
        val cutoffMillis = clockMillis() - TimeUnit.DAYS.toMillis(days.toLong())

        return walletRepository.observeTransactions(accountId).map { transactions ->
            transactions
                .filter { it.timestampMillis >= cutoffMillis }
                .sortedByDescending { it.timestampMillis }
        }
    }
}
