package com.mosstis.movierx.feature.search

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState

object SearchContract {

    data class State(
        val query: String = "",
    ) : UiState

    sealed interface Action : UiAction {
        data class ChangeQuery(val query: String) : Action
        data object ClearQuery : Action
    }

    sealed interface Effect : UiEffect
}
