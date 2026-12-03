package com.hybrid.demowallet

import android.app.Application
import com.hybrid.demowallet.data.local.SessionManager
import com.hybrid.demowallet.data.local.WalletDatabase
import com.hybrid.demowallet.data.remote.service.MockWalletService
import com.hybrid.demowallet.data.repository.AuthRepositoryImpl
import com.hybrid.demowallet.data.repository.WalletRepositoryImpl
import com.hybrid.demowallet.domain.repository.AuthRepository
import com.hybrid.demowallet.domain.repository.WalletRepository
import com.hybrid.demowallet.domain.usecase.login_usecase.LoginUseCase
import com.hybrid.demowallet.domain.usecase.statement_usecase.GetAccountStatementUseCase

class WalletApp : Application() {

    lateinit var authRepository: AuthRepository
        private set

    lateinit var walletRepository: WalletRepository
        private set

    lateinit var loginUseCase: LoginUseCase
        private set

    lateinit var getAccountStatementUseCase: GetAccountStatementUseCase
        private set

    override fun onCreate() {
        super.onCreate()

        val database = WalletDatabase.getInstance(this)
        val sessionManager = SessionManager(this)
        val mockService = MockWalletService()

        authRepository = AuthRepositoryImpl(
            remoteService = mockService,
            sessionManager = sessionManager,
            walletDao = database.walletDao()
        )

        walletRepository = WalletRepositoryImpl(
            walletDao = database.walletDao(),
            remoteService = mockService
        )

        loginUseCase = LoginUseCase(authRepository)
        getAccountStatementUseCase = GetAccountStatementUseCase(walletRepository)
    }
}
