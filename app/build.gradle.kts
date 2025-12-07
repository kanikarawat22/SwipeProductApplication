plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    // CORRECTED: Use the alias from libs.versions.toml
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.kanika.swipeproductapplication"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.kanika.swipeproductapplication"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // --- Existing dependencies from your libs.versions.toml ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.material3)
    implementation(libs.androidx.foundation)

    // --- Test ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // -------------------------------
    // FIXES & EXTRA DEPENDENCIES
    // -------------------------------

    // 1. **REQUIRED FIX:** For ConstraintLayout in activity_splash.xml
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // 2. **REQUIRED FIX:** For AppCompatActivity (used by SplashActivity.kt)
    implementation("androidx.appcompat:appcompat:1.6.1")

    // 3. Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // 4. Retrofit, OkHttp, GSON
    val retrofitVersion = "2.9.0"
    val okhttpVersion = "4.12.0"
    implementation("com.squareup.retrofit2:retrofit:$retrofitVersion")
    implementation("com.squareup.retrofit2:converter-gson:$retrofitVersion")
    implementation("com.squareup.okhttp3:okhttp:$okhttpVersion")
    implementation("com.squareup.okhttp3:logging-interceptor:$okhttpVersion")

    // 5. Coil for images
    implementation("io.coil-kt:coil-compose:2.6.0")

    // 6. Koin for dependency injection
    val koinVersion = "3.5.3"
    implementation("io.insert-koin:koin-core:$koinVersion")
    implementation("io.insert-koin:koin-android:$koinVersion")
    implementation("io.insert-koin:koin-androidx-compose:$koinVersion")

    // 7. Room Database (KSP Compiler)
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // In build.gradle.kts (app)
    implementation("androidx.media3:media3-exoplayer:1.2.1") // Or the latest stable version
    implementation("androidx.media3:media3-ui:1.2.1")

    // 8. Compose Material Icons
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")

    // 9. WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")


    // ❌ REMOVED: core-splashscreen is no longer needed since we use a custom Activity
    // implementation("androidx.core:core-splashscreen:1.0.1")
}