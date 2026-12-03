package com.hybrid.demowallet.domain.usecase

import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.TransactionType
import com.hybrid.demowallet.domain.usecase.statement_usecase.GetAccountStatementUseCase
import com.hybrid.demowallet.testutil.FakeWalletRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.util.concurrent.TimeUnit

class GetAccountStatementUseCaseTest {

    private val fixedNowMillis = 1_785_600_000_000L // Fixed reference timestamp
    private lateinit var walletRepository: FakeWalletRepository
    private lateinit var getStatementUseCase: GetAccountStatementUseCase

    @Before
    fun setUp() {
        walletRepository = FakeWalletRepository()
        getStatementUseCase = GetAccountStatementUseCase(
            walletRepository = walletRepository,
            clockMillis = { fixedNowMillis }
        )
    }

    @Test
    fun `excludes transactions older than 30 days and includes 30-day boundary`() = runTest {
        val recentTx = createTx(id = "tx_recent", daysAgo = 5)
        val exactBoundaryTx = createTx(id = "tx_boundary", daysAgo = 30)
        val expiredTx = createTx(id = "tx_old", daysAgo = 31)

        walletRepository.setTransactions(listOf(recentTx, exactBoundaryTx, expiredTx))

        val statement = getStatementUseCase(accountId = "acc_usd").first()

        assertEquals(listOf("tx_recent", "tx_boundary"), statement.map { it.id })
    }

    @Test
    fun `orders transactions from newest to oldest`() = runTest {
        val tenDaysAgo = createTx(id = "tx_10d", daysAgo = 10)
        val oneDayAgo = createTx(id = "tx_1d", daysAgo = 1)
        val twentyDaysAgo = createTx(id = "tx_20d", daysAgo = 20)

        // Insert out of chronological order
        walletRepository.setTransactions(listOf(tenDaysAgo, oneDayAgo, twentyDaysAgo))

        val statement = getStatementUseCase(accountId = "acc_usd").first()

        assertEquals(listOf("tx_1d", "tx_10d", "tx_20d"), statement.map { it.id })
    }

    @Test
    fun `returns only transactions belonging to selected account`() = runTest {
        val usdTx = createTx(id = "tx_usd", accountId = "acc_usd", daysAgo = 2)
        val eurTx = createTx(id = "tx_eur", accountId = "acc_eur", daysAgo = 1)

        walletRepository.setTransactions(listOf(usdTx, eurTx))

        val statement = getStatementUseCase(accountId = "acc_usd").first()

        assertEquals(listOf("tx_usd"), statement.map { it.id })
    }

    private fun createTx(
        id: String,
        accountId: String = "acc_usd",
        daysAgo: Long
    ) = Transaction(
        id = id,
        accountId = accountId,
        description = "Sample Transaction",
        amount = BigDecimal("100.00"),
        type = TransactionType.PAYMENT,
        timestampMillis = fixedNowMillis - TimeUnit.DAYS.toMillis(daysAgo),
        balanceAfter = BigDecimal("900.00")
    )
}
