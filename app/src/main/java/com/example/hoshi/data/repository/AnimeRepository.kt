package com.example.hoshi.data.repository

import android.content.Context
import com.example.hoshi.data.local.AnimeDbHelper
import com.example.hoshi.data.model.Anime
import com.example.hoshi.data.model.AnimeDetail
import com.example.hoshi.data.remote.KitsuApiService
import com.example.hoshi.data.remote.RetrofitClient
import com.example.hoshi.data.remote.dto.AnimeDto
import com.example.hoshi.data.remote.dto.KitsuDetailResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository pattern: the ONLY entry point to the data for the ViewModels.
 *
 * The ViewModels don't know where the data comes from: internet (Retrofit) or the local database (SQLite).
 * It also converts the API DTOs into the app models (mappers at the end of the file).
 * Everything runs in Dispatchers.IO (threads meant for network and disk) so the screen never freezes.
 */
class AnimeRepository(context: Context) {

    private val api: KitsuApiService = RetrofitClient.apiService
    private val dbHelper = AnimeDbHelper(context.applicationContext)

    // ---------------- Remote (Kitsu API) ----------------

    /** Most popular anime (main screen when nothing is being searched). */
    suspend fun getTopAnime(): List<Anime> =
        withContext(Dispatchers.IO) {
            // .orEmpty(): if "data" is null, an empty list. mapNotNull skips the invalid elements.
            api.getTopAnime().data.orEmpty().mapNotNull { it.toAnime() }
        }

    /** Anime whose name matches the searched text. */
    suspend fun searchAnime(query: String): List<Anime> =
        withContext(Dispatchers.IO) {
            api.searchAnime(query).data.orEmpty().mapNotNull { it.toAnime() }
        }

    /** Full detail of one anime from the API. Returns null if the API sends no data. */
    suspend fun getAnimeDetail(id: String): AnimeDetail? =
        withContext(Dispatchers.IO) {
            api.getAnimeDetail(id).toAnimeDetail()
        }

    // ---------------- Local (SQLite) ----------------

    /** Saved favorites (works without internet). */
    suspend fun getFavorites(): List<Anime> =
        withContext(Dispatchers.IO) { dbHelper.getAllFavorites() }

    /** Full saved anime, or null if it isn't in favorites. */
    suspend fun getFavorite(id: String): AnimeDetail? =
        withContext(Dispatchers.IO) { dbHelper.getFavorite(id) }

    /** Saves the anime. insertFavorite returns -1 when it fails, so "!= -1" means it was saved. */
    suspend fun saveFavorite(anime: AnimeDetail): Boolean =
        withContext(Dispatchers.IO) { dbHelper.insertFavorite(anime) != -1L }

    /** Removes the anime. deleteFavorite returns the deleted rows, so "> 0" means it was removed. */
    suspend fun removeFavorite(id: String): Boolean =
        withContext(Dispatchers.IO) { dbHelper.deleteFavorite(id) > 0 }

    // ---------------- Mappers: DTO (API) -> model (app) ----------------

    /** Converts an API anime into a list row. Returns null if it has no id or title. */
    private fun AnimeDto.toAnime(): Anime? {
        val id = id ?: return null
        val attributes = attributes ?: return null
        val title = attributes.canonicalTitle ?: return null
        return Anime(
            id = id,
            title = title,
            posterUrl = attributes.posterImage?.small.orEmpty(),
            score = toScore(attributes.averageRating)
        )
    }

    /** Converts the detail response into AnimeDetail, taking the genres from "included". */
    private fun KitsuDetailResponse.toAnimeDetail(): AnimeDetail? {
        val anime = data ?: return null
        val id = anime.id ?: return null
        val attributes = anime.attributes ?: return null

        // "included" may contain other types: we keep only the categories and their names.
        val genres = included.orEmpty()
            .filter { it.type == "categories" }
            .mapNotNull { it.attributes?.title }

        return AnimeDetail(
            id = id,
            title = attributes.canonicalTitle.orEmpty(),
            posterUrl = attributes.posterImage?.small.orEmpty(),
            // HD image: the original; if it doesn't exist, the large one.
            imageHdUrl = attributes.posterImage?.original ?: attributes.posterImage?.large.orEmpty(),
            score = toScore(attributes.averageRating),
            synopsis = attributes.synopsis.orEmpty(),
            genres = genres,
            episodes = attributes.episodeCount,
            status = toStatusText(attributes.status)
        )
    }

    /** Kitsu sends the score from 0 to 100 as text ("84.39"). We show it from 0 to 10 (8.4), like MyAnimeList. */
    private fun toScore(averageRating: String?): Double? =
        averageRating?.toDoubleOrNull()?.div(10)

    /** Converts the API status code into readable text. */
    private fun toStatusText(status: String?): String = when (status) {
        "current" -> "Currently airing"
        "finished" -> "Finished airing"
        "upcoming", "unreleased" -> "Not yet aired"
        "tba" -> "To be announced"
        else -> "Unknown"
    }
}
