package com.mosstis.movierx.domain.movie.model

/** 작품 목록 조회 요청 (/api/titles). 정렬 기준([sort])으로 최신/인기/평점 목록을 가져온다. */
data class RequestTitles(
    val sort: String,                                  // MovieQuery.SORT_LATEST 등
    val mediaType: String = MovieQuery.MEDIA_TYPE_ALL,
    val providerId : Int? = null,                        // ottId
    val origin: String? = null,                        // null → 국내 + 해외
    val available: Boolean = true,                     // OTT에 있는 작품만
    val koTitle: Boolean = true,                       // 한국어 제목이 있는 작품만
    val count : Int = 10,
)
