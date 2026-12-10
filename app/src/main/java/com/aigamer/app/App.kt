package com.aigamer.app

import android.app.Application

/**
 * Point d'entrée de l'app : installe l'enregistreur de plantages
 * pour tout le processus (activité + services), avant tout le reste.
 */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashReporter.install(this)
    }
}
