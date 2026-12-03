package com.hybrid.demowallet.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.hybrid.demowallet.WalletApp
import com.hybrid.demowallet.ui.auth.AuthViewModel
import com.hybrid.demowallet.ui.dashboard.DashboardViewModel
import com.hybrid.demowallet.ui.statement.StatementViewModel

class WalletViewModelFactory(
    private val app: WalletApp,
    private val accountId: String? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(
                    authRepository = app.authRepository,
                    loginUseCase = app.loginUseCase
                ) as T
            }
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(
                    walletRepository = app.walletRepository,
                    authRepository = app.authRepository
                ) as T
            }
            modelClass.isAssignableFrom(StatementViewModel::class.java) -> {
                val id = requireNotNull(accountId) { "accountId is required for StatementViewModel" }
                StatementViewModel(
                    accountId = id,
                    walletRepository = app.walletRepository,
                    getAccountStatementUseCase = app.getAccountStatementUseCase
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
