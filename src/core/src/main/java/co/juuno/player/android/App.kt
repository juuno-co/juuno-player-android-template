package co.juuno.player.android

import android.app.Application
import co.juuno.player.android.utils.AppLog

class App : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize AppLog for file logging
        AppLog.init(this)
        AppLog.i("App", "Application started")
    }
}