package com.mosstis.movierx.feature.ottselect

import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.domain.provider.model.Provider
import com.mosstis.movierx.domain.provider.model.ProviderData

object OttSelectContract {

    data class State(
        val isLoading : Boolean,
        val providers : List<Provider> = emptyList(),
        val selectedIds: Set<String> = emptySet(),
        val isSaved: Boolean = false, // 저장 완료 → Route가 다음 화면으로 이동
    ) : UiState {
        val selectProviderCount : Int
            get() = selectedIds.size
    }

    sealed interface Action : UiAction {
        data class SelectOtt(val providerId: String) : Action
        data object SaveOtt : Action
    }

    sealed interface Effect : UiEffect
}
