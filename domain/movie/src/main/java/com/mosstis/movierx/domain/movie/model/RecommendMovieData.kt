package com.mosstis.movierx.domain.movie.model

data class RecommendMovieData(
    val movies : List<RecommendMovie>
)

data class RecommendMovie(
    val id : Int,
    val title : String,
    val content : String,
    val year : String,
    val point : Float,
    val runningTime : Int,
    val smallPoster : String,
    val ottList : List<RecommendOtt>
)

data class RecommendOtt(
    val id : Int,
    val ottName : String,
    val logoImg : String
)