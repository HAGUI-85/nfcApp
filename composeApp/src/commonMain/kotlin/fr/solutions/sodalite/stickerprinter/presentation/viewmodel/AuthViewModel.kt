package fr.solutions.sodalite.stickerprinter.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.solutions.sodalite.stickerprinter.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the authentication screen.
 *
 * @property email Current value of the email input field.
 * @property password Current value of the password input field.
 * @property isLoading `true` while the login request is in-flight.
 * @property error Error message to display, or `null` if there is none.
 * @property isAuthenticated `true` once login has succeeded.
 */
data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
)

/**
 * ViewModel for the authentication screen.
 *
 * Delegates credential validation to [LoginUseCase] and exposes [uiState]
 * as a [StateFlow] for the UI layer to observe.
 *
 * @property loginUseCase Use case that validates credentials and returns a token.
 */
class AuthViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())

    /** Observed by [fr.solutions.sodalite.stickerprinter.presentation.ui.AuthScreen]. */
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /** Updates the email field in the state. */
    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    /** Updates the password field in the state. */
    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    /** Triggers the login flow using the current [AuthUiState.email] and [AuthUiState.password]. */
    fun login() {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            runCatching { loginUseCase(state.email, state.password) }
                .onSuccess { _uiState.update { it.copy(isLoading = false, isAuthenticated = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Erreur d'authentification") }
                }
        }
    }
}
