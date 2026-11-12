package com.mosstis.movierx.feature.detail

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.domain.movie.model.MovieDetail

object DetailContract {

    sealed interface State : UiState {
        data object Loading : State
        data class Success(
            val movie: MovieDetail,
            val userOtts : Set<String> = emptySet()
        ) : State
        data object Failed : State
    }


    sealed interface Action : UiAction {
        data object GetMoveDetail : Action
        data object GoLink : Action // 링크 열기
    }

    sealed interface Effect : UiEffect {
        data class OpenUrl(val url : String) : Effect
    }
}
