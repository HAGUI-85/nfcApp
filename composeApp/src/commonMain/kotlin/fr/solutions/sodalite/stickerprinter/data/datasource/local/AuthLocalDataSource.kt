package fr.solutions.sodalite.stickerprinter.data.datasource.local

/**
 * In-memory local data source for storing the current session token.
 *
 * In a production app this would be backed by encrypted persistent storage
 * (e.g. DataStore / Keychain). For this project an in-memory store is sufficient.
 */
class AuthLocalDataSource {

    private var token: String? = null
    private var email: String? = null

    /**
     * Persists the session token and associated email.
     *
     * @param tokenValue The raw token string to store.
     * @param userEmail The email of the authenticated user.
     */
    fun saveToken(tokenValue: String, userEmail: String) {
        token = tokenValue
        email = userEmail
    }

    /** Returns the stored token, or `null` if none is saved. */
    fun getToken(): String? = token

    /** Returns the stored email, or `null` if none is saved. */
    fun getEmail(): String? = email

    /** Clears the stored session data. */
    fun clearToken() {
        token = null
        email = null
    }

    /** Returns `true` when a token is currently stored. */
    fun hasToken(): Boolean = token != null
}
