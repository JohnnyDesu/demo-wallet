package com.hybrid.demowallet.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hybrid.demowallet.domain.repository.AuthRepository
import com.hybrid.demowallet.domain.repository.WalletRepository
import com.hybrid.demowallet.domain.usecase.login_usecase.LoginResult
import com.hybrid.demowallet.domain.usecase.login_usecase.LoginUseCase
import com.hybrid.demowallet.ui.common.state.AuthUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    authRepository: AuthRepository,
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(
        if (authRepository.isLoggedIn()) AuthUiState.Authenticated else AuthUiState.Idle
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(username: String, password: String) {
        if (_uiState.value is AuthUiState.Loading) return

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            _uiState.value = when (val result = loginUseCase(username, password)) {
                is LoginResult.Success -> AuthUiState.Authenticated
                is LoginResult.ValidationError -> AuthUiState.Error(result.message)
                is LoginResult.AuthError -> AuthUiState.Error(result.message)
            }
        }
    }
}
