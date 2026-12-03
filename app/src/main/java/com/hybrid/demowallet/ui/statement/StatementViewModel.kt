package com.hybrid.demowallet.ui.statement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hybrid.demowallet.domain.repository.WalletRepository
import com.hybrid.demowallet.domain.usecase.statement_usecase.GetAccountStatementUseCase
import com.hybrid.demowallet.ui.common.state.StatementUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class StatementViewModel(
    private val accountId: String,
    private val walletRepository: WalletRepository,
    private val getAccountStatementUseCase: GetAccountStatementUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<StatementUiState>(StatementUiState.Loading)
    val uiState: StateFlow<StatementUiState> = _uiState.asStateFlow()

    init {
        loadStatement()
    }

    private fun loadStatement() {
        viewModelScope.launch {
            _uiState.value = StatementUiState.Loading
            val account = walletRepository.getAccountById(accountId)
            if (account == null) {
                _uiState.value = StatementUiState.Error("Wallet account not found.")
                return@launch
            }

            getAccountStatementUseCase(accountId)
                .catch { err ->
                    _uiState.value = StatementUiState.Error(
                        err.message ?: "Failed to load account statement."
                    )
                }
                .collect { transactions ->
                    _uiState.value = if (transactions.isEmpty()) {
                        StatementUiState.Empty(account)
                    } else {
                        StatementUiState.Success(account, transactions)
                    }
                }
        }
    }
}
