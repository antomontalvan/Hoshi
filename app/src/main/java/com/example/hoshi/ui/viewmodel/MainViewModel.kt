package com.example.hoshi.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.hoshi.R
import com.example.hoshi.data.model.Anime
import com.example.hoshi.data.repository.AnimeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * ViewModel shared by the two Fragments (AnimeListFragment and FavoritesFragment).
 *
 * Holds the state the screens observe (LiveData) and decides WHAT to load:
 * the most popular anime, a search, or the saved favorites.
 * It doesn't know HOW the data is obtained: AnimeRepository takes care of that.
 *
 * AndroidViewModel survives screen rotation and receives the Application,
 * which is used to create the Repository and to read texts from strings.xml.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        /** Time to wait after the user stops typing before searching (real-time search). */
        private const val SEARCH_DELAY_MS = 500L
    }

    private val repository = AnimeRepository(application)

    // ---------------- Internal state (private and mutable: only the ViewModel changes it) ----------------
    private val _animeList = MutableLiveData<List<Anime>>(emptyList())
    private val _isLoading = MutableLiveData(false)
    private val _message = MutableLiveData<String?>(null)
    private val _favorites = MutableLiveData<List<Anime>>(emptyList())

    // ---------------- Public state (read-only for the screens) ----------------
    val animeList: LiveData<List<Anime>> = _animeList
    val isLoading: LiveData<Boolean> = _isLoading

    /** Centered message over the list (error or no results). null = show nothing. */
    val message: LiveData<String?> = _message

    /** Anime saved in SQLite (favorites screen). */
    val favorites: LiveData<List<Anime>> = _favorites

    /** The request in progress. It's kept so it can be cancelled when the user types again. */
    private var searchJob: Job? = null

    /** Text currently searched ("" = showing the most popular anime). */
    private var currentQuery = ""

    init {
        // When the ViewModel is created, the most popular anime are loaded (without waiting).
        loadAnime(query = "", withDelay = false)
    }

    // ---------------- Events reported by the screens ----------------

    /**
     * Real-time search: it's called on EVERY letter the user types.
     * If the text didn't change (e.g. after rotating the screen), it does nothing.
     */
    fun onSearchTextChanged(text: String) {
        val query = text.trim()
        if (query == currentQuery) return
        currentQuery = query
        loadAnime(query = query, withDelay = true)
    }

    /** The favorites screen is shown: read the saved anime from SQLite. */
    fun loadFavorites() {
        viewModelScope.launch {
            try {
                _favorites.value = repository.getFavorites()
            } catch (e: Exception) {
                _favorites.value = emptyList()
            }
        }
    }

    // ---------------- Private logic ----------------

    /**
     * Loads the list: query empty -> most popular anime; otherwise -> search by name.
     *
     * Debounce: the previous request is cancelled and we wait SEARCH_DELAY_MS before calling the API.
     * If the user types "naruto", only ONE request is made (when they stop typing), not six.
     */
    private fun loadAnime(query: String, withDelay: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (withDelay) delay(SEARCH_DELAY_MS)

            _isLoading.value = true
            _message.value = null
            try {
                val result = if (query.isEmpty()) {
                    repository.getTopAnime()
                } else {
                    repository.searchAnime(query)
                }
                _animeList.value = result
                _message.value = if (result.isEmpty()) text(R.string.empty_search) else null
            } catch (e: CancellationException) {
                // The search was cancelled because the user kept typing: it's not an error.
                throw e
            } catch (e: IOException) {
                // No internet or the server can't be reached.
                showError(R.string.error_connection)
            } catch (e: HttpException) {
                // The server answered with an error code (e.g. 500).
                showError(R.string.error_server)
            } catch (e: Exception) {
                showError(R.string.error_unexpected)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Clears the list and shows the error message. */
    private fun showError(resId: Int) {
        _animeList.value = emptyList()
        _message.value = text(resId)
    }

    /** Reads a text from strings.xml. */
    private fun text(resId: Int): String = getApplication<Application>().getString(resId)
}
