package com.mosstis.movierx.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mosstis.movierx.core.designsystem.theme.MovieTheme

/** 화면 전체를 덮는 공통 로딩. 데이터가 오기 전 화면 자리에 둔다. */
@Composable
fun MovieLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MovieTheme.colors.mainBg),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            color = MovieTheme.colors.white,
            trackColor = MovieTheme.colors.chipBg,
            strokeWidth = 3.dp,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MovieLoadingPreview() {
    MovieTheme {
        MovieLoading()
    }
}
