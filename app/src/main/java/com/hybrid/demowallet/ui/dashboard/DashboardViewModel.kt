package com.hybrid.demowallet.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hybrid.demowallet.domain.repository.AuthRepository
import com.hybrid.demowallet.domain.repository.WalletRepository
import com.hybrid.demowallet.ui.common.state.DashboardUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val walletRepository: WalletRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val _loggedOutEvent = MutableSharedFlow<Unit>()
    val loggedOutEvent: SharedFlow<Unit> = _loggedOutEvent.asSharedFlow()

    val uiState: StateFlow<DashboardUiState> = combine(
        walletRepository.observeAccounts(),
        _isRefreshing,
        _errorMessage
    ) { accounts, isRefreshing, errorMessage ->
        when {
            isRefreshing && accounts.isEmpty() -> DashboardUiState.Loading
            errorMessage != null && accounts.isEmpty() -> DashboardUiState.Error(errorMessage)
            accounts.isEmpty() -> DashboardUiState.Empty
            else -> DashboardUiState.Success(accounts)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState.Loading
    )

    init {
        loadAccounts()
    }

    fun loadAccounts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            walletRepository.refreshWalletData()
                .onFailure { err ->
                    _errorMessage.value = err.message ?: "Unable to load wallet accounts."
                }
            _isRefreshing.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loggedOutEvent.emit(Unit)
        }
    }
}
