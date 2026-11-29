package com.mosstis.movierx.domain.movie.model

/** 추천 영화 조회 요청 */
data class RequestRecommendMovie(
    override val count : Int = 10,
    override val mediaType : String,
    override val genreIds : List<Int>,
    override val provider : List<Int>,
    override val origin : String? = null,
    override val available : Boolean = true,
    override val koTitle : Boolean = true,
    override val minRating : Int = 5,
    override val maxRuntime : Int? = null,
    override val yearFrom : Int? = null,
    override val sort: String? = null
) : RequestMovie()
