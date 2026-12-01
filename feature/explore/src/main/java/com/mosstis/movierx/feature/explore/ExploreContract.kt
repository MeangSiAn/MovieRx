package com.mosstis.movierx.feature.explore

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.domain.movie.model.TitleSummary
import com.mosstis.movierx.domain.provider.model.Provider
import com.mosstis.movierx.feature.explore.model.ExploreTab

object ExploreContract {

    data class State(
        val isLoading : Boolean,
        val bannerItems : List<TitleSummary> = emptyList(),
        val providers : List<Provider> = emptyList(),
        val selectType : ExploreTab = ExploreTab.ALL, // 선택 타입 (전체, 영화, 시리즈)
        val selectOttId : Int = -1, // 선택 OTT
        val selectOttName : String = "",

        val ottContentsItems : List<TitleSummary> = emptyList(),

    ) : UiState

    sealed interface Action : UiAction {
        data class OnTabClick(val type : ExploreTab) : Action
        data class OnOttClick(val ottId : Int, val ottName : String) : Action
    }

    sealed interface Effect : UiEffect
}
