package com.example.hoshi

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

/**
 * Splash screen: shows the star, "Hoshi" and the subtitle for a moment and then opens MainActivity.
 * It's the app's launcher Activity (see AndroidManifest.xml).
 */
class SplashActivity : AppCompatActivity() {

    companion object {
        /** How long the splash stays on screen (1.5 seconds). */
        private const val SPLASH_DURATION_MS = 1500L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Handler + Looper.getMainLooper(): runs the code on the main thread after the delay.
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            // finish(): the splash is closed so the back button doesn't return to it.
            finish()
        }, SPLASH_DURATION_MS)
    }
}
