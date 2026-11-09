package com.mosstis.movierx.feature.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mosstis.movierx.core.designsystem.component.MovieAlertDialog
import com.mosstis.movierx.core.designsystem.theme.LocalBgColor
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme

@Composable
fun SplashScreen(
    uiState: SplashContract.State,
    onAction: (SplashContract.Action) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBgColor.current
    val progress by animateFloatAsState(
        targetValue = uiState.progress / 100f,
        label = "splashProgress",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = MovieSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.groupGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.splash_title),
                style = MovieTheme.typography.largeBigTitle,
                color = MovieTheme.colors.white,
            )
            Text(
                text = stringResource(R.string.splash_sub),
                style = MovieTheme.typography.smallText,
                color = MovieTheme.colors.subText,
                textAlign = TextAlign.Center,
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = MovieSpacing.screenHorizontal,
                    vertical = MovieSpacing.space24,
                ),
            color = colors.white,
            trackColor = colors.chipBg,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }

    if (uiState is SplashContract.State.Failed) {
        MovieAlertDialog(
            message = stringResource(R.string.splash_failed_message),
            confirmText = stringResource(R.string.splash_retry),
            onConfirm = { onAction(SplashContract.Action.Retry) },
            dismissText = stringResource(R.string.splash_cancel),
            onDismiss = onExit,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenCheckingPreview() {
    MovieTheme {
        SplashScreen(uiState = SplashContract.State.Checking, onAction = {}, onExit = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenFailedPreview() {
    MovieTheme {
        SplashScreen(uiState = SplashContract.State.Failed, onAction = {}, onExit = {})
    }
}
