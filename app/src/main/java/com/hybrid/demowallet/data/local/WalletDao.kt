package com.hybrid.demowallet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {

    @Query("SELECT * FROM wallet_accounts ORDER BY displayOrder ASC")
    fun observeAccounts(): Flow<List<WalletAccountEntity>>

    @Query("SELECT COUNT(*) FROM wallet_accounts")
    suspend fun getAccountCount(): Int

    @Query("SELECT * FROM wallet_accounts WHERE id = :accountId LIMIT 1")
    suspend fun getAccountById(accountId: String): WalletAccountEntity?

    @Query("SELECT * FROM transactions WHERE accountId = :accountId ORDER BY timestampMillis DESC")
    fun observeTransactionsForAccount(accountId: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<WalletAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Query("DELETE FROM wallet_accounts")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceWalletSnapshot(
        accounts: List<WalletAccountEntity>,
        transactions: List<TransactionEntity>
    ) {
        clearAll() // ForeignKey CASCADE automatically clears transactions
        insertAccounts(accounts)
        insertTransactions(transactions)
    }
}
