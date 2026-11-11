package com.mosstis.movierx.feature.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DetailRoute(
    movieId: Int,
    onBack : () -> Unit,
    modifier: Modifier = Modifier,
    // 기본값에서 movieId를 쓰므로 movieId가 viewModel보다 앞에 선언돼야 한다.
    viewModel: DetailViewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(movieId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DetailScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onBackClick = onBack,
        modifier = modifier,
    )
}
