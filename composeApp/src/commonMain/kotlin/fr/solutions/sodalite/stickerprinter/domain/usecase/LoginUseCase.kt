package fr.solutions.sodalite.stickerprinter.domain.usecase

import fr.solutions.sodalite.stickerprinter.domain.entity.AuthToken
import fr.solutions.sodalite.stickerprinter.domain.repository.AuthRepository

/**
 * Authenticates a user with email and password credentials.
 *
 * Single responsibility: delegates credential validation and token retrieval
 * to [AuthRepository]. No framework dependency is allowed in this class.
 *
 * @property authRepository The repository handling authentication logic.
 */
class LoginUseCase(private val authRepository: AuthRepository) {

    /**
     * Executes the login operation.
     *
     * @param email The user's email address.
     * @param password The user's plain-text password.
     * @return [AuthToken] on success.
     * @throws IllegalArgumentException if credentials are invalid.
     */
    suspend operator fun invoke(email: String, password: String): AuthToken =
        authRepository.login(email, password)
}
