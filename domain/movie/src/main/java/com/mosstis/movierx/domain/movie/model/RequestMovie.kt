package com.mosstis.movierx.domain.movie.model

/**
 * 영화 조회 요청의 공통 필터 조건
 * - 추천 조회(RequestRecommendMovie), 연결 조회(RequestConnectionMovie)가 상속한다.
 * - 쿼리 값 상수는 [MovieQuery]에 있다.
 */
abstract class RequestMovie {
    abstract val count : Int                // 추천수
    abstract val mediaType : String
    abstract val genreIds : List<Int>       // 장르 -> 쉼표 or
    abstract val provider : List<Int>       // 제공처 -> 쉽표 or
    abstract val origin : String?           // null -> 국내 + 해외 , 한국 -> korean, 외국 -> foreign
    abstract val available : Boolean        // OTT에 존재 여부
    abstract val koTitle : Boolean          // 한국어 제목 여부
    abstract val minRating : Int            // 최소 평점
    abstract val maxRuntime : Int?          // 최대 런닝 타임
    abstract val yearFrom : Int?
    abstract val sort : String?
}
