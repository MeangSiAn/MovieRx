package com.mosstis.movierx.feature.receipt

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mosstis.movierx.core.designsystem.component.MovieBottomBar
import com.mosstis.movierx.core.designsystem.component.MovieBottomBarItem
import com.mosstis.movierx.core.designsystem.component.MovieButton
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.receipt.model.toReceiptMovieUiModel
import com.mosstis.movierx.feature.receipt.step.ReceiptComplete
import com.mosstis.movierx.feature.receipt.step.ReceiptMaking
import com.mosstis.movierx.feature.receipt.step.ReceiptQuestionnaire
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

@Composable
fun ReceiptScreen(
    uiState: ReceiptContract.State,
    onAction: (ReceiptContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            // 하단 인셋은 MovieBottomBar가 처리하므로 위/좌우만 적용한다.
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
    ) {
        // step별로 바뀌는 영역. 버튼을 뺀 나머지 공간을 차지하고 스크롤된다.
        Box(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = MovieSpacing.screenHorizontal,
                    vertical = MovieSpacing.space16,
                ),
        ) {
            when(uiState.step) {
                ReceiptContract.Step.STEP_QUESTION -> {
                    ReceiptQuestionnaire(
                        selectedMood = uiState.selectedMood,
                        onMoodClick = { onAction(ReceiptContract.Action.SelectMood(it)) },
                        selectedPeriod = uiState.selectedPeriod,
                        onPeriodClick = { onAction(ReceiptContract.Action.SelectPeriod(it)) },
                        selectedNation = uiState.selectedNation,
                        onNationClick = { onAction(ReceiptContract.Action.SelectNation(it)) },
                        selectedTime = uiState.selectedTime,
                        onTimeClick = { onAction(ReceiptContract.Action.SelectTime(it)) },
                        onHistoryClick = {},
                    )
                }
                ReceiptContract.Step.STEP_MAKING -> {
                    // 조제 중에 도착한 추천 결과의 포스터 주소. 비어 있으면(아직 응답 전) 미리 받기를 하지 않는다.
                    val posterUrls = remember(uiState.recommendMovies) {
                        uiState.recommendMovies
                            .map { it.smallPoster }
                            .filter { it.isNotBlank() }
                    }
                    ReceiptMaking(
                        mood = uiState.selectedMood,
                        time = uiState.selectedTime,
                        posterUrls = posterUrls,
                    )
                }

                ReceiptContract.Step.STEP_COMPLETE -> {
                    // 선택한 영화가 바뀌면 처방 사유 표시 대상도 바뀌므로 key에 함께 넣는다.
                    val movies = remember(uiState.recommendMovies, uiState.selectedMovieId) {
                        uiState.recommendMovies.map { movie ->
                            movie.toReceiptMovieUiModel(showReason = movie.id == uiState.selectedMovieId)
                        }
                    }
                    ReceiptComplete(
                        issueNumber = uiState.issueNumber,
                        issuedAt = uiState.issuedAt,
                        mood = uiState.selectedMood,
                        time = uiState.selectedTime,
                        movies = movies,
                        onItemClick = { onAction(ReceiptContract.Action.SelectItem(it)) },
                        onBackClick = { onAction(ReceiptContract.Action.ResetReceipt) },
                    )
                }

            }
        }

        val isMaking = uiState.step == ReceiptContract.Step.STEP_MAKING
        val isComplete = uiState.step == ReceiptContract.Step.STEP_COMPLETE
        MovieButton(
            text = stringResource(
                if (isMaking) R.string.receipt_making_button
                else {
                    if(isComplete) R.string.receipt_prescribe_complete
                    else R.string.receipt_prescribe
                },
            ),
            onClick = {
                onAction(ReceiptContract.Action.ClickBtn)
            },
            loading = isMaking,
            modifier = Modifier.padding(
                start = MovieSpacing.screenHorizontal,
                end = MovieSpacing.screenHorizontal,
                top = MovieSpacing.space16,
                bottom = MovieSpacing.bottomButtonToTabBar,
            ),
        )

        // 보관함/MY 탭은 추후 추가
        MovieBottomBar {
            MovieBottomBarItem(
                selected = true,
                onClick = {},
                icon = painterResource(DesignSystemR.drawable.ic_tab_prescription),
                label = stringResource(R.string.receipt_tab_prescription),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReceiptScreenPreview() {
    MovieTheme {
        ReceiptScreen(
            uiState = ReceiptContract.State(),
            onAction = {},
        )
    }
}
