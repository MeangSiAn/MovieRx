package com.mosstis.movierx.feature.explore

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.domain.movie.model.MovieQuery
import com.mosstis.movierx.domain.movie.model.RequestTitles
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import com.mosstis.movierx.feature.explore.model.ExploreTab
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject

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


    // VM 처음 만들어질 때 한번만 탐 (화면 회전해도 다시 안탐)
    init {
        getInitData()
    }

    // 화면에서 넘어온 액션 처리
    override fun handleAction(action: ExploreContract.Action) {
        when(action) {
            // 전체/영화/시리즈 탭 누르면 선택값만 바꿈
            is ExploreContract.Action.OnTabClick -> {
                updateState { copy(selectType = action.type) }
                updateOttItems()
            }
            // OTT 누르면 선택 OTT id 바꿈
            is ExploreContract.Action.OnOttClick -> {
                updateState { copy(selectOttId = action.ottId, selectOttName = action.ottName) }
                updateOttItems()
            }
        }
    }

    // 첫 진입 데이터 세팅
    // OTT목록이랑 배너는 동시에 요청하고, 하나 실패해도 나머지는 살림 (실패한건 빈 리스트)
    // 그다음 첫번째 OTT로 TOP 리스트 가져와서 한번에 State 반영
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

                // 처음엔 OTT목록 첫번째꺼를 선택된걸로 둠
                val selectOttId = providersItems.first().id.toInt()

                // 선택된 OTT의 인기순 리스트 (TOP 10 영역)

                val movieReq = RequestTitles(
                    sort = MovieQuery.SORT_POPULARITY,
                    mediaType = currentState.selectType.mediaType,
                    providerId = selectOttId,
                )
                val movieItems = try {
                    movieRepository.getTitles(movieReq).movies
                } catch (e : CancellationException) {
                    throw e
                } catch (e : Exception) {
                    emptyList()
                }

                updateState {
                    copy(
                        isLoading = false,
                        bannerItems = bannerItems,
                        providers = providersItems,
                        selectType = ExploreTab.ALL,
                        selectOttId = providersItems.first().id.toInt(),
                        selectOttName = providersItems.first().ottNameKo,
                        ottContentsItems = movieItems
                    )
                }
            }
        }
    }

    // OTT 바뀌었을때 TOP 리스트만 다시 가져옴
    // 실패하면 빈 리스트로 두고 로딩만 끔
    private fun updateOttItems() {
        updateState { copy(isLoading = true) }
        launchCatching(
            onError = {
                updateState { copy(isLoading = false) }
            }
        ) {
            val movieReq = RequestTitles(
                sort = MovieQuery.SORT_POPULARITY,
                mediaType = currentState.selectType.mediaType,
                providerId = currentState.selectOttId,
            )
            val movieItems = try {
                movieRepository.getTitles(movieReq).movies
            } catch (e : CancellationException) {
                throw e
            } catch (e : Exception) {
                emptyList()
            }
            updateState {
                copy(
                    isLoading = false,
                    ottContentsItems = movieItems
                )
            }
        }
    }

}
