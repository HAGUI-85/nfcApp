package fr.solutions.sodalite.stickerprinter.domain.usecase

import fr.solutions.sodalite.stickerprinter.domain.entity.AuthToken
import fr.solutions.sodalite.stickerprinter.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LoginUseCaseTest {

    private val fakeRepository = object : AuthRepository {
        override suspend fun login(email: String, password: String): AuthToken {
            require(email == "test@test" && password == "test1234!") { "Invalid credentials" }
            return AuthToken(value = "token-123", email = email)
        }

        override suspend fun isAuthenticated(): Boolean = false
        override suspend fun logout() = Unit
    }

    private val useCase = LoginUseCase(fakeRepository)

    @Test
    fun `invoke returns token for valid credentials`() = runTest {
        val token = useCase("test@test", "test1234!")
        assertEquals("token-123", token.value)
        assertEquals("test@test", token.email)
    }

    @Test
    fun `invoke throws for wrong password`() = runTest {
        assertFailsWith<IllegalArgumentException> {
            useCase("test@test", "wrong")
        }
    }

    @Test
    fun `invoke throws for wrong email`() = runTest {
        assertFailsWith<IllegalArgumentException> {
            useCase("other@test", "test1234!")
        }
    }
}
