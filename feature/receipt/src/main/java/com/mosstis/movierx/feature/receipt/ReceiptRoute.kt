package com.mosstis.movierx.feature.receipt

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun ReceiptRoute(
    onNavigateToDetail: (mediaType : String, itemId : Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReceiptViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current     // Toast 표시용
    val resources = LocalResources.current // 문자열 조회용 (Configuration 변경 시 갱신됨)
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)

    // 일회성 이벤트(Effect)는 화면이 STARTED일 때만 수집한다.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEffect.collect { effect ->
                when (effect) {
                    is ReceiptContract.Effect.ShowError -> {
                        Toast.makeText(context, resources.getString(effect.messageRes), Toast.LENGTH_SHORT).show()
                    }

                    is ReceiptContract.Effect.NavigateToDetail -> {
                        currentOnNavigateToDetail(effect.mediaType, effect.itemId)
                    }
                }
            }
        }
    }



    ReceiptScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}
