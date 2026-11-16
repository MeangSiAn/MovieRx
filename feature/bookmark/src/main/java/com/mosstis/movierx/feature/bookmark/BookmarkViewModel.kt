package com.mosstis.movierx.feature.bookmark

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BookmarkViewModel @Inject constructor() :
    BaseViewModel<
        BookmarkContract.State,
        BookmarkContract.Action,
        BookmarkContract.Effect,
    >(
        initialState = BookmarkContract.State,
    ) {

    override fun handleAction(action: BookmarkContract.Action) = Unit
}
