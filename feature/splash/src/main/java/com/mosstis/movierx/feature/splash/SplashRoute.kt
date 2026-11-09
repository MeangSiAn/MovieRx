package com.mosstis.movierx.feature.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SplashRoute(
    onNavigateToOttSelect: () -> Unit,
    onNavigateToReceipt: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateToOttSelect by rememberUpdatedState(onNavigateToOttSelect)
    val currentOnNavigateToReceipt by rememberUpdatedState(onNavigateToReceipt)

    // Ready는 지속 상태이므로 State 기반으로 다음 화면 이동을 트리거한다.
    LaunchedEffect(uiState) {
        val state = uiState
        if (state is SplashContract.State.Ready) {
            if (state.isOttSelectCompleted) {
                currentOnNavigateToReceipt()
            } else {
                currentOnNavigateToOttSelect()
            }
        }
    }

    SplashScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onExit = onExit,
        modifier = modifier,
    )
}
