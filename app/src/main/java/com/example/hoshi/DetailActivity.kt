package com.example.hoshi

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.hoshi.ui.screen.AnimeDetailScreen
import com.example.hoshi.ui.theme.HoshiTheme
import com.example.hoshi.ui.viewmodel.DetailViewModel

/**
 * Activity for the detail screen, built with Jetpack Compose (no XML).
 *
 * Receives the anime id through the Intent, passes it to the DetailViewModel
 * and draws AnimeDetailScreen with setContent. Without an id, it closes.
 */
class DetailActivity : ComponentActivity() {

    companion object {
        // Key of the value carried in the Intent.
        private const val EXTRA_ANIME_ID = "extra_anime_id"

        /** Creates the Intent to open this screen. Both Fragments use it, so the key lives in one place. */
        fun newIntent(context: Context, animeId: String): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_ANIME_ID, animeId)
    }

    private val viewModel: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge to edge: the HD image is drawn behind the status bar.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        // Without an id there's nothing to show: close the screen.
        val animeId = intent.getStringExtra(EXTRA_ANIME_ID)
        if (animeId == null) {
            finish()
            return
        }
        viewModel.loadAnime(animeId)

        // Compose UI: every time a StateFlow of the ViewModel changes, the screen is redrawn.
        setContent {
            HoshiTheme {
                AnimeDetailScreen(viewModel = viewModel, onBack = { finish() })
            }
        }
    }
}
