package dev.klonima.panini2026.app

import android.app.Application
import dev.klonima.panini2026.core.platform.FirebaseBootstrap
import dev.klonima.panini2026.feature.auth.api.AuthApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class PaniniApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()

        FirebaseBootstrap(this).initialize()

        initAppKoin {
            androidLogger(Level.INFO)
            androidContext(this@PaniniApplication)
        }

        // Eagerly sign in so the `panini.currentUserId` provider returns the
        // cached uid synchronously by the time AlbumStore / DuplicatesStore
        // factories resolve.
        appScope.launch {
            runCatching { get<AuthApi>().ensureSignedIn() }
        }
    }
}
