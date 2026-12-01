package com.mosstis.movierx.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun SearchRoute(
    onBack: () -> Unit,
    onNavigateToDetail: (mediaType : String, itemId : Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEffect.collect { effect ->
                when(effect) {
                    is SearchContract.Effect.NavigateToDetail -> {
                        currentOnNavigateToDetail(effect.mediaType, effect.itemId)
                    }
                }
            }
        }
    }

    SearchScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onCancelClick = onBack,
        modifier = modifier,
    )
}
