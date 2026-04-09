package fr.solutions.sodalite.stickerprinter

import android.app.Application
import fr.solutions.sodalite.stickerprinter.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Application entry point.
 *
 * Initialises the Koin dependency injection container with the Android context
 * and all application modules before any Activity is created.
 */
class StickerPrinterApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@StickerPrinterApp)
            modules(appModules)
        }
    }
}
