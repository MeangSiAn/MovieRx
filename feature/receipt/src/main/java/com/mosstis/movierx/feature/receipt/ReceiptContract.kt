package com.mosstis.movierx.feature.receipt

import androidx.annotation.StringRes
import com.mosstis.movierx.core.presentation.contract.UiAction
import com.mosstis.movierx.core.presentation.contract.UiEffect
import com.mosstis.movierx.core.presentation.contract.UiState
import com.mosstis.movierx.domain.movie.model.RecommendMovie
import com.mosstis.movierx.feature.receipt.model.ReceiptMood
import com.mosstis.movierx.feature.receipt.model.ReceiptNation
import com.mosstis.movierx.feature.receipt.model.ReceiptPeriod
import com.mosstis.movierx.feature.receipt.model.ReceiptTime

object ReceiptContract {

    data class State(
        val step: Step = Step.STEP_QUESTION,
        val isLoading: Boolean = false,
        val savedProviders : Set<String> = emptySet(),
        val selectedMood: ReceiptMood = ReceiptMood.TIRED,
        val selectedPeriod: ReceiptPeriod = ReceiptPeriod.ANY,
        val selectedNation: ReceiptNation = ReceiptNation.ANY,
        val selectedTime: ReceiptTime = ReceiptTime.WITHIN_120,
        val recommendMovies : List<RecommendMovie> = emptyList(),
        val issueNumber: String = "", // 교부번호. 처방 완료 시 발급 (A1B2C3D4E5)
        val issuedAt: String = "",    // 발급 시각. 처방 완료 시 기록 (2026. 11. 03. 21:42)
        val selectedMovieId: Int? = null, // 처방 결과에서 선택한 영화 (단일 선택)
    ) : UiState

    enum class Step {
        STEP_QUESTION,
        STEP_MAKING,
        STEP_COMPLETE,
    }

    sealed interface Action : UiAction {
        data class SelectMood(val mood: ReceiptMood) : Action
        data class SelectPeriod(val period: ReceiptPeriod) : Action
        data class SelectNation(val nation: ReceiptNation) : Action
        data class SelectTime(val time: ReceiptTime) : Action
        data class SelectItem(val movieId: Int) : Action // 처방 결과 영화 선택

        // 리셋
        data object ResetReceipt : Action // 다시 처방받기위해 리셋

        // 버튼
        data object ClickBtn : Action // 처방받기
    }

    sealed interface Effect : UiEffect {
        data class ShowError(@StringRes val messageRes: Int) : Effect // 에러 Toast
        data class NavigateToDetail(val mediaType: String, val itemId: Int) : Effect // 영화 상세 화면 이동
    }
}
