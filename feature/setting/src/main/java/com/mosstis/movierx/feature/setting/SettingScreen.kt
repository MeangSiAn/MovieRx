package com.mosstis.movierx.feature.setting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mosstis.movierx.core.designsystem.theme.MovieTheme

@Composable
fun SettingScreen(
    uiState: SettingContract.State,
    onAction: (SettingContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize())
}

@Preview(showBackground = true)
@Composable
private fun SettingScreenPreview() {
    MovieTheme {
        SettingScreen(
            uiState = SettingContract.State,
            onAction = {},
        )
    }
}
