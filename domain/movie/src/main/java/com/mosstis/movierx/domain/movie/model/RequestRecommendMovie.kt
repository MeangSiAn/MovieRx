package com.mosstis.movierx.domain.movie.model

data class RequestRecommendMovie(
    val count : Int = 3, // 추천수
    val genreIds : List<Int>,           // 장르 -> 쉼표 or
    val provider : List<Int>,           // 제공처 -> 쉽표 or
    val available : Boolean = true,     // OTT에 존재 여부
    val koTitle : Boolean = true,       // 한국어 제목 여부
    val minRating : Int = 5,            //최소 평점
    val maxRuntime : Int? = null        // 최대 런닝 타임
)
