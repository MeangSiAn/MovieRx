package com.mosstis.movierx.feature.bookmark

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.feature.bookmark.model.BookmarkDayUiModel

object BookmarkContract {

    data class State(
        val isLoading : Boolean,
        val totalCount : Int = 0,                              // 저장한 영화 전체 수
        val days : List<BookmarkDayUiModel> = emptyList(),     // 날짜별 묶음 (최신순)
    ) : UiState

    sealed interface Action : UiAction {
        data class ClickMovie(val mediaType: String, val itemId: Int) : Action // 영화 클릭 → 상세 이동
    }

    sealed interface Effect : UiEffect {
        data class NavigateToDetail(val mediaType: String, val itemId: Int) : Effect // 영화 상세 화면 이동
    }
}
