package com.hybrid.demowallet.ui.common.state

import com.hybrid.demowallet.domain.model.WalletAccount

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(val accounts: List<WalletAccount>) : DashboardUiState
    data object Empty : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}