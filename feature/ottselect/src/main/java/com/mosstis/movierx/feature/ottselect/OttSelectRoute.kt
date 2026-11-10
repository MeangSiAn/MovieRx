package com.mosstis.movierx.feature.ottselect

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun OttSelectRoute(
    onNavigateToReceipt: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OttSelectViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateToReceipt by rememberUpdatedState(onNavigateToReceipt)

    // 저장 완료(isSaved)는 지속 상태이므로 State 기반으로 다음 화면 이동을 트리거한다.
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            currentOnNavigateToReceipt()
        }
    }

    OttSelectScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onExit = onExit,
        modifier = modifier,
    )
}
