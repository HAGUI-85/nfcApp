package fr.solutions.sodalite.stickerprinter

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform