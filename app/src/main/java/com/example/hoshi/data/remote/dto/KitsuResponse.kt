package com.example.hoshi.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTOs (Data Transfer Objects): classes that copy the JSON returned by the Kitsu API exactly as it comes.
 *
 * Gson reads the JSON and fills these classes using the names in @SerializedName.
 * They are NOT used by the screens: AnimeRepository converts them into the app models (Anime / AnimeDetail).
 * That way, if the API changes, only this file and the mapper in the repository change.
 *
 * Every field is nullable because the API may omit any of them, and Gson doesn't respect Kotlin's non-null types.
 *
 * Kitsu JSON shape (simplified):
 * { "data": [ { "id": "1", "attributes": { "canonicalTitle": "...", "posterImage": { "small": "..." } } } ] }
 */

/** Response of the list endpoints (top anime and search): "data" is a LIST of anime. */
data class KitsuListResponse(
    @SerializedName("data") val data: List<AnimeDto>?
)

/** Response of the detail endpoint: "data" is ONE anime and "included" holds its categories (genres). */
data class KitsuDetailResponse(
    @SerializedName("data") val data: AnimeDto?,
    @SerializedName("included") val included: List<IncludedDto>?
)

/** One anime: its id and all its information inside "attributes". */
data class AnimeDto(
    @SerializedName("id") val id: String?,
    @SerializedName("attributes") val attributes: AnimeAttributesDto?
)

/** The anime fields the app uses. */
data class AnimeAttributesDto(
    @SerializedName("canonicalTitle") val canonicalTitle: String?,
    @SerializedName("averageRating") val averageRating: String?, // Score from 0 to 100, as text (e.g. "84.39")
    @SerializedName("synopsis") val synopsis: String?,
    @SerializedName("episodeCount") val episodeCount: Int?,
    @SerializedName("status") val status: String?,               // "current", "finished", "upcoming"...
    @SerializedName("posterImage") val posterImage: PosterImageDto?
)

/** The same poster in different sizes. "small" for the list, "original" (HD) for the detail. */
data class PosterImageDto(
    @SerializedName("small") val small: String?,
    @SerializedName("large") val large: String?,
    @SerializedName("original") val original: String?
)

/** An element of "included". With ?include=categories, each one is a category (genre) of the anime. */
data class IncludedDto(
    @SerializedName("type") val type: String?,
    @SerializedName("attributes") val attributes: IncludedAttributesDto?
)

/** Category data: we only need its name. */
data class IncludedAttributesDto(
    @SerializedName("title") val title: String?
)
