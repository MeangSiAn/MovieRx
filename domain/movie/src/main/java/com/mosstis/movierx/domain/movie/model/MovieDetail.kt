package com.mosstis.movierx.domain.movie.model

data class MovieDetail(
    val id : Int,
    val title : String,
    val originalTitle : String,
    val content : String,
    val releaseDate : String,
    val year : String,
    val runningTime : Int,
    val certification : String,
    val point : Float,
    val voteCount : Int,
    val poster : String,
    val backdrop : String,
    val genres : List<MovieGenre>,
    val directors : List<MoviePerson>,
    val cast : List<MoviePerson>,
    val providers : MovieProviders,
    val watchLink : String,
    val attribution : MovieAttribution,
)

data class MovieGenre(
    val id : Int,
    val name : String,
)

data class MoviePerson(
    val id : Int,
    val name : String,
    val character : String, // 감독은 빈 문자열
    val profileImg : String,
)

/** 제공 방식별 OTT. OTT 한 개는 추천 화면과 같은 RecommendOtt를 쓴다. */
data class MovieProviders(
    val flatrate : List<RecommendOtt>, // 정액제(구독)
    val free : List<RecommendOtt>,
    val ads : List<RecommendOtt>,
    val rent : List<RecommendOtt>,
    val buy : List<RecommendOtt>,
)

data class MovieAttribution(
    val tmdb : String,
    val ott : String,
)
