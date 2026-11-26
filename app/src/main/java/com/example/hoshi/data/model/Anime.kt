package com.example.hoshi.data.model

import java.util.Locale

/**
 * App models: the "clean" data the screens use (they never see the API DTOs).
 *
 *  - Anime: what each list row shows (main screen and favorites).
 *  - AnimeDetail: everything the detail screen shows. It's also what gets saved in SQLite.
 */

/** One row of the list: poster (Picasso), title and score. */
data class Anime(
    val id: String,
    val title: String,
    val posterUrl: String,  // Small image for the list
    val score: Double?      // From 0 to 10. null = the API has no score
)

/** Full anime information for the detail screen. */
data class AnimeDetail(
    val id: String,
    val title: String,
    val posterUrl: String,   // Small image (used by the favorites list)
    val imageHdUrl: String,  // HD image for the detail
    val score: Double?,
    val synopsis: String,
    val genres: List<String>,
    val episodes: Int?,      // null = unknown (e.g. it's still airing)
    val status: String       // Already readable: "Finished airing", "Currently airing"...
)

/** Converts the score to text with one decimal ("8.4"), or "N/A" if there's no score. Used by the list and the detail. */
fun Double?.toScoreText(): String =
    if (this == null) "N/A" else String.format(Locale.US, "%.1f", this)
