package com.mosstis.movierx.feature.bookmark

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState

object BookmarkContract {

    data object State : UiState

    sealed interface Action : UiAction

    sealed interface Effect : UiEffect
}
