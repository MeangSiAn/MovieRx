package com.mosstis.movierx.feature.detail

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.domain.movie.model.MovieDetail
import com.mosstis.movierx.domain.movie.model.RecommendMovie

object DetailContract {

    sealed interface State : UiState {
        data object Loading : State
        data class Success(
            val movie: MovieDetail,
            val userOtts : Set<String> = emptySet(),
            val connectionMovie : List<RecommendMovie>? = null, // 연관 영화. 아직 못 받았거나 실패하면 null
            val showSelectLink : Boolean = false, // 제공하는 ott가 여러개라 링크가 여러개인경우 선택 팝업 열기 용도
            val isBookMarked : Boolean = false // 북마크 저장 여부
        ) : State
        data object Failed : State
    }


    sealed interface Action : UiAction {
        data object GetMoveDetail : Action
        data object GoLink : Action // 링크 열기
        data class SelectOtt(val link : String) : Action // 링크 선택
        data object DismissSelect : Action

        data object SaveBookMark : Action // 북마크에 영화 저장
        data object DeleteBookMark : Action // 북마크에 영화 제거
    }

    sealed interface Effect : UiEffect {
        data class OpenUrl(val url : String) : Effect
    }
}
