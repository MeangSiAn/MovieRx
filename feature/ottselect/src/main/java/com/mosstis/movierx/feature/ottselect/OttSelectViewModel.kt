package com.mosstis.movierx.feature.ottselect

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.core.presentation.error.messageRes
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OttSelectViewModel @Inject constructor(
    private val repository : ProviderRepository
) :
    BaseViewModel<
        OttSelectContract.State,
        OttSelectContract.Action,
        OttSelectContract.Effect,
    >(
        initialState = OttSelectContract.State(isLoading = false),
    ) {

    init {
        getProviderData()
    }

    /** OTT 목록을 가져온다. 실패하면 다시 시도 알럿을 띄운다. **/
    private fun getProviderData() {
        updateState { copy(isLoading = true, loadErrorMessageRes = null) }
        launchCatching(
            onError = { error ->
                // 알럿은 닫을 때까지 유지돼야 해서 Effect가 아닌 State로 표현한다.
                updateState { copy(isLoading = false, loadErrorMessageRes = error.messageRes()) }
            }
        ) {
            val result = repository.getProviders()
            updateState {
                copy(
                    isLoading = false,
                    providers = result.providers
                )
            }
        }
    }

    override fun handleAction(action: OttSelectContract.Action) {
        when(action) {
            is OttSelectContract.Action.SelectOtt -> {
                updateSelectData(action.providerId)
            }
            OttSelectContract.Action.SaveOtt -> {
                saveOttData()
            }
            OttSelectContract.Action.RetryLoad -> {
                getProviderData()
            }
        }
    }

    /** 사용자가 선택한 OTT 리스트업데이트 **/
    private fun updateSelectData(providerId : String) {
        updateState {
            copy(
                selectedIds = if (providerId in selectedIds) {
                    selectedIds - providerId
                } else {
                    selectedIds + providerId
                }
            )
        }
    }

    private fun saveOttData() {
        updateState {
            copy(isLoading = true)
        }
        launchCatching(
            onError = {
                updateState { copy(isLoading = false) }
            }
        ) {
            repository.saveProviders(uiState.value.selectedIds)
            // 저장 완료는 다시 그려져도 유지되어야 하는 결과라 Effect가 아닌 State로 표현한다.
            updateState { copy(isLoading = false, isSaved = true) }
        }
    }
}
