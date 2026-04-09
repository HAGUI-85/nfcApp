package fr.solutions.sodalite.stickerprinter.di

import io.ktor.client.HttpClient

/**
 * Creates the platform-specific [HttpClient] with WebSocket and JSON negotiation plugins.
 * Each platform (`androidMain`, `iosMain`) provides its own engine.
 */
expect fun createHttpClient(): HttpClient
