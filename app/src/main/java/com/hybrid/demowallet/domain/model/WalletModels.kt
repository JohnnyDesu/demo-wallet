package com.hybrid.demowallet.domain.model

import java.math.BigDecimal

data class WalletAccount(
    val id: String,
    val name: String,
    val currencyCode: String,
    val balance: BigDecimal
)

enum class TransactionType {
    DEPOSIT,
    PAYMENT
}

data class Transaction(
    val id: String,
    val accountId: String,
    val description: String,
    val amount: BigDecimal,
    val type: TransactionType,
    val timestampMillis: Long,
    val balanceAfter: BigDecimal
)
