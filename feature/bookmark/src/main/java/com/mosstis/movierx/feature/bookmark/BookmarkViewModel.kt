package com.mosstis.movierx.feature.bookmark

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import com.mosstis.movierx.feature.bookmark.model.toDayUiModels
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BookmarkViewModel @Inject constructor(
    private val movieRepository : MovieRepository
) :
    BaseViewModel<
        BookmarkContract.State,
        BookmarkContract.Action,
        BookmarkContract.Effect,
    >(
        initialState = BookmarkContract.State(isLoading = true),
    ) {

    init {
        getBookMarkList()
    }

    override fun handleAction(action: BookmarkContract.Action) {
        when (action) {
            is BookmarkContract.Action.ClickMovie -> {
                sendEffect(BookmarkContract.Effect.NavigateToDetail(action.mediaType, action.itemId))
            }
        }
    }

    private fun getBookMarkList() {
        launchCatching(
            onError = { updateState { copy(isLoading = false) } }
        ) {
            movieRepository.getBookMarkList().collect { bookmarks ->
                updateState {
                    copy(
                        isLoading = false,
                        totalCount = bookmarks.size,
                        days = bookmarks.toDayUiModels(),
                    )
                }
            }
        }
    }
}
