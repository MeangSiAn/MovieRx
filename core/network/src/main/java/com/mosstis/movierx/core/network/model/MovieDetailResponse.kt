package com.mosstis.movierx.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 영화/시리즈 상세 (/api/titles/{media_type}/{item_id}).
 * 기본 필드는 TitleSummaryResponse와 같고, 감독·출연진·OTT 제공 방식·출처 표기가 추가된다.
 */
@Serializable
data class MovieDetailResponse(
    @SerialName("id") val id : Int,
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
    @SerialName("directors") val directors : List<MoviePersonResponse> = emptyList(),
    @SerialName("cast") val cast : List<MoviePersonResponse> = emptyList(),
    @SerialName("providers") val providers : MovieProvidersResponse? = null,
    @SerialName("watch_link") val watchLink : String? = null,
    @SerialName("attribution") val attribution : MovieAttributionResponse? = null,
    // 시리즈 전용 — movie 타입에는 없을 수 있다
    @SerialName("seasons") val seasons : Int? = null,
    @SerialName("episodes") val episodes : Int? = null,
    @SerialName("status") val status : String? = null,          // Ended, Returning Series ...
    @SerialName("arrived_at") val arrivedAt : String? = null,
    @SerialName("trailer") val trailer : MovieTrailerResponse? = null,
)

/** 감독/출연진. 감독은 character가 null이다. */
@Serializable
data class MoviePersonResponse(
    @SerialName("id") val id : Int,
    @SerialName("name") val name : String,
    @SerialName("character") val character : String? = null,
    @SerialName("profile") val profile : String? = null,
)

/** 제공 방식별 OTT 목록. */
@Serializable
data class MovieProvidersResponse(
    @SerialName("flatrate") val flatrate : List<MovieOttResponse> = emptyList(), // 정액제(구독)
    @SerialName("free") val free : List<MovieOttResponse> = emptyList(),
    @SerialName("ads") val ads : List<MovieOttResponse> = emptyList(),
    @SerialName("rent") val rent : List<MovieOttResponse> = emptyList(),
    @SerialName("buy") val buy : List<MovieOttResponse> = emptyList(),
)

/** 데이터 출처 표기 문구. */
@Serializable
data class MovieAttributionResponse(
    @SerialName("tmdb") val tmdb : String? = null,
    @SerialName("ott") val ott : String? = null,
)

/** 예고편. 없는 작품은 null이다. */
@Serializable
data class MovieTrailerResponse(
    @SerialName("key") val key : String? = null,
    @SerialName("name") val name : String? = null,
    @SerialName("language") val language : String? = null,
    @SerialName("url") val url : String? = null,
    @SerialName("embed_url") val embedUrl : String? = null,
)
