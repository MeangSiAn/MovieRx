package com.mosstis.movierx.feature.ottselect

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mosstis.movierx.core.designsystem.component.MovieAlertDialog
import com.mosstis.movierx.core.designsystem.component.MovieButton
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme

@Composable
fun OttSelectScreen(
    uiState: OttSelectContract.State,
    onAction: (OttSelectContract.Action) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.groupGapSmall),
            horizontalArrangement = Arrangement.spacedBy(MovieSpacing.groupGapSmall),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.padding(
                        top = 32.dp,
                        bottom = MovieSpacing.space16,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.ott_select_title),
                        style = MovieTheme.typography.largeTitle,
                        color = MovieTheme.colors.white,
                    )
                    Text(
                        modifier = Modifier.padding(top = 8.dp),
                        text = stringResource(R.string.ott_select_sub),
                        style = MovieTheme.typography.smallText,
                        color = MovieTheme.colors.subText,
                    )
                }
            }

            items(
                items = uiState.providers,
                key = { it.id },
            ) { provider ->
                OttSelectItem(
                    provider = provider,
                    isSelected = provider.id in uiState.selectedIds,
                    onSelectedChange = {
                        onAction(OttSelectContract.Action.SelectOtt(provider.id))
                    },
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    modifier = Modifier.padding(top = 8.dp),
                    text = stringResource(R.string.ott_select_change_info),
                    style = MovieTheme.typography.smallText,
                    color = MovieTheme.colors.subText,
                )
            }
        }

        val movieBtnText = if(uiState.selectProviderCount > 0) {
            stringResource(R.string.ott_select_movie_btn, uiState.selectProviderCount)
        } else {
            stringResource(R.string.ott_select_movie_btn_no_select)
        }
        MovieButton(
            text = movieBtnText,
            onClick = {
                onAction(OttSelectContract.Action.SaveOtt)
            },
            modifier = Modifier.padding(MovieSpacing.screenHorizontal),
        )
    }

    uiState.loadErrorMessageRes?.let { messageRes ->
        MovieAlertDialog(
            message = stringResource(messageRes),
            confirmText = stringResource(R.string.ott_select_retry),
            onConfirm = { onAction(OttSelectContract.Action.RetryLoad) },
            dismissText = stringResource(R.string.ott_select_cancel),
            onDismiss = onExit, // 취소 → 앱 종료
        )
    }
}



@Preview(showBackground = true)
@Composable
private fun OttSelectScreenPreview() {
    MovieTheme {
        OttSelectScreen(
            uiState = OttSelectContract.State(isLoading = false),
            onAction = {},
            onExit = {},
        )
    }
}
