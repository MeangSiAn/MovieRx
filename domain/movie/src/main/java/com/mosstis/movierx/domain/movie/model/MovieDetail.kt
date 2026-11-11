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
    val otts : List<Otts>,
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

/** OTT 한 개. 추천 영화, 상세(otts), 제공 방식별 목록(providers)에서 같이 쓴다. */
data class Otts (
    val id : Int,
    val name : String,
    val nameEn : String,
    val logoImg : String
)

data class MoviePerson(
    val id : Int,
    val name : String,
    val character : String, // 감독은 빈 문자열
    val profileImg : String,
)

/** 제공 방식별 OTT. */
data class MovieProviders(
    val flatrate : List<Otts>, // 정액제(구독)
    val free : List<Otts>,
    val ads : List<Otts>,
    val rent : List<Otts>,
    val buy : List<Otts>,
)

data class MovieAttribution(
    val tmdb : String,
    val ott : String,
)
