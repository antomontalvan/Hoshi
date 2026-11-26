package com.example.hoshi.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.hoshi.data.model.Anime
import com.example.hoshi.data.model.AnimeDetail

/**
 * Local SQLite database with the "favorites" table.
 *
 * It stores the FULL anime (synopsis, genres, episodes...) so the detail can be viewed offline.
 * It only does CRUD operations (Create, Read, Update, Delete). It decides nothing:
 * AnimeRepository calls these functions inside Dispatchers.IO so they don't block the screen.
 */
class AnimeDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "hoshi.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_FAVORITES = "favorites"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_POSTER_URL = "poster_url"
        private const val COL_IMAGE_HD_URL = "image_hd_url"
        private const val COL_SCORE = "score"
        private const val COL_SYNOPSIS = "synopsis"
        private const val COL_GENRES = "genres"
        private const val COL_EPISODES = "episodes"
        private const val COL_STATUS = "status"

        // SQLite can't store lists: genres are joined into one text separated by line breaks.
        private const val GENRES_SEPARATOR = "\n"
    }

    /** Runs only the first time the database is created: creates the table. */
    override fun onCreate(db: SQLiteDatabase) {
        // The id is the API's id (TEXT), so the same anime can't be saved twice.
        // score and episodes can be NULL because the API doesn't always send them.
        db.execSQL(
            """
            CREATE TABLE $TABLE_FAVORITES (
                $COL_ID TEXT PRIMARY KEY,
                $COL_TITLE TEXT NOT NULL,
                $COL_POSTER_URL TEXT NOT NULL,
                $COL_IMAGE_HD_URL TEXT NOT NULL,
                $COL_SCORE REAL,
                $COL_SYNOPSIS TEXT NOT NULL,
                $COL_GENRES TEXT NOT NULL,
                $COL_EPISODES INTEGER,
                $COL_STATUS TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    /** Runs when DATABASE_VERSION goes up: deletes the old table and creates it again. */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        onCreate(db)
    }

    /** INSERT. Returns the new row id, or -1 if it failed. */
    fun insertFavorite(anime: AnimeDetail): Long {
        // ContentValues: a "column -> value" map with the row to insert.
        val values = ContentValues().apply {
            put(COL_ID, anime.id)
            put(COL_TITLE, anime.title)
            put(COL_POSTER_URL, anime.posterUrl)
            put(COL_IMAGE_HD_URL, anime.imageHdUrl)
            put(COL_SCORE, anime.score)
            put(COL_SYNOPSIS, anime.synopsis)
            put(COL_GENRES, anime.genres.joinToString(GENRES_SEPARATOR))
            put(COL_EPISODES, anime.episodes)
            put(COL_STATUS, anime.status)
        }
        // CONFLICT_REPLACE: if the id already exists, the row is overwritten instead of failing.
        return writableDatabase.insertWithOnConflict(
            TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    /** DELETE by id. Returns how many rows were deleted (0 if it wasn't saved). */
    fun deleteFavorite(id: String): Int =
        // "?" is replaced by the id safely (avoids SQL injection).
        writableDatabase.delete(TABLE_FAVORITES, "$COL_ID = ?", arrayOf(id))

    /** SELECT of every favorite, ordered by title. Only the columns the list row needs. */
    fun getAllFavorites(): List<Anime> {
        val favorites = mutableListOf<Anime>()
        readableDatabase.query(
            TABLE_FAVORITES, arrayOf(COL_ID, COL_TITLE, COL_POSTER_URL, COL_SCORE),
            null, null, null, null, "$COL_TITLE ASC"
        ).use { cursor -> // use { } closes the Cursor automatically at the end
            while (cursor.moveToNext()) {
                favorites.add(
                    Anime(
                        id = cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        posterUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_POSTER_URL)),
                        score = cursor.getDoubleOrNull(COL_SCORE)
                    )
                )
            }
        }
        return favorites
    }

    /** SELECT of ONE full anime by id. Returns null if it isn't saved. */
    fun getFavorite(id: String): AnimeDetail? =
        readableDatabase.query(
            TABLE_FAVORITES, null, "$COL_ID = ?", arrayOf(id), null, null, null
        ).use { cursor ->
            if (cursor.moveToFirst()) toAnimeDetail(cursor) else null
        }

    /** Converts the cursor's current row into an AnimeDetail. */
    private fun toAnimeDetail(cursor: Cursor): AnimeDetail =
        AnimeDetail(
            id = cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)),
            title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
            posterUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_POSTER_URL)),
            imageHdUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_HD_URL)),
            score = cursor.getDoubleOrNull(COL_SCORE),
            synopsis = cursor.getString(cursor.getColumnIndexOrThrow(COL_SYNOPSIS)),
            genres = cursor.getString(cursor.getColumnIndexOrThrow(COL_GENRES))
                .split(GENRES_SEPARATOR)
                .filter { it.isNotBlank() },
            episodes = cursor.getIntOrNull(COL_EPISODES),
            status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
        )

    /** Reads a REAL column that may be NULL (cursor.getDouble would return 0.0 instead of null). */
    private fun Cursor.getDoubleOrNull(column: String): Double? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getDouble(index)
    }

    /** Reads an INTEGER column that may be NULL. */
    private fun Cursor.getIntOrNull(column: String): Int? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getInt(index)
    }
}
