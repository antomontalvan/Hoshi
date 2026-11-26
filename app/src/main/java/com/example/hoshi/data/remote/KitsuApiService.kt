package com.example.hoshi.data.remote

import com.example.hoshi.data.remote.dto.KitsuDetailResponse
import com.example.hoshi.data.remote.dto.KitsuListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface: describes the Kitsu API endpoints the app uses.
 *
 * We only write the "shape" of each request (method, path and parameters).
 * Retrofit generates the real code that makes the HTTP request, and Gson converts the JSON into the DTOs.
 * The functions are "suspend": they run inside a coroutine and don't block the screen.
 */
interface KitsuApiService {

    companion object {
        /** Number of anime per request (Kitsu allows up to 20). */
        const val PAGE_LIMIT = 20
    }

    /** Most popular anime. GET anime?sort=popularityRank&page[limit]=20 (equivalent to Jikan's /top/anime). */
    @GET("anime")
    suspend fun getTopAnime(
        @Query("sort") sort: String = "popularityRank",
        @Query("page[limit]") limit: Int = PAGE_LIMIT
    ): KitsuListResponse

    /** Search by name. GET anime?filter[text]={query} (equivalent to Jikan's /anime?q={query}). */
    @GET("anime")
    suspend fun searchAnime(
        @Query("filter[text]") query: String,
        @Query("page[limit]") limit: Int = PAGE_LIMIT
    ): KitsuListResponse

    /** Full detail of one anime. include=categories adds its genres in the "included" field. */
    @GET("anime/{id}")
    suspend fun getAnimeDetail(
        @Path("id") id: String,
        @Query("include") include: String = "categories"
    ): KitsuDetailResponse
}
