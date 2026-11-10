package com.mosstis.movierx.feature.ottselect

import androidx.annotation.StringRes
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
        @StringRes val loadErrorMessageRes: Int? = null, // OTT 목록 불러오기 실패 알럿 문구. null이면 알럿 없음
    ) : UiState {
        val selectProviderCount : Int
            get() = selectedIds.size
    }

    sealed interface Action : UiAction {
        data class SelectOtt(val providerId: String) : Action
        data object SaveOtt : Action

        // OTT 목록 불러오기 실패 알럿
        data object RetryLoad : Action // 다시 시도 (취소는 앱 종료라 Screen에서 onExit 호출)
    }

    sealed interface Effect : UiEffect
}
