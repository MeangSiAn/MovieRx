package com.mosstis.movierx.feature.detail

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async

//@AssistedInject로 만드는 ViewModel은 Hilt가 혼자 생성할 수 없음
@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val movieId : Int,
    private val movieRepository : MovieRepository,
    private val providerRepository : ProviderRepository
) :
    BaseViewModel<
        DetailContract.State,
        DetailContract.Action,
        DetailContract.Effect,
    >(
        initialState = DetailContract.State.Loading,
    ) {

    init {
        getMoveDetail()
    }

    /** movieId처럼 실행 중에 정해지는 값을 받아 ViewModel을 만드는 Factory (Hilt가 구현체를 생성) **/
    @AssistedFactory
    interface Factory {
        fun create(movieId: Int): DetailViewModel
    }

    override fun handleAction(action: DetailContract.Action) {
        when(action) {
            DetailContract.Action.GetMoveDetail -> {
                getMoveDetail()
            }

            DetailContract.Action.GoLink -> {
                if(currentState as? DetailContract.State.Success != null) {
                    sendEffect(DetailContract.Effect.OpenUrl((currentState as DetailContract.State.Success).movie.watchLink))
                }
            }
        }
    }

    private fun getMoveDetail() {
        updateState { DetailContract.State.Loading }
        launchCatching(
            onError = { updateState { DetailContract.State.Failed } },
        ) {
            val subscribeOtt = providerRepository.getDataStoreProvider() // 사용자 구독 정보부터 먼저 가져오자
            val result = movieRepository.getMovieDetail(movieId)
            updateState { DetailContract.State.Success(movie = result, userOtts = subscribeOtt) }
        }
    }
}
