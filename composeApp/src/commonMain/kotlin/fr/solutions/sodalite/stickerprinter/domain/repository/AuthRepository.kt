package fr.solutions.sodalite.stickerprinter.domain.repository

import fr.solutions.sodalite.stickerprinter.domain.entity.AuthToken

/**
 * Contract for user authentication operations.
 *
 * Implementations must not import Koin, DTOs, or any IO/HTTP/SQL code.
 */
interface AuthRepository {

    /**
     * Authenticates the user with the given credentials.
     *
     * @param email The user's email address.
     * @param password The user's password.
     * @return An [AuthToken] on successful authentication.
     * @throws IllegalArgumentException if credentials are invalid.
     */
    suspend fun login(email: String, password: String): AuthToken

    /**
     * Returns `true` if a valid session token is currently stored locally.
     */
    suspend fun isAuthenticated(): Boolean

    /** Clears the stored session token, effectively logging the user out. */
    suspend fun logout()
}
