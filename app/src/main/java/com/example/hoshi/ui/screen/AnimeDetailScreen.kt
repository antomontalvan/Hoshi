package com.example.hoshi.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.hoshi.R
import com.example.hoshi.data.model.AnimeDetail
import com.example.hoshi.data.model.toScoreText
import com.example.hoshi.ui.components.AnimeImage
import com.example.hoshi.ui.components.BackButton
import com.example.hoshi.ui.components.FavoriteButton
import com.example.hoshi.ui.components.GenresSection
import com.example.hoshi.ui.components.InfoCard
import com.example.hoshi.ui.components.ScoreBadge
import com.example.hoshi.ui.components.SynopsisSection
import com.example.hoshi.ui.viewmodel.DetailViewModel

/**
 * Detail screen (Jetpack Compose).
 *
 * Observes the DetailViewModel's StateFlows and decides what to show:
 * a loading indicator, the anime, or an error message.
 * It shows what the assignment asks for: HD image, full synopsis, genres, episodes and airing status.
 */
@Composable
fun AnimeDetailScreen(viewModel: DetailViewModel, onBack: () -> Unit) {
    // collectAsState(): every time a StateFlow changes, Compose redraws this screen.
    val anime by viewModel.anime.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // Local copies: Kotlin can't smart cast properties delegated with "by".
        val currentAnime = anime
        val currentMessage = message

        when {
            isLoading -> CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            currentAnime != null -> AnimeDetailContent(
                anime = currentAnime,
                isFavorite = isFavorite,
                onToggleFavorite = { viewModel.toggleFavorite() }
            )
            currentMessage != null -> Text(
                text = currentMessage,
                modifier = Modifier.padding(24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        // The back button is always visible, over everything (top left corner).
        BackButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(12.dp)
        )
    }
}

/** Anime content: HD image on top, then title, score, button, info, genres and synopsis. */
@Composable
fun AnimeDetailContent(anime: AnimeDetail, isFavorite: Boolean, onToggleFavorite: () -> Unit) {
    // verticalScroll: the whole screen scrolls (the synopsis can be long).
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        HeaderImage(imageUrl = anime.imageHdUrl)

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = anime.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            ScoreBadge(scoreText = anime.score.toScoreText())
            FavoriteButton(isFavorite = isFavorite, onClick = onToggleFavorite)

            // Episodes and airing status, side by side.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoCard(
                    label = stringResource(R.string.detail_episodes),
                    value = anime.episodes?.toString() ?: stringResource(R.string.detail_unknown),
                    valueColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    label = stringResource(R.string.detail_status),
                    value = anime.status,
                    valueColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            GenresSection(genres = anime.genres)
            SynopsisSection(synopsis = anime.synopsis)
        }
    }
}

/** HD image with a gradient at the bottom that fades into the background (the text reads better). */
@Composable
private fun HeaderImage(imageUrl: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(460.dp)
    ) {
        AnimeImage(imageUrl = imageUrl, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.5f to Color.Transparent,
                        1f to MaterialTheme.colorScheme.background
                    )
                )
        )
    }
}
