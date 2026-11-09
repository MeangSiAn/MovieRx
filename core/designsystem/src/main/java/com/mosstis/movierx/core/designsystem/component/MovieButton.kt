package com.mosstis.movierx.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme

/**
 * 화면 폭을 채우는 공통 버튼.
 * [loading]이 true면 텍스트 왼쪽에 스피너를 보여주고 클릭을 막는다(비활성 색상).
 */
@Composable
fun MovieButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val colors = MovieTheme.colors

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.white,
            contentColor = colors.black,
            disabledContainerColor = colors.chipBg,
            disabledContentColor = colors.subText,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = LocalContentColor.current, // 버튼 글자색(비활성 시 subText)과 맞춘다
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(MovieSpacing.space8))
        }
        Text(
            text = text,
            style = MovieTheme.typography.sectionTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
private fun MovieButtonPreview() {
    MovieTheme {
        Column(
            modifier = Modifier.padding(MovieSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.space12),
        ) {
            MovieButton(
                text = "2개 선택 완료",
                onClick = {},
            )
            MovieButton(
                text = "선택 완료",
                onClick = {},
                enabled = false,
            )
            MovieButton(
                text = "조제 중",
                onClick = {},
                loading = true,
            )
        }
    }
}
