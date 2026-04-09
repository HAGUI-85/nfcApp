package fr.solutions.sodalite.stickerprinter.domain.entity

/**
 * Represents an authenticated session token.
 *
 * @property value The raw token string used for authorised requests.
 * @property email The email address of the authenticated user.
 */
data class AuthToken(
    val value: String,
    val email: String,
)
