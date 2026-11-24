package com.mosstis.movierx.feature.setting

import com.mosstis.movierx.core.common.AppInfo
import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import com.mosstis.movierx.feature.setting.SettingContract.Effect.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val appInfo: AppInfo,
    private val movieRepository : MovieRepository
) :
    BaseViewModel<
        SettingContract.State,
        SettingContract.Action,
        SettingContract.Effect,
    >(
        initialState = SettingContract.State(isLoading = false, versionName = appInfo.versionName),
    ) {

    override fun handleAction(action: SettingContract.Action) {
        when(action) {
            SettingContract.Action.OnPrivacyOpen -> {
                sendEffect(OpenUrl(SettingLinks.PRIVACY))
            }
            SettingContract.Action.OnTermsOpen -> {
                sendEffect(OpenUrl(SettingLinks.TERMS))
            }
            SettingContract.Action.OnContactOpen -> {
                sendEffect(OpenUrl(SettingLinks.CONTACT_MAIL))
            }

            SettingContract.Action.OnDeleteBookMark -> { deleteAllBookmark() }
            SettingContract.Action.OnSelectOtt -> {
                sendEffect(MoveOttSelect)
            }
        }
    }

    /**
     * 모든 북마크 삭제
     */
    private fun deleteAllBookmark() {
        updateState { copy(isLoading = true) }
        launchCatching(
            onError = { updateState { copy(isLoading = false) } }
        ) {
            movieRepository.deleteAllBookmark()
            updateState { copy(isLoading = false) }
        }
    }

}
