package com.mosstis.movierx.feature.detail

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.movie.model.RequestBookMark
import com.mosstis.movierx.domain.movie.model.RequestConnectionMovie
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import com.mosstis.movierx.feature.detail.DetailContract.Effect.OpenUrl
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

//@AssistedInject로 만드는 ViewModel은 Hilt가 혼자 생성할 수 없음
@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val mediaType : String,
    @Assisted private val itemId : Int,
    private val movieRepository : MovieRepository,
    private val providerRepository : ProviderRepository,

) :
    BaseViewModel<
        DetailContract.State,
        DetailContract.Action,
        DetailContract.Effect,
    >(
        initialState = DetailContract.State.Loading,
    ) {

    init {
        getMovieDetail()
    }

    /** mediaType/itemId처럼 실행 중에 정해지는 값을 받아 ViewModel을 만드는 Factory (Hilt가 구현체를 생성) **/
    @AssistedFactory
    interface Factory {
        fun create(mediaType: String, itemId: Int): DetailViewModel
    }

    override fun handleAction(action: DetailContract.Action) {
        when(action) {
            DetailContract.Action.GetMoveDetail -> {
                getMovieDetail()
            }

            DetailContract.Action.GoLink -> {

                val state = currentState as? DetailContract.State.Success ?: return
                val otts = state.movie.otts
                when {
                    otts.size > 1 -> {
                        updateState {
                            state.copy(
                                showSelectLink = true
                            )
                        }
                    }
                    otts.size == 1 -> sendEffect(OpenUrl(otts.first().link))
                    else -> sendEffect(OpenUrl(state.movie.watchLink)) // tmdb로 이동
                }
            }

            is DetailContract.Action.SelectOtt -> {
                val state = currentState as? DetailContract.State.Success ?: return
                updateState { state.copy(showSelectLink = false) }
                sendEffect(OpenUrl(action.link))
            }

            DetailContract.Action.DismissSelect -> {
                val state = currentState as? DetailContract.State.Success ?: return
                updateState { state.copy(showSelectLink = false) }
            }

            DetailContract.Action.SaveBookMark -> saveBookMark()
            DetailContract.Action.DeleteBookMark -> deleteBookMark()
        }
    }

    /** 영화 상세 가져오기 + Room 북마크 정보 옵저빙 **/
    private fun getMovieDetail() {
        updateState { DetailContract.State.Loading }
        launchCatching(
            onError = { updateState { DetailContract.State.Failed } },
        ) {

            // async는 반드시 coroutineScope 안에서 - 자식 예외가 launchCatching의 catch로 전달되도록
            coroutineScope {
                // 구독 OTT(DataStore)와 상세(API)는 서로 독립이므로 병렬 실행
                val ottDeferred = async { providerRepository.getDataStoreProvider() }
                val result = movieRepository.getMovieDetail(mediaType, itemId)
                val subscribeOtt = ottDeferred.await()

                // 1차 반영: 상세가 오자마자 화면 전환 (연관 영화는 아직 빈 목록)
                updateState { DetailContract.State.Success(movie = result, userOtts = subscribeOtt) }

                // Room에서 저장정보를 가져오자
                launch {
                    movieRepository.getTargetBookMark(itemId, mediaType).collect {
                        updateState {
                            (this as? DetailContract.State.Success)
                                ?.copy(isBookMarked = it != null)
                                ?: this
                        }
                    }
                }

                // 연관 영화는 상세 응답의 id가 필요하므로 상세 이후에 호출
                val request = RequestConnectionMovie(
                    itemId = result.id,
                    mediaType = mediaType,
                    genreIds = emptyList(),
                    provider = subscribeOtt.map { it.toInt() }
                )

                // 연관 영화 실패는 화면 전체 실패로 번지지 않게 부분 실패 허용
                val connection = runCatching {
                    movieRepository.getConnectionMovie(request)
                }.getOrNull()

                // 2차 반영: 이미 Success인 경우에만 연관 영화를 덧붙인다
                updateState {
                    (this as? DetailContract.State.Success)
                        ?.copy(connectionMovie = connection?.movies)
                        ?: this
                }
            }
        }
    }

    /** Room에 북마크 영화 정보 저장 **/
    private fun saveBookMark() {
        val state = (currentState as? DetailContract.State.Success)?.movie
        state?.let {
            val req = RequestBookMark(
                id = state.id,
                mediaType = mediaType,
                poster = state.poster,
                title = state.title,
                overView = state.content,
                savedAt = System.currentTimeMillis()
            )

            launchCatching(
                onError = {}
            ) {
                movieRepository.saveBookMark(req)
            }
        }
    }
    private fun deleteBookMark() {
        launchCatching(
            onError = {}
        ) {
            movieRepository.deleteBookMark(itemId, mediaType)
        }
    }
}
