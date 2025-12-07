package com.kanika.swipeproductapplication

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load the custom splash layout
        setContentView(R.layout.activity_splash)

        // Delay for 1.5 seconds (1500 milliseconds)
        Handler(Looper.getMainLooper()).postDelayed({
            // Launch the main application activity
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)

            // Finish this activity so the user cannot go back to the splash screen
            finish()
        }, 1500)
    }
}