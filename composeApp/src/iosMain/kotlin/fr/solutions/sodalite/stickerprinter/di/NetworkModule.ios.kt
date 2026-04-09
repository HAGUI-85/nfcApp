package fr.solutions.sodalite.stickerprinter.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * iOS-specific [HttpClient] using the Darwin (URLSession) engine.
 * Configured with WebSocket support and JSON content negotiation.
 */
actual fun createHttpClient(): HttpClient = HttpClient(Darwin) {
    install(WebSockets)
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}
