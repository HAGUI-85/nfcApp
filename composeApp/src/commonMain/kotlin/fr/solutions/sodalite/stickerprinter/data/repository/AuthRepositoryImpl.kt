package fr.solutions.sodalite.stickerprinter.data.repository

import fr.solutions.sodalite.stickerprinter.data.datasource.local.AuthLocalDataSource
import fr.solutions.sodalite.stickerprinter.domain.entity.AuthToken
import fr.solutions.sodalite.stickerprinter.domain.repository.AuthRepository

private const val VALID_EMAIL = "test@test"
private const val VALID_PASSWORD = "test1234!"

/**
 * Concrete implementation of [AuthRepository].
 *
 * Validates credentials against the hard-coded test account and stores
 * the resulting token in [AuthLocalDataSource].
 *
 * @property localDataSource In-memory session token store.
 */
class AuthRepositoryImpl(
    private val localDataSource: AuthLocalDataSource,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthToken {
        require(email == VALID_EMAIL && password == VALID_PASSWORD) {
            "Invalid credentials"
        }
        val token = AuthToken(value = "mock-token-${email.hashCode()}", email = email)
        localDataSource.saveToken(token.value, token.email)
        return token
    }

    override suspend fun isAuthenticated(): Boolean = localDataSource.hasToken()

    override suspend fun logout() = localDataSource.clearToken()
}
