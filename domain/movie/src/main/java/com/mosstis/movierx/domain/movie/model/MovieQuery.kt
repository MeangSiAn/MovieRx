package com.mosstis.movierx.domain.movie.model

/** 서버 쿼리 값. 여러 요청(목록/추천/연관)이 같이 쓴다. */
object MovieQuery {
    // media_type (movie / tv / all)
    const val MEDIA_TYPE_ALL = "all"
    const val MEDIA_TYPE_MOVIE = "movie"
    const val MEDIA_TYPE_TV = "tv"

    // origin (생략하면 국내 + 해외)
    const val ORIGIN_KOREAN = "korean"
    const val ORIGIN_FOREIGN = "foreign"

    // sort
    const val SORT_POPULARITY = "popularity"
    const val SORT_RATING = "rating"
    const val SORT_LATEST = "latest"
    const val SORT_OLDEST = "oldest"
    const val SORT_VOTE = "vote"
}
