package com.mosstis.movierx.feature.search

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor() :
    BaseViewModel<
        SearchContract.State,
        SearchContract.Action,
        SearchContract.Effect,
    >(
        initialState = SearchContract.State(),
    ) {

    override fun handleAction(action: SearchContract.Action) {
        when (action) {
            is SearchContract.Action.ChangeQuery -> updateState { copy(query = action.query) }
            SearchContract.Action.ClearQuery -> updateState { copy(query = "") }
        }
    }
}
