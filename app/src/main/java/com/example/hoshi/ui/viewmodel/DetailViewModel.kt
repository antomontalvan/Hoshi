package com.example.hoshi.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hoshi.R
import com.example.hoshi.data.model.AnimeDetail
import com.example.hoshi.data.repository.AnimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * ViewModel for the detail screen (Jetpack Compose).
 *
 * Uses StateFlow, which Compose observes with collectAsState(): every change redraws the screen.
 * It first looks for the anime in SQLite (so it works offline); if it isn't saved, it requests it from the API.
 */
class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AnimeRepository(application)

    // ---------------- Internal state (only the ViewModel modifies it) ----------------
    private val _anime = MutableStateFlow<AnimeDetail?>(null)
    private val _isFavorite = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    private val _message = MutableStateFlow<String?>(null)

    // ---------------- Public state (read-only for the screen) ----------------
    val anime: StateFlow<AnimeDetail?> = _anime.asStateFlow()
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** Full-screen error message. null = show nothing. */
    val message: StateFlow<String?> = _message.asStateFlow()

    /** Loads the anime. If it's already loaded (e.g. after rotating the screen), it doesn't request it again. */
    fun loadAnime(id: String) {
        if (_anime.value != null) return

        viewModelScope.launch {
            _isLoading.value = true
            _message.value = null
            try {
                // 1) Is it in favorites? Show it from SQLite, without internet.
                val savedAnime = repository.getFavorite(id)
                if (savedAnime != null) {
                    _anime.value = savedAnime
                    _isFavorite.value = true
                } else {
                    // 2) It isn't saved: request it from the API.
                    val remoteAnime = repository.getAnimeDetail(id)
                    _anime.value = remoteAnime
                    _isFavorite.value = false
                    if (remoteAnime == null) _message.value = text(R.string.error_anime_not_found)
                }
            } catch (e: IOException) {
                _message.value = text(R.string.error_connection)
            } catch (e: HttpException) {
                _message.value = text(R.string.error_server)
            } catch (e: Exception) {
                _message.value = text(R.string.error_unexpected)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Single button: if the anime is in favorites it removes it; otherwise it saves it. */
    fun toggleFavorite() {
        val anime = _anime.value ?: return // The anime that is on screen

        viewModelScope.launch {
            if (_isFavorite.value) {
                if (repository.removeFavorite(anime.id)) _isFavorite.value = false
            } else {
                if (repository.saveFavorite(anime)) _isFavorite.value = true
            }
        }
    }

    /** Reads a text from strings.xml. */
    private fun text(resId: Int): String = getApplication<Application>().getString(resId)
}
