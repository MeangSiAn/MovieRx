package com.mosstis.movierx.feature.explore

import androidx.lifecycle.viewModelScope
import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.movie.model.MovieQuery
import com.mosstis.movierx.domain.movie.model.RequestTitles
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject
import kotlin.Int
import kotlin.collections.List

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val movieRepository : MovieRepository,
    private val providerRepository : ProviderRepository
) :
    BaseViewModel<
        ExploreContract.State,
        ExploreContract.Action,
        ExploreContract.Effect,
    >(
        initialState = ExploreContract.State(isLoading = true),
    ) {


    init {
        getInitData()
    }

    override fun handleAction(action: ExploreContract.Action) = Unit

    private fun getInitData() {
        launchCatching(
            onError = {
                updateState { copy(isLoading = false) }
            }
        ) {

            supervisorScope {
                val latestReq = RequestTitles(
                    sort = MovieQuery.SORT_LATEST,
                    origin = MovieQuery.ORIGIN_KOREAN,
                )
                val providers = async { providerRepository.getProviders() } // OTT 리스트
                val banners = async { movieRepository.getTitles(latestReq) } // 배너용 영화 리스트

                // Ott 가져오기 처리
                val providersItems = try {
                    providers.await().providers
                }catch (e : CancellationException) {
                    throw e
                }catch (e : Exception) {
                    emptyList()
                }

                // 배너 영화리스트 가져오기 처리
                val bannerItems = try {
                    banners.await().movies
                }catch (e : CancellationException) {
                    throw e
                }catch (e : Exception) {
                    emptyList()
                }

                updateState {
                    copy(
                        isLoading = false,
                        bannerItems = bannerItems,
                        providers = providersItems
                    )
                }
            }
        }

    }
}
