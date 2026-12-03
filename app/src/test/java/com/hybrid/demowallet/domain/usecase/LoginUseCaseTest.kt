package com.hybrid.demowallet.domain.usecase

import com.hybrid.demowallet.domain.usecase.login_usecase.LoginResult
import com.hybrid.demowallet.domain.usecase.login_usecase.LoginUseCase
import com.hybrid.demowallet.testutil.FakeAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        authRepository = FakeAuthRepository()
        loginUseCase = LoginUseCase(authRepository)
    }

    @Test
    fun `login succeeds with valid credentials and trims whitespace`() = runTest {
        val result = loginUseCase("  demo@example.com  ", "password123")

        assertEquals(LoginResult.Success, result)
        assertTrue(authRepository.isLoggedIn())
    }

    @Test
    fun `login fails with AuthError when password is wrong`() = runTest {
        val result = loginUseCase("demo@example.com", "wrong_password")

        assertTrue(result is LoginResult.AuthError)
        assertFalse(authRepository.isLoggedIn())
    }

    @Test
    fun `login returns ValidationError when username is empty or blank`() = runTest {
        val result = loginUseCase("   ", "password123")

        assertTrue(result is LoginResult.ValidationError)
        assertFalse(authRepository.isLoggedIn())
    }

    @Test
    fun `login returns ValidationError when password is empty`() = runTest {
        val result = loginUseCase("demo@example.com", "")

        assertTrue(result is LoginResult.ValidationError)
        assertFalse(authRepository.isLoggedIn())
    }
}
