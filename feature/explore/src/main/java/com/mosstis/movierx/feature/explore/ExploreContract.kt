package com.mosstis.movierx.feature.explore

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.domain.movie.model.TitleSummary
import com.mosstis.movierx.domain.provider.model.Provider

object ExploreContract {

    data class State(
        val isLoading : Boolean,
        val bannerItems : List<TitleSummary> = emptyList(),
        val providers : List<Provider> = emptyList()
    ) : UiState

    sealed interface Action : UiAction

    sealed interface Effect : UiEffect
}
