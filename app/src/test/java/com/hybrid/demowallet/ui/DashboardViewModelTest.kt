package com.hybrid.demowallet.ui

import com.hybrid.demowallet.domain.model.WalletAccount
import com.hybrid.demowallet.testutil.FakeAuthRepository
import com.hybrid.demowallet.testutil.FakeWalletRepository
import com.hybrid.demowallet.testutil.MainDispatcherRule
import com.hybrid.demowallet.ui.common.state.DashboardUiState
import com.hybrid.demowallet.ui.dashboard.DashboardViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `uiState emits Success when repository returns multiple accounts`() = runTest {
        val authRepo = FakeAuthRepository(initialLoggedIn = true)
        val walletRepo = FakeWalletRepository().apply {
            refreshSnapshotAccounts = listOf(
                WalletAccount("acc_usd", "USD Account", "USD", BigDecimal("12450.00")),
                WalletAccount("acc_eur", "EUR Account", "EUR", BigDecimal("4820.00"))
            )
        }

        val viewModel = DashboardViewModel(walletRepo, authRepo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Success)
        assertEquals(2, (state as DashboardUiState.Success).accounts.size)
        collectJob.cancel()
    }

    @Test
    fun `uiState emits Error when refresh fails and cache is empty`() = runTest {
        val authRepo = FakeAuthRepository(initialLoggedIn = true)
        val walletRepo = FakeWalletRepository().apply {
            shouldFailRefresh = true
        }

        val viewModel = DashboardViewModel(walletRepo, authRepo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        assertTrue(viewModel.uiState.value is DashboardUiState.Error)
        collectJob.cancel()
    }

    @Test
    fun `logout clears authentication session`() = runTest {
        val authRepo = FakeAuthRepository(initialLoggedIn = true)
        val walletRepo = FakeWalletRepository()
        val viewModel = DashboardViewModel(walletRepo, authRepo)

        viewModel.logout()

        assertFalse(authRepo.isLoggedIn())
    }
}
