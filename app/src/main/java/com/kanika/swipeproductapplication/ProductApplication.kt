package com.kanika.swipeproductapplication

import android.app.Application
import androidx.work.Configuration
import com.kanika.swipeproductapplication.data.worker.KoinWorkerFactory
import com.kanika.swipeproductapplication.di.appModule
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ProductApplication : Application(), Configuration.Provider {

    override fun onCreate() {
        super.onCreate()

        // 1. Initialize Koin
        startKoin {
            androidContext(this@ProductApplication)
            // 'appModule' is where you must declare KoinWorkerFactory as a single/factory
            modules(appModule)
        }
    }

    // 2. Override the workManagerConfiguration getter for custom setup
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            // Use the Koin's root context API to retrieve the KoinWorkerFactory.
            // This is the correct way to get a dependency directly from the Application class.
            .setWorkerFactory(getKoin().get<KoinWorkerFactory>())
            .build()
}