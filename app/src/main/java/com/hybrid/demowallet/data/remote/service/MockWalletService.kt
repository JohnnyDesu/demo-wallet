package com.hybrid.demowallet.data.remote.service

import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.TransactionType
import com.hybrid.demowallet.domain.model.WalletAccount
import kotlinx.coroutines.delay
import java.math.BigDecimal
import java.util.UUID
import java.util.concurrent.TimeUnit

class InvalidCredentialsException : Exception("Invalid username or password.")

data class RemoteWalletSnapshot(
    val accounts: List<WalletAccount>,
    val transactions: List<Transaction>
)

class MockWalletService(
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {

    suspend fun authenticate(username: String, password: String): String {
        delay(SIMULATED_NETWORK_DELAY_MS)
        if (username.equals(DEMO_USERNAME, ignoreCase = true) && password == DEMO_PASSWORD) {
            // Return an opaque session token; never store or echo the password
            return "session_${UUID.randomUUID()}"
        }
        throw InvalidCredentialsException()
    }

    suspend fun fetchWalletSnapshot(): RemoteWalletSnapshot {
        delay(SIMULATED_NETWORK_DELAY_MS)
        val now = clockMillis()

        val accounts = listOf(
            WalletAccount(
                id = "acc_usd",
                name = "USD Account",
                currencyCode = "USD",
                balance = BigDecimal("12450.00")
            ),
            WalletAccount(
                id = "acc_eur",
                name = "EUR Account",
                currencyCode = "EUR",
                balance = BigDecimal("4820.00")
            ),
            WalletAccount(
                id = "acc_sgd",
                name = "SGD Account",
                currencyCode = "SGD",
                balance = BigDecimal("8250.00")
            )
        )

        val transactions = listOf(
            // USD Account (3 within 30 days matching spec example + 1 older than 30 days)
            tx("usd_1", "acc_usd", "Payment - Cloud Hosting", "120.00", TransactionType.PAYMENT, daysAgo(now, 2), "12450.00"),
            tx("usd_2", "acc_usd", "Deposit - Client Invoice", "500.00", TransactionType.DEPOSIT, daysAgo(now, 5), "12570.00"),
            tx("usd_3", "acc_usd", "Payment - Office Supplies", "80.00", TransactionType.PAYMENT, daysAgo(now, 9), "12070.00"),
            tx("usd_old", "acc_usd", "Deposit - Prior Month Wire", "1500.00", TransactionType.DEPOSIT, daysAgo(now, 42), "12150.00"),

            // EUR Account (2 within 30 days + 1 older than 30 days)
            tx("eur_1", "acc_eur", "Payment - Rail Pass", "65.00", TransactionType.PAYMENT, daysAgo(now, 3), "4820.00"),
            tx("eur_2", "acc_eur", "Deposit - Consulting Fee", "885.00", TransactionType.DEPOSIT, daysAgo(now, 14), "4885.00"),
            tx("eur_old", "acc_eur", "Payment - Hotel Booking", "320.00", TransactionType.PAYMENT, daysAgo(now, 45), "4000.00"),

            // SGD Account (3 within 30 days)
            tx("sgd_1", "acc_sgd", "Deposit - Dividend Payout", "250.00", TransactionType.DEPOSIT, daysAgo(now, 1), "8250.00"),
            tx("sgd_2", "acc_sgd", "Payment - Utility Bill", "140.00", TransactionType.PAYMENT, daysAgo(now, 11), "8000.00"),
            tx("sgd_3", "acc_sgd", "Payment - Coworking Pass", "360.00", TransactionType.PAYMENT, daysAgo(now, 21), "8140.00")
        )

        return RemoteWalletSnapshot(accounts = accounts, transactions = transactions)
    }

    private fun daysAgo(nowMillis: Long, days: Long): Long =
        nowMillis - TimeUnit.DAYS.toMillis(days)

    private fun tx(
        id: String,
        accountId: String,
        description: String,
        amount: String,
        type: TransactionType,
        timestampMillis: Long,
        balanceAfter: String
    ) = Transaction(
        id = id,
        accountId = accountId,
        description = description,
        amount = BigDecimal(amount),
        type = type,
        timestampMillis = timestampMillis,
        balanceAfter = BigDecimal(balanceAfter)
    )

    companion object {
        private const val SIMULATED_NETWORK_DELAY_MS = 450L
        private const val DEMO_USERNAME = "demo@example.com"
        private const val DEMO_PASSWORD = "password123"
    }
}