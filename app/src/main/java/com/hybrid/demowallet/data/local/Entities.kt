package com.hybrid.demowallet.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.TransactionType
import com.hybrid.demowallet.domain.model.WalletAccount
import java.math.BigDecimal

@Entity(tableName = "wallet_accounts")
data class WalletAccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val currencyCode: String,
    val balance: String,
    val displayOrder: Int
) {
    fun toDomain(): WalletAccount = WalletAccount(
        id = id,
        name = name,
        currencyCode = currencyCode,
        balance = BigDecimal(balance)
    )
}

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = WalletAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accountId"])]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val description: String,
    val amount: String,
    val type: String,
    val timestampMillis: Long,
    val balanceAfter: String
) {
    fun toDomain(): Transaction = Transaction(
        id = id,
        accountId = accountId,
        description = description,
        amount = BigDecimal(amount),
        type = TransactionType.valueOf(type),
        timestampMillis = timestampMillis,
        balanceAfter = BigDecimal(balanceAfter)
    )
}
