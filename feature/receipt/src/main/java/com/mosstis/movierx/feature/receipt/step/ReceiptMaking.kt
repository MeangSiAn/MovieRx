package com.mosstis.movierx.feature.receipt.step

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.imageLoader
import coil3.request.ImageRequest
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.receipt.R
import com.mosstis.movierx.feature.receipt.model.ReceiptMood
import com.mosstis.movierx.feature.receipt.model.ReceiptTime

private const val SKELETON_ROW_COUNT = 2

/**
 * 처방 step2: 선택한 문진 결과로 영화를 조제하는 중인 화면. 영화 목록 자리는 스켈레톤으로 보여준다.
 * [posterUrls]가 들어오면(추천 결과 도착) 결과 화면에서 쓸 포스터를 미리 받아 둔다.
 */
@Composable
internal fun ReceiptMaking(
    mood: ReceiptMood,
    time: ReceiptTime,
    modifier: Modifier = Modifier,
    posterUrls: List<String> = emptyList(),
) {
    // 포스터 미리 받기(prefetch).
    // 조제 중 화면은 최소 2초 보이는데 추천 API는 보통 그보다 빨리 끝난다. 그 남는 시간에 포스터를 받아
    // Coil의 메모리/디스크 캐시에 넣어 두면, 결과 화면의 AsyncImage가 같은 주소를 요청할 때 네트워크 없이 바로 그린다.
    // ImageLoader는 Context가 필요해서, ViewModel(Context 참조 금지)이 아니라 화면에서 요청한다.
    // enqueue는 비동기라 이 화면이 사라져도 Coil이 다운로드를 이어서 끝낸다.
    val context = LocalContext.current
    LaunchedEffect(posterUrls) {
        if (posterUrls.isEmpty()) return@LaunchedEffect
        val imageLoader = context.imageLoader
        posterUrls.forEach { url ->
            imageLoader.enqueue(
                ImageRequest.Builder(context)
                    .data(url)
                    .build(),
            )
        }
    }

    // 모든 스켈레톤 행이 같은 박자로 깜빡이도록 transition은 화면에 하나만 둔다.
    // 값은 by로 꺼내지 않고 State로 보관해서, 실제로 읽는 시점을 graphicsLayer 안으로 미룬다.
    val transition = rememberInfiniteTransition(label = "skeleton")
    val skeletonAlpha = transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeletonAlpha",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.receipt_making_title),
            style = MovieTheme.typography.largeTitle,
            color = MovieTheme.colors.white,
        )

        Spacer(modifier = Modifier.height(MovieSpacing.space20))
        PrescriptionPaper {
            PaperHeader(issueNumberText = stringResource(R.string.receipt_making_issuing))
            PaperLabelRow(
                label = stringResource(R.string.receipt_paper_symptom),
                value = "${stringResource(mood.labelRes)} · ${stringResource(time.labelRes)}",
            )
            PaperMovieColumnHeader()
            repeat(SKELETON_ROW_COUNT) {
                SkeletonMovieRow(alphaProvider = { skeletonAlpha.value })
                PaperDivider()
            }
        }
    }
}

/**
 * 영화 한 줄 자리. 조제가 끝나기 전까지 깜빡이는 회색 블록으로 보여준다.
 * alpha를 그리기 단계(graphicsLayer)에서만 읽어서 애니메이션 중에도 리컴포지션이 일어나지 않는다.
 */
@Composable
private fun SkeletonMovieRow(alphaProvider: () -> Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MovieSpacing.space8)
            .graphicsLayer { alpha = alphaProvider() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonBlock(width = 30.dp, height = 44.dp, shape = RoundedCornerShape(2.dp)) // 포스터
        Spacer(modifier = Modifier.width(MovieSpacing.space8))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.space8),
        ) {
            SkeletonBlock(width = 90.dp, height = 8.dp) // 제목
            SkeletonBlock(width = 60.dp, height = 8.dp) // 메타
        }
        Box(modifier = Modifier.width(ColumnDoseWidth), contentAlignment = Alignment.Center) {
            SkeletonBlock(width = 30.dp, height = 8.dp)
        }
        Box(modifier = Modifier.width(ColumnProviderWidth), contentAlignment = Alignment.CenterEnd) {
            SkeletonBlock(width = 40.dp, height = 8.dp)
        }
    }
}

@Composable
private fun SkeletonBlock(
    width: Dp,
    height: Dp,
    shape: Shape = CircleShape,
) {
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .background(SkeletonColor, shape),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D)
@Composable
private fun ReceiptMakingPreview() {
    MovieTheme {
        ReceiptMaking(
            mood = ReceiptMood.TIRED,
            time = ReceiptTime.WITHIN_120,
            modifier = Modifier.padding(MovieSpacing.screenHorizontal),
        )
    }
}
