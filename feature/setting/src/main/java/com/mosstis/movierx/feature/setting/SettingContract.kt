package com.mosstis.movierx.feature.setting

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState

object SettingContract {

    data class State(
        val isLoading : Boolean,
        val versionName : String = ""
    ) : UiState

    sealed interface Action : UiAction {
        data object OnPrivacyOpen : Action
        data object OnTermsOpen : Action
        data object OnContactOpen : Action
        data object OnSelectOtt : Action
        data object OnDeleteBookMark : Action
    }

    sealed interface Effect : UiEffect {
        data class OpenUrl(val url : String) : Effect
        data object MoveOttSelect : Effect
    }
}
