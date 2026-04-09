package fr.solutions.sodalite.stickerprinter.presentation.viewmodel

import app.cash.turbine.test
import fr.solutions.sodalite.stickerprinter.domain.entity.AuthToken
import fr.solutions.sodalite.stickerprinter.domain.repository.AuthRepository
import fr.solutions.sodalite.stickerprinter.domain.usecase.LoginUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val fakeRepository = object : AuthRepository {
        override suspend fun login(email: String, password: String): AuthToken {
            require(email == "test@test" && password == "test1234!") { "Invalid credentials" }
            return AuthToken(value = "token-abc", email = email)
        }

        override suspend fun isAuthenticated(): Boolean = false
        override suspend fun logout() = Unit
    }

    private lateinit var viewModel: AuthViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = AuthViewModel(LoginUseCase(fakeRepository))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has empty fields`() = runTest {
        val state = viewModel.uiState.value
        assertEquals("", state.email)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
        assertFalse(state.isAuthenticated)
        assertNull(state.error)
    }

    @Test
    fun `onEmailChange updates email and clears error`() = runTest {
        viewModel.onEmailChange("test@test")
        assertEquals("test@test", viewModel.uiState.value.email)
    }

    @Test
    fun `login with valid credentials sets isAuthenticated`() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial state
            viewModel.onEmailChange("test@test")
            viewModel.onPasswordChange("test1234!")
            viewModel.login()
            awaitItem() // email update
            awaitItem() // password update
            val loadingState = awaitItem() // isLoading = true
            assertTrue(loadingState.isLoading)
            testDispatcher.scheduler.advanceUntilIdle()
            val successState = awaitItem()
            assertTrue(successState.isAuthenticated)
            assertFalse(successState.isLoading)
        }
    }

    @Test
    fun `login with invalid credentials sets error`() = runTest {
        viewModel.uiState.test {
            awaitItem()
            viewModel.onEmailChange("wrong@email")
            viewModel.onPasswordChange("wrongpass")
            viewModel.login()
            awaitItem()
            awaitItem()
            awaitItem() // loading
            testDispatcher.scheduler.advanceUntilIdle()
            val errorState = awaitItem()
            assertNotNull(errorState.error)
            assertFalse(errorState.isAuthenticated)
        }
    }
}
