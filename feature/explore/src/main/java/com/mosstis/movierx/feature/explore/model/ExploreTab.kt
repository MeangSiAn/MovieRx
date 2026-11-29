package com.mosstis.movierx.feature.explore.model

import androidx.annotation.StringRes
import com.mosstis.movierx.feature.explore.R

/** 둘러보기 콘텐츠 종류 탭. 화면에 나오는 순서대로 선언한다. */
enum class ExploreTab(@StringRes val labelRes: Int) {
    ALL(R.string.explore_tab_all),
    MOVIE(R.string.explore_tab_movie),
    SERIES(R.string.explore_tab_series),
}
