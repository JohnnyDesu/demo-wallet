package com.hybrid.demowallet.ui.common.state

import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.WalletAccount

sealed interface StatementUiState {
    data object Loading : StatementUiState
    data class Success(
        val account: WalletAccount,
        val transactions: List<Transaction>
    ) : StatementUiState
    data class Empty(val account: WalletAccount) : StatementUiState
    data class Error(val message: String) : StatementUiState
}
