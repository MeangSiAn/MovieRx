package com.mosstis.movierx.feature.setting

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor() :
    BaseViewModel<
        SettingContract.State,
        SettingContract.Action,
        SettingContract.Effect,
    >(
        initialState = SettingContract.State,
    ) {

    override fun handleAction(action: SettingContract.Action) = Unit
}
