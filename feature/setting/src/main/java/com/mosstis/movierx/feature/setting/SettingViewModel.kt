package com.mosstis.movierx.feature.setting

import com.mosstis.movierx.core.common.AppInfo
import com.mosstis.movierx.core.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    appInfo: AppInfo
) :
    BaseViewModel<
        SettingContract.State,
        SettingContract.Action,
        SettingContract.Effect,
    >(
        initialState = SettingContract.State(versionName = appInfo.versionName),
    ) {

    override fun handleAction(action: SettingContract.Action) {
        when(action) {
            SettingContract.Action.OnPrivacyOpen -> {
                sendEffect(SettingContract.Effect.OpenUrl(SettingLinks.PRIVACY))
            }
            SettingContract.Action.OnTermsOpen -> {
                sendEffect(SettingContract.Effect.OpenUrl(SettingLinks.TERMS))
            }
            SettingContract.Action.OnContactOpen -> {
                sendEffect(SettingContract.Effect.OpenUrl(SettingLinks.CONTACT_MAIL))
            }
        }
    }


}
