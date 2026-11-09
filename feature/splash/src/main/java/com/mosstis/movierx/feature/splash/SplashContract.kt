package com.mosstis.movierx.feature.splash

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState

object SplashContract {

    sealed interface State : UiState {
        val progress : Int

        data object Start : State {
            override val progress: Int
                get() = 0
        }
        data object Checking : State {
            override val progress: Int
                get() = 30
        }
        data class Ready(val isOttSelectCompleted: Boolean) : State {
            override val progress: Int
                get() = 100
        }
        data object Failed : State {
            override val progress: Int
                get() = 70
        }
    }

    sealed interface Action : UiAction {
        data object Retry : Action
    }

    sealed interface Effect : UiEffect {
        data object None : Effect
    }
}
