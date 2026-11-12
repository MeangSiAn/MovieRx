package com.mosstis.movierx.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.component.MovieButton
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.domain.movie.model.MoviePerson
import com.mosstis.movierx.feature.detail.model.DetailCastUiModel
import com.mosstis.movierx.feature.detail.model.DetailWatchProviderUiModel
import com.mosstis.movierx.feature.detail.model.toUiModels
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

private val HeroHeight = 300.dp
private val TopBarHeight = 56.dp
private val CardShape = RoundedCornerShape(10.dp)
private const val OVERVIEW_COLLAPSED_LINES = 2
private const val CAST_COLLAPSED_COUNT = 3

@Composable
fun DetailScreen(
    uiState: DetailContract.State,
    onAction: (DetailContract.Action) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // TODO: State/Action 연결
    when(uiState) {
        DetailContract.State.Failed -> {}
        DetailContract.State.Loading -> {}
        is DetailContract.State.Success -> {
            DetailContent(
                backdropUrl = uiState.movie.poster,
                title = uiState.movie.title,
                metaText = stringResource(
                    R.string.detail_meta,
                    uiState.movie.year,
                    uiState.movie.genres.firstOrNull()?.name.orEmpty(),
                    uiState.movie.runningTime,
                    uiState.movie.point,
                ),
                isWatched = false,
                onWatchedClick = {},
                overview = uiState.movie.content,
                providers = uiState.movie.otts.toUiModels(subscribedIds = uiState.userOtts.map { it.toInt() }.toSet()),
                directorList = uiState.movie.directors.toUiModels(),
                castList = uiState.movie.cast.toUiModels(),
                watchLinkProviderName = "",
                onWatchLinkClick = { onAction(DetailContract.Action.GoLink) },
                onBackClick = onBackClick,
                modifier = modifier,
            )
        }
    }
}

/** 영화 상세 화면. 데이터는 전부 파라미터로 받는다(상태 없음). */
@Composable
internal fun DetailContent(
    backdropUrl: String?,                         // 상단 배경 이미지
    title: String,                                // 리틀 포레스트
    metaText: String,                             // 2018 · 드라마 · 103분 · 평점 7.4
    isWatched: Boolean,                           // 이미 봤어요 선택 여부
    onWatchedClick: () -> Unit,
    overview: String,                             // 줄거리
    providers: List<DetailWatchProviderUiModel>,  // 볼 수 있는 곳
    directorList : List<DetailCastUiModel>,        // 감독진
    castList : List<DetailCastUiModel>,           // 출연진
    watchLinkProviderName: String,                // 하단 버튼 "넷플릭스 시청 링크 열기"
    onWatchLinkClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val heroHeightPx = with(density) { HeroHeight.toPx() }
    val topBarHeightPx = with(density) { TopBarHeight.toPx() }
    val bgColor = MovieTheme.colors.mainBg

    // 0f(펼침) ~ 1f(본문이 상단 바 밑까지 올라와 사진이 다 가려짐).
    // 값이 아닌 람다로 두고 drawBehind/graphicsLayer 안에서 호출해야 스크롤마다 recomposition이 안 일어난다.
    val collapseFraction = {
        (scrollState.value / (heroHeightPx - topBarHeightPx)).coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovieTheme.colors.mainBg),
    ) {
        // 버튼을 뺀 나머지 영역. Box는 나중에 쓴 자식이 위에 그려진다: Hero → 스크롤 본문 → 뒤로가기
        Box(modifier = Modifier.weight(1f)) {
            // 1층: 고정 Hero (스크롤 밖이라 움직이지 않음)
            DetailHero(
                backdropUrl = backdropUrl,
                title = title,
                metaText = metaText,
                modifier = Modifier.graphicsLayer {
                    // scrollState를 여기(그리기 단계)서 읽어야 스크롤마다 recomposition이 안 일어난다.
                    translationY = -scrollState.value * 0.5f // 본문보다 절반 속도로 올라감
                    alpha = 1f - (scrollState.value / heroHeightPx).coerceIn(0f, 1f) // 덮일수록 흐려짐
                },
            )

            // 2층: 스크롤 레이어
            Column(modifier = Modifier.verticalScroll(scrollState)) {
                // 투명 빈칸: 처음엔 Hero가 보이게 자리만 비워 둔다
                Spacer(modifier = Modifier.height(HeroHeight))

                // 불투명 본문: 스크롤하면 Hero 위를 덮는다 (배경이 없으면 Hero가 비쳐 보임)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MovieTheme.colors.mainBg)
                        .padding(horizontal = MovieSpacing.screenHorizontal),
                ) {
                    Spacer(modifier = Modifier.height(MovieSpacing.space16))
                    WatchedButton(
                        isWatched = isWatched,
                        onClick = onWatchedClick,
                    )

                    Spacer(modifier = Modifier.height(MovieSpacing.space16))
                    Overview(text = overview)

                    Spacer(modifier = Modifier.height(MovieSpacing.space24))
                    Text(
                        text = stringResource(R.string.detail_where_to_watch),
                        style = MovieTheme.typography.body,
                        color = MovieTheme.colors.subText,
                    )
                    Spacer(modifier = Modifier.height(MovieSpacing.groupGap))
                    WatchProviderList(providers = providers)
                    Spacer(modifier = Modifier.height(MovieSpacing.space16))
                    DirectorView(directors = directorList)
                    Spacer(modifier = Modifier.height(MovieSpacing.space16))
                    CastListView(humanList = castList, titleText = stringResource(R.string.detail_cast_title))
                }
            }

            // 3층: 상단 바 (뒤로가기 + 제목). 맨 위라 본문이 올라와도 항상 보이고 눌린다.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // 배경: 스크롤할수록 진해져서 아래로 지나가는 본문을 가린다
                    .drawBehind { drawRect(bgColor.copy(alpha = collapseFraction())) }
                    .statusBarsPadding()
                    .height(TopBarHeight)
                    .padding(start = MovieSpacing.screenHorizontal - MovieSpacing.space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(DesignSystemR.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.detail_back),
                        tint = MovieTheme.colors.white,
                    )
                }
                Text(
                    text = title,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { alpha = collapseFraction() }, // Hero 제목이 덮일수록 나타남
                    style = MovieTheme.typography.sectionTitle,
                    color = MovieTheme.colors.white,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        MovieButton(
            text = stringResource(R.string.detail_watch_link, watchLinkProviderName),
            onClick = onWatchLinkClick,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(
                    horizontal = MovieSpacing.screenHorizontal,
                    vertical = MovieSpacing.space16,
                ),
        )
    }
}

/** 상단 배경 이미지 + 아래로 갈수록 배경색에 섞이는 그라데이션 + 제목/메타. 상태바 뒤까지 그린다. */
@Composable
private fun DetailHero(
    backdropUrl: String?,
    title: String,
    metaText: String,
    modifier: Modifier = Modifier,
) {
    val bgColor = MovieTheme.colors.mainBg

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HeroHeight),
    ) {
        AsyncImage(
            model = backdropUrl,
            contentDescription = null, // 장식용 이미지 (제목이 아래 텍스트로 있음)
            modifier = Modifier
                .fillMaxSize()
                .background(MovieTheme.colors.cardBg), // 로딩 중 / 이미지 없을 때
            contentScale = ContentScale.FillBounds,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to bgColor.copy(alpha = 0.3f), // 상단: 뒤로가기 아이콘이 잘 보이게 살짝 어둡게
                        0.5f to Color.Transparent,
                        1f to bgColor,                    // 하단: 화면 배경과 자연스럽게 이어짐
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = MovieSpacing.screenHorizontal),
        ) {
            Text(
                text = title,
                style = MovieTheme.typography.largeTitle,
                color = MovieTheme.colors.white,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space4))
            Text(
                text = metaText,
                style = MovieTheme.typography.body,
                color = MovieTheme.colors.subText,
            )
        }
    }
}

/** "✓ 이미 봤어요" 토글 버튼. 선택되면 밝게 강조한다. */
@Composable
private fun WatchedButton(
    isWatched: Boolean,
    onClick: () -> Unit,
) {
    val colors = MovieTheme.colors
    val contentColor = if (isWatched) colors.white else colors.subText

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(CardShape)
            .background(if (isWatched) colors.selectedBg else colors.cardBg)
            .toggleable(
                value = isWatched,
                role = Role.Checkbox,
                onValueChange = { onClick() },
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_check),
            contentDescription = null, // 옆 텍스트가 같은 의미를 전달한다
            modifier = Modifier.size(16.dp),
            tint = contentColor,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space8))
        Text(
            text = stringResource(R.string.detail_watched),
            style = MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
        )
    }
}

/**
 * 줄거리. 기본 2줄까지 보여주고, 넘치면 "더보기"로 펼친다.
 * 펼침 여부는 화면 안에서만 쓰는 UI 상태라 ViewModel이 아닌 rememberSaveable로 둔다(회전해도 유지).
 */
@Composable
private fun Overview(text: String) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var hasOverflow by rememberSaveable { mutableStateOf(false) }

    Text(
        text = text,
        style = MovieTheme.typography.body,
        color = MovieTheme.colors.white,
        maxLines = if (isExpanded) Int.MAX_VALUE else OVERVIEW_COLLAPSED_LINES,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            // 접힌 상태에서 잘렸는지 확인해 "더보기" 노출 여부를 정한다.
            if (!isExpanded) hasOverflow = result.hasVisualOverflow
        },
    )
    if (hasOverflow || isExpanded) {
        Spacer(modifier = Modifier.height(MovieSpacing.space4))
        Text(
            text = stringResource(if (isExpanded) R.string.detail_fold else R.string.detail_more),
            modifier = Modifier.clickable { isExpanded = !isExpanded },
            style = MovieTheme.typography.meta.copy(textDecoration = TextDecoration.Underline),
            color = MovieTheme.colors.subText,
        )
    }
}

/** 볼 수 있는 곳 카드: OTT 이름 + 구독/대여 상태. 줄 사이에 구분선. */
@Composable
private fun WatchProviderList(providers: List<DetailWatchProviderUiModel>) {
    if (providers.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MovieTheme.colors.cardBg),
    ) {
        providers.forEachIndexed { index, provider ->
            if (index > 0) {
                HorizontalDivider(thickness = 1.dp, color = MovieTheme.colors.chipBg)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MovieSpacing.space16, vertical = MovieSpacing.space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = provider.imgLogo,
                    contentDescription = null, // 옆 텍스트(OTT 이름)가 같은 의미를 전달한다
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MovieTheme.colors.chipBg), // 로딩 중 / 이미지 없을 때
                    contentScale = ContentScale.Fit,
                )
                Spacer(modifier = Modifier.width(MovieSpacing.space8))
                Text(
                    text = provider.name,
                    modifier = Modifier.weight(1f),
                    style = MovieTheme.typography.body,
                    color = MovieTheme.colors.white,
                )
                Text(
                    text = stringResource(
                        if (provider.isSubscribed) R.string.detail_subscribed else R.string.detail_not_subscribed,
                    ),
                    style = if (provider.isSubscribed) {
                        MovieTheme.typography.meta.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MovieTheme.typography.meta
                    },
                    color = if (provider.isSubscribed) MovieTheme.colors.white else MovieTheme.colors.subText,
                )
            }
        }
    }
}
/** 감독 정보 **/
@Composable
fun DirectorView(modifier: Modifier = Modifier, directors : List<DetailCastUiModel>) {
    CastListView(humanList = directors, titleText = stringResource(R.string.detail_director_title))
}

/** 출연진 정보 **/
@Composable
fun CastListView(
    modifier: Modifier = Modifier,
    titleText: String,
    humanList : List<DetailCastUiModel>
) {
    // 펼침 여부는 화면 안에서만 쓰는 UI 상태라 rememberSaveable로 둔다(회전해도 유지).
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val visibleCast = if (isExpanded) humanList else humanList.take(CAST_COLLAPSED_COUNT)

    Text(
        text = titleText,
        style = MovieTheme.typography.body,
        color = MovieTheme.colors.subText,
    )
    Spacer(modifier = Modifier.height(MovieSpacing.groupGap))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MovieTheme.colors.cardBg),
    ) {
        visibleCast.forEach {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MovieSpacing.space16, vertical = MovieSpacing.space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {

                AsyncImage(
                    model = it.castImg,
                    contentDescription = null, // 옆 텍스트(OTT 이름)가 같은 의미를 전달한다
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MovieTheme.colors.chipBg), // 로딩 중 / 이미지 없을 때
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(MovieSpacing.space8))
                Column(
                    modifier.weight(1f)
                ) {
                    Text(
                        text = it.name,
                        style = MovieTheme.typography.body,
                        color = MovieTheme.colors.white,
                    )
                    Spacer(modifier = Modifier.width(MovieSpacing.space2))
                    Text(
                        text = it.character,
                        style = MovieTheme.typography.meta,
                        color = MovieTheme.colors.subText,
                    )
                }
            }
        }
    }
    if (humanList.size > CAST_COLLAPSED_COUNT) {
        Spacer(modifier = Modifier.height(MovieSpacing.space4))
        Text(
            text = stringResource(if (isExpanded) R.string.detail_fold else R.string.detail_more),
            modifier = Modifier.clickable { isExpanded = !isExpanded },
            style = MovieTheme.typography.meta.copy(textDecoration = TextDecoration.Underline),
            color = MovieTheme.colors.subText,
        )
    }
}
@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D, heightDp = 800)
@Composable
private fun DetailContentPreview() {
    MovieTheme {
        DetailContent(
            backdropUrl = null,
            title = "리틀 포레스트",
            metaText = "2018 · 드라마 · 103분 · 평점 7.4",
            isWatched = false,
            onWatchedClick = {},
            overview = "도시에서 지친 혜원은 고향 집으로 내려와, 직접 기른 작물로 사계절 동안 밥을 지어 먹으며 지낸다. " +
                "친구들과 함께 계절을 보내며 자신이 떠나온 이유와 돌아온 이유를 천천히 마주한다.",
            providers = listOf(
                DetailWatchProviderUiModel(1, "넷플릭스", isSubscribed = true, imgLogo = ""),
                DetailWatchProviderUiModel(2, "왓챠", isSubscribed = false, imgLogo = ""),
                DetailWatchProviderUiModel(3, "쿠팡플레이", isSubscribed = false, imgLogo = ""),
            ),
            directorList = listOf(
                DetailCastUiModel(1, "손흥민", "축구선수 역", ""),
                DetailCastUiModel(1, "박지성", "축구선수 역", ""),
                DetailCastUiModel(1, "차범근", "축구선수 역", ""),
            ),
            castList = listOf(
                DetailCastUiModel(1, "손흥민", "축구선수 역", ""),
                DetailCastUiModel(1, "박지성", "축구선수 역", ""),
                DetailCastUiModel(1, "차범근", "축구선수 역", ""),
            ),
            watchLinkProviderName = "넷플릭스",
            onWatchLinkClick = {},
            onBackClick = {},
        )
    }
}
