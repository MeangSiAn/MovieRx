package com.mosstis.movierx.domain.movie.model

data class RecommendMovieData(
    val movies : List<RecommendMovie>
)

data class RecommendMovie(
    val id : Int,
    val mediaType : String,    // movie / tv — 상세 조회 경로에 필요
    val title : String,
    val content : String,
    val year : String,
    val point : Float,
    val runningTime : Int,
    val smallPoster : String,
    val largePoster : String,
    val ottList : List<Otts>
)
