package com.mosstis.movierx.feature.explore.model

import androidx.annotation.StringRes
import com.mosstis.movierx.domain.movie.model.MovieQuery
import com.mosstis.movierx.feature.explore.R

/**
 * 둘러보기 콘텐츠 종류 탭. 화면에 나오는 순서대로 선언한다.
 * [mediaType]은 API의 media_type 파라미터 값(all / movie / tv)이다.
 */
enum class ExploreTab(
    @StringRes val labelRes: Int,
    val mediaType: String,
) {
    ALL(R.string.explore_tab_all, MovieQuery.MEDIA_TYPE_ALL),
    MOVIE(R.string.explore_tab_movie, MovieQuery.MEDIA_TYPE_MOVIE),
    SERIES(R.string.explore_tab_series, MovieQuery.MEDIA_TYPE_TV),
}
