package com.mosstis.movierx.feature.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun DetailRoute(
    mediaType: String,
    itemId: Int,
    onBack : () -> Unit,
    modifier: Modifier = Modifier,
    // 기본값에서 mediaType/itemId를 쓰므로 viewModel보다 앞에 선언돼야 한다.
    viewModel: DetailViewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(mediaType, itemId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEffect.collect { effect ->
                when(effect) {
                    is DetailContract.Effect.OpenUrl -> {
                        runCatching {
                            uriHandler.openUri(effect.url)
                        }.onSuccess {

                        }.onFailure {

                        }
                    }
                }
            }
        }
    }

    DetailScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onBackClick = onBack,
        modifier = modifier,
    )
}
