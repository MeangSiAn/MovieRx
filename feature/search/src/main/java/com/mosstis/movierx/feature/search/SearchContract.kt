package com.mosstis.movierx.feature.search

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.domain.movie.model.TitleSummary

object SearchContract {

    data class State(
        val isLoading : Boolean,
        val isError : Boolean, // 검색 결과 에러 여부
        val isLoadingMore : Boolean = false, // 다음 페이지 불러오는 중
        val totalCount : Int = 0, // 전체 검색 결과 수 (불러온 개수가 아니라 서버 기준)
        val currentPage : Int = 0,
        val totalPage : Int = 0,
        val query: String = "",
        val searchMovies : List<TitleSummary> = emptyList()
    ) : UiState

    sealed interface Action : UiAction {
        data class ChangeQuery(val query: String) : Action
        data object ClearQuery : Action
        data object LoadNextPage : Action // 목록 끝에 닿음
        data object Search : Action // 키보드 검색 버튼
        data class ClickMovie(val mediaType: String, val itemId: Int) : Action // 영화 클릭
    }

    sealed interface Effect : UiEffect {
        data class NavigateToDetail(val mediaType: String, val itemId: Int) : Effect // 영화 상세 화면 이동
    }
}
