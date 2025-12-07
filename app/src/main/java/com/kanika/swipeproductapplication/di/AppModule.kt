package com.kanika.swipeproductapplication.di

import android.app.Application
import androidx.room.Room
import com.google.gson.GsonBuilder
import com.kanika.swipeproductapplication.data.local.ProductDatabase
import com.kanika.swipeproductapplication.data.remote.SwipeApiService
import com.kanika.swipeproductapplication.data.repository.ProductRepository
import com.kanika.swipeproductapplication.data.worker.KoinWorkerFactory
import com.kanika.swipeproductapplication.util.NetworkMonitor
import com.kanika.swipeproductapplication.viewmodel.AddProductViewModel
import com.kanika.swipeproductapplication.viewmodel.ProductListViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidApplication
import org.koin.androidx.viewmodel.dsl.viewModel // <-- Correct import for viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Base URL for the assignment API
private const val BASE_URL = "https://app.getswipe.in/api/public/"

val appModule = module {

    // --- 1. Networking (Retrofit) ---

    // Logging Interceptor
    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY // Useful for debugging
        }
    }

    // OkHttpClient
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    // Retrofit Instance
    single<Retrofit> { // Explicitly define type for clarity
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
    }

    // API Service
    single<SwipeApiService> { get<Retrofit>().create(SwipeApiService::class.java) }

    // --- 2. Local Database (Room) ---

    // Database Instance
    single<ProductDatabase> { provideDatabase(androidApplication()) }

    // DAO access
    single { get<ProductDatabase>().productDao() }
    single { get<ProductDatabase>().pendingProductDao() }

    // --- 3. Repositories & Workers ---

    // Product Repository
    single<ProductRepository> {
        ProductRepository(
            apiService = get(),
            productDao = get(),
            pendingProductDao = get()
        )
    }

    // Network Monitor (Injected using androidApplication() which Koin handles)
    single<NetworkMonitor> { NetworkMonitor(androidApplication()) }

    // Koin Worker Factory (Fixes the "Cannot infer type" error by specifying <KoinWorkerFactory>)
    single<KoinWorkerFactory> {
        KoinWorkerFactory(
            repository = get() // Injects ProductRepository
        )
    }

    // --- 4. ViewModels (Requires 'org.koin.androidx.viewmodel.dsl.viewModel' import) ---

    // --- 4. ViewModels ---

    viewModel {
        ProductListViewModel(
            // FIX: Explicitly specify the type to retrieve using get<ProductRepository>()
            repository = get<ProductRepository>()
        )
    }

    viewModel {
        AddProductViewModel(
            application = androidApplication(),
            repository = get<ProductRepository>() // (Ensure this is also explicit if needed)
        )
    }
}


// Private function to create the Room database
private fun provideDatabase(app: Application): ProductDatabase {
    return Room.databaseBuilder(
        app,
        ProductDatabase::class.java,
        "product_database"
    ).build()
}