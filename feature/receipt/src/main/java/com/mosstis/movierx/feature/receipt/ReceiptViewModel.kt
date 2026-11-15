package com.mosstis.movierx.feature.receipt

import com.mosstis.movierx.core.presentation.base.BaseViewModel
import com.mosstis.movierx.core.presentation.error.messageRes
import com.mosstis.movierx.domain.movie.model.RequestMovie
import com.mosstis.movierx.domain.movie.model.RequestRecommendMovie
import com.mosstis.movierx.domain.movie.repository.MovieRepository
import com.mosstis.movierx.domain.provider.repository.ProviderRepository
import com.mosstis.movierx.feature.receipt.ReceiptContract.Step
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ReceiptViewModel @Inject constructor(
    private val providerRepository : ProviderRepository,
    private val movieRepository: MovieRepository
) :
    BaseViewModel<
        ReceiptContract.State,
        ReceiptContract.Action,
        ReceiptContract.Effect,
    >(
        initialState = ReceiptContract.State(),
    ) {

    init {
        getProvider()
    }
    override fun handleAction(action: ReceiptContract.Action) {
        when (action) {
            is ReceiptContract.Action.SelectMood -> {
                // 기분은 하나만 고를 수 있으므로 새로 고른 값으로 교체한다.
                updateState { copy(selectedMood = action.mood) }
            }
            is ReceiptContract.Action.SelectPeriod -> {
                updateState { copy(selectedPeriod = action.period) }
            }
            is ReceiptContract.Action.SelectNation -> {
                updateState { copy(selectedNation = action.nation) }
            }
            is ReceiptContract.Action.SelectTime -> {
                updateState { copy(selectedTime = action.time) }
            }
            is ReceiptContract.Action.SelectItem -> {
                updateState { copy(selectedMovieId = action.movieId) }
            }

            ReceiptContract.Action.ResetReceipt -> {
                updateState {
                    copy(
                        step = Step.STEP_QUESTION
                    )
                }
            }

            ReceiptContract.Action.ClickBtn -> {
                when (uiState.value.step) {
                    Step.STEP_QUESTION -> { // 문진표 작성
                        getRecommendMovie()
                    }
                    Step.STEP_MAKING -> Unit   // 문진표 생성중
                    Step.STEP_COMPLETE -> { // 문진표 생성 완료 -> 상세화면 이동
                        // 상세 조회 경로에 movie/tv 구분이 필요하므로 선택한 작품의 mediaType도 함께 넘긴다
                        val selected = currentState.recommendMovies
                            .firstOrNull { it.id == currentState.selectedMovieId }
                        selected?.let {
                            sendEffect(ReceiptContract.Effect.NavigateToDetail(it.mediaType, it.id))
                        }
                    }
                }
            }
        }
    }

    /** 저장된 구독중인 ott를 미리 가져온다. **/
    private fun getProvider() {
        updateState { copy(isLoading = true) }
        launchCatching(
            onError = {
                updateState { copy(isLoading = false) }
            }
        ) {
            val savedProviders = providerRepository.getDataStoreProvider()
            updateState {
                copy(
                    isLoading = false,
                    savedProviders = savedProviders
                )
            }
        }
    }

    /** 사용자가 설정한 조건에 추천 영화를 가져온다  **/
    private fun getRecommendMovie() {
        updateState {
            copy(
                isLoading = true,
                step = Step.STEP_MAKING,
                // 다시 처방받는 경우 이전 결과가 남아 있으면 조제 중 화면이 옛 포스터를 미리 받으므로 비운다.
                recommendMovies = emptyList(),
            )
        }
        launchCatching(
            onError = { error ->
                updateState {
                    copy(
                        isLoading = false,
                        step = Step.STEP_QUESTION,
                        recommendMovies = emptyList(),
                    )
                }
                sendEffect(ReceiptContract.Effect.ShowError(error.messageRes())) // 에러 Toast
            }
        ) {
            val request = RequestRecommendMovie(
                mediaType = RequestMovie.MEDIA_TYPE_ALL,
                origin = uiState.value.selectedNation.origin,
                // "5년 이내"면 올해 - 5년부터. 상관없음이면 null → 파라미터 생략
                yearFrom = uiState.value.selectedPeriod.yearsAgo?.let { currentYear() - it },
                genreIds = uiState.value.selectedMood.genreIds,
                provider = uiState.value.savedProviders.map { it.toInt() }.toList(),
                maxRuntime = uiState.value.selectedTime.maxRuntimeMinutes
            )

            val result = coroutineScope {
                // 너무 빠르게 가져오지말고 최소 2초 딜레이를 만들자
                val minDelay = async {
                    delay(2000L.milliseconds)
                }
                val response = async {
                    val data = movieRepository.getRecommendMovie(request)
                    // 결과 화면 전환(STEP_COMPLETE)은 최소 2초 뒤지만, 영화 목록은 받는 즉시 State에 넣는다.
                    // 조제 중 화면(ReceiptMaking)이 이 목록으로 포스터를 미리 받아 두면,
                    // 결과 화면에서는 Coil 캐시에서 바로 그려져 회색 칸이 보이는 시간이 줄어든다.
                    updateState { copy(recommendMovies = data.movies) }
                    data
                }
                minDelay.await()
                val data = response.await()
                updateState {
                    copy(
                        isLoading = false,
                        recommendMovies = data.movies,
                        step = Step.STEP_COMPLETE,
                        issueNumber = createIssueNumber(),
                        issuedAt = formatIssuedAt(Date()),
                        // 첫 번째 영화를 기본 선택. 결과가 비어 있으면 선택 없음
                        selectedMovieId = data.movies.firstOrNull()?.id,
                    )
                }
            }

        }
    }

    /** 교부번호: 영문 대문자 + 숫자 랜덤 10자리 (예: A1B2C3D4E5) */
    private fun createIssueNumber(): String =
        (1..ISSUE_NUMBER_LENGTH)
            .map { ISSUE_NUMBER_CHARS.random() }
            .joinToString("")

    /** 올해 연도. minSdk 24라 java.time 대신 Calendar를 쓴다. */
    private fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    /** 발급 시각: 2026. 11. 03. 21:42 형식. minSdk 24라 java.time 대신 SimpleDateFormat을 쓴다. */
    private fun formatIssuedAt(date: Date): String =
        SimpleDateFormat(ISSUED_AT_PATTERN, Locale.KOREA).format(date)

    private companion object {
        const val ISSUE_NUMBER_LENGTH = 10
        val ISSUE_NUMBER_CHARS = ('A'..'Z') + ('0'..'9')
        const val ISSUED_AT_PATTERN = "yyyy. MM. dd. HH:mm"
    }
}
