package com.mosstis.movierx.feature.search

import androidx.lifecycle.viewModelScope
import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.movie.model.MovieQuery
import com.mosstis.movierx.domain.movie.model.RequestConnectionMovie
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val movieRepository: MovieRepository
) :
    BaseViewModel<
        SearchContract.State,
        SearchContract.Action,
        SearchContract.Effect,
    >(
        initialState = SearchContract.State(isLoading = false, isError = false),
    ) {


    // job
    private var searchJob : Job? = null
    // 다음 페이지 job (새 검색이 시작되면 같이 취소)
    private var nextPageJob : Job? = null

    init {
        observeSearch()
    }

    override fun handleAction(action: SearchContract.Action) {
        when (action) {
            is SearchContract.Action.ChangeQuery -> {
                updateState { copy(query = action.query) }
            }
            SearchContract.Action.ClearQuery -> {
                updateState { copy(query = "") }
            }
            SearchContract.Action.LoadNextPage -> loadNextPage()
            // debounce 기다리지 않고 바로 검색. distinctUntilChanged를 안 거치므로 실패 후 같은 검색어로 재시도도 된다
            SearchContract.Action.Search -> search(currentState.query.trim())
            
            is SearchContract.Action.ClickMovie -> {
                sendEffect(SearchContract.Effect.NavigateToDetail(action.mediaType, action.itemId))
            }
        }
    }

    /** 검색 observee **/
    private fun observeSearch() {
        uiState.map { it.query.trim() }
            .distinctUntilChanged()
            .debounce(300.milliseconds)
            .onEach { search(it) }
            .launchIn(viewModelScope)
    }

    /** 검색하기 **/
    private fun search(keyWord : String) {
        searchJob?.cancel()
        nextPageJob?.cancel() // 이전 검색어의 다음 페이지가 새 결과에 붙지 않게

        if (keyWord.isEmpty()) {
            updateState { copy(isLoading = false, isLoadingMore = false, isError = false, searchMovies = emptyList(), currentPage = 1, totalPage = 1, totalCount = 0) }
            return
        }

        updateState { copy(isLoading = true, isLoadingMore = false, isError = false) }
        searchJob = launchCatching(
            onError = { updateState { copy(isLoading = false, isError = true, searchMovies = emptyList()) } }
        ) {
            val result = movieRepository.getSearchMovies(
                RequestConnectionMovie(
                    keyWord = keyWord,
                    count = PAGE_SIZE,
                    mediaType = MovieQuery.MEDIA_TYPE_ALL,
                ),
            )
            updateState {
                copy(
                    isLoading = false,
                    searchMovies = result.movies,
                    currentPage = result.page,
                    totalPage = result.totalPage,
                    totalCount = result.total,
                )
            }
        }
    }

    /** 다음 페이지 불러와서 기존 결과 뒤에 붙이기 **/
    private fun loadNextPage() {
        val state = currentState
        // 첫 검색 중이거나, 이미 불러오는 중이거나, 마지막 페이지면 무시 (스크롤 중 여러 번 들어와도 한 번만 요청)
        if (state.isLoading || state.isLoadingMore || state.currentPage >= state.totalPage) return
        val keyWord = state.query.trim()
        if (keyWord.isEmpty()) return

        updateState { copy(isLoadingMore = true) }
        nextPageJob = launchCatching(
            // 실패해도 이미 보던 결과는 그대로 둔다. 다시 끝에 닿으면 재시도된다
            onError = { updateState { copy(isLoadingMore = false) } }
        ) {
            val result = movieRepository.getSearchMovies(
                RequestConnectionMovie(
                    keyWord = keyWord,
                    page = state.currentPage + 1,
                    count = PAGE_SIZE,
                    mediaType = MovieQuery.MEDIA_TYPE_ALL,
                ),
            )
            updateState {
                copy(
                    isLoadingMore = false,
                    // 페이지 사이에 데이터가 바뀌면 같은 작품이 또 올 수 있어 중복 제거 (LazyColumn key 중복 크래시 방지)
                    searchMovies = (searchMovies + result.movies).distinctBy { it.mediaType to it.id },
                    currentPage = result.page,
                    totalPage = result.totalPage,
                )
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
