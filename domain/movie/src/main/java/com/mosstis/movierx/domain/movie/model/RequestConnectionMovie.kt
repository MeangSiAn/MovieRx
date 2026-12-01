package com.mosstis.movierx.domain.movie.model

/** 연결 영화 조회 요청 - 기준이 되는 itemId가 추가된다 */
data class RequestConnectionMovie(
    val itemId : Int? = null,
    val keyWord : String = "",
    val page : Int = 1,           // 검색 페이지 (1부터)
    override val count : Int = 10,
    override val mediaType : String,
    override val genreIds : List<Int> = emptyList(),
    override val provider : List<Int> = emptyList(),
    override val origin : String? = null,
    override val available : Boolean = true,
    override val koTitle : Boolean = true,
    override val minRating : Int = 5,
    override val maxRuntime : Int? = null,
    override val yearFrom : Int? = null,
    override val sort: String? = null
) : RequestMovie()
