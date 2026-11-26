package com.example.hoshi.ui.components

import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.BorderStroke
import com.example.hoshi.R
import com.example.hoshi.ui.theme.HoshiTheme
import com.squareup.picasso.Picasso

/**
 * Small, reusable pieces of the detail screen (AnimeDetailScreen uses them).
 * Splitting them keeps the screen file short and lets each piece have its own @Preview.
 */

/**
 * HD anime image. Compose has no built-in image loader, so we reuse Picasso:
 * AndroidView lets us put a classic View (ImageView) inside a Compose screen.
 */
@Composable
fun AnimeImage(imageUrl: String, modifier: Modifier = Modifier) {
    AndroidView(
        // factory: creates the ImageView only once.
        factory = { context ->
            ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = context.getString(R.string.cd_anime_poster)
            }
        },
        // update: runs on creation and every time imageUrl changes.
        update = { imageView ->
            Picasso.get()
                .load(imageUrl.ifBlank { null }) // An empty URL makes Picasso crash: null shows the placeholder
                .placeholder(R.drawable.bg_image_placeholder)
                .error(R.drawable.bg_image_placeholder)
                .fit()        // Resizes the HD image to the size of the view (avoids huge bitmaps in memory)
                .centerCrop()
                .into(imageView)
        },
        // clipToBounds: CENTER_CROP enlarges the image, so it's cut to its box.
        modifier = modifier.clipToBounds()
    )
}

/** Round back button, drawn over the image. */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
            contentColor = MaterialTheme.colorScheme.onBackground
        )
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back)
        )
    }
}

/** Lime pill with the score ("★ 8.4"). */
@Composable
fun ScoreBadge(scoreText: String) {
    Text(
        text = stringResource(R.string.score_format, scoreText),
        color = MaterialTheme.colorScheme.onPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

/**
 * Single favorites button.
 * Not saved -> filled lime button "Add to Favorites". Saved -> outlined button "Remove from Favorites".
 */
@Composable
fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    val modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)

    if (isFavorite) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(text = stringResource(R.string.remove_favorite), fontWeight = FontWeight.Bold)
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(text = stringResource(R.string.add_favorite), fontWeight = FontWeight.Bold)
        }
    }
}

/** Small rounded card with a label and a value (used for "Episodes" and "Status"). */
@Composable
fun InfoCard(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Text(text = value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/**
 * "Genres" section: one violet chip per genre, in a row that scrolls sideways if they don't fit.
 * (Row + horizontalScroll is a stable API; FlowRow was avoided because it's experimental and crashed.)
 */
@Composable
fun GenresSection(genres: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(text = stringResource(R.string.detail_genres))
        if (genres.isEmpty()) {
            Text(
                text = stringResource(R.string.detail_no_genres),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                genres.forEach { genre -> GenreChip(genre) }
            }
        }
    }
}

/** "Synopsis" section with the full text. */
@Composable
fun SynopsisSection(synopsis: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(text = stringResource(R.string.detail_synopsis))
        Text(
            text = synopsis.ifBlank { stringResource(R.string.detail_no_synopsis) },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
        )
    }
}

/** One genre inside a violet pill. Only used in this file. */
@Composable
private fun GenreChip(genre: String) {
    Text(
        text = genre,
        color = MaterialTheme.colorScheme.onSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.secondary, CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

/** Section title ("Genres", "Synopsis"). Only used in this file. */
@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
}

// ---------------- Previews (shown in Android Studio's "Split" / "Design" panel) ----------------

@Preview(showBackground = true, backgroundColor = 0xFF0B0B0F, name = "Genres")
@Composable
private fun GenresSectionPreview() {
    HoshiTheme {
        GenresSection(genres = listOf("Action", "Fantasy", "Drama", "Military", "Shounen"))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0B0F, name = "Favorite button")
@Composable
private fun FavoriteButtonPreview() {
    HoshiTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FavoriteButton(isFavorite = false, onClick = {})
            FavoriteButton(isFavorite = true, onClick = {})
        }
    }
}
