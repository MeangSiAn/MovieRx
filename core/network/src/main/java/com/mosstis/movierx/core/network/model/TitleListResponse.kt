package com.mosstis.movierx.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TitleListResponse(
    @SerialName("page") val page : Int = 1,
    @SerialName("limit") val limit : Int = 0,
    @SerialName("total") val total : Int = 0,
    @SerialName("total_pages") val total_pages : Int = 1,
    @SerialName("results") val movieList : List<TitleSummaryResponse> = emptyList(),
)

/**
 * 추천 영화 한 편.
 * id, title 외에는 영화마다 비어 있을 수 있어서 nullable 또는 기본값으로 둔다.
 */
@Serializable
data class TitleSummaryResponse(
    @SerialName("id") val id : Int,
    @SerialName("media_type") val mediaType : String = "movie", // movie / tv
    @SerialName("title") val movieTitle : String,
    @SerialName("original_title") val originalTitle : String? = null,
    @SerialName("original_language") val originalLanguage : String? = null,
    @SerialName("is_korean") val isKorean : Boolean = false,
    @SerialName("overview") val overview : String? = null,
    @SerialName("overview_lang") val overviewLang : String? = null,
    @SerialName("release_date") val releaseDate : String? = null,
    @SerialName("year") val year : Int? = null,
    @SerialName("runtime") val runtime : Int? = null,
    @SerialName("certification") val certification : String? = null,
    @SerialName("rating") val rating : Double? = null,
    @SerialName("vote_count") val voteCount : Int? = null,
    @SerialName("poster") val poster : String? = null,
    @SerialName("poster_small") val posterSmall : String? = null,
    @SerialName("backdrop") val backdrop : String? = null,
    @SerialName("genres") val genres : List<MovieGenreResponse> = emptyList(),
    @SerialName("ott") val ottList : List<MovieOttResponse> = emptyList(),
    @SerialName("has_ott") val hasOtt : Boolean = false,
    @SerialName("has_korean_title") val hasKoreanTitle : Boolean = false,
)

@Serializable
data class MovieGenreResponse(
    @SerialName("id") val id : Int,
    @SerialName("name") val name : String,
)

/** 영화를 볼 수 있는 OTT. /api/providers 응답과 달리 count가 없다. */
@Serializable
data class MovieOttResponse(
    @SerialName("id") val id : Int,
    @SerialName("name") val nameKo : String,
    @SerialName("name_en") val nameEn : String,
    @SerialName("logo") val logo : String,
    @SerialName("link") val link : String,
)
