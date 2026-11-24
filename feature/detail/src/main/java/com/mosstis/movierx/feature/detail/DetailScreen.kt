package com.mosstis.movierx.feature.detail

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.component.MovieButton
import com.mosstis.movierx.core.designsystem.component.MovieLoading
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.detail.model.CertificationGrade
import com.mosstis.movierx.feature.detail.model.DetailCastUiModel
import com.mosstis.movierx.feature.detail.model.color
import com.mosstis.movierx.feature.detail.model.DetailRecommendUiModel
import com.mosstis.movierx.feature.detail.model.DetailTrailerUiModel
import com.mosstis.movierx.feature.detail.model.DetailWatchProviderUiModel
import com.mosstis.movierx.feature.detail.model.toUiModel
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
    when(uiState) {
        DetailContract.State.Failed -> {
            DetailFailed(
                onRetryClick = { onAction(DetailContract.Action.GetMoveDetail) },
                onBackClick = onBackClick,
                modifier = modifier,
            )
        }
        DetailContract.State.Loading -> {
            MovieLoading(modifier = modifier)
        }
        is DetailContract.State.Success -> {
            val providers = uiState.movie.otts.toUiModels(subscribedIds = uiState.userOtts.map { it.toInt() }.toSet())

            // 1,2차 updateState로 리컴포지션이 2번되서 remember 처리로 불필요한 리컴포지션은 막자
            val directorList = remember(uiState.movie.directors) { uiState.movie.directors.toUiModels() }
            val castList = remember(uiState.movie.cast) { uiState.movie.cast.toUiModels() }

            DetailContent(
                backdropUrl = uiState.movie.poster,
                title = uiState.movie.title,
                metaText = listOf(
                    uiState.movie.year,
                    uiState.movie.genres.firstOrNull()?.name.orEmpty(),
                    // 시리즈는 러닝타임이 0으로 올 수 있어 그때는 뺀다
                    if (uiState.movie.runningTime > 0) {
                        stringResource(R.string.detail_runtime, uiState.movie.runningTime)
                    } else {
                        ""
                    },
                    stringResource(R.string.detail_point, uiState.movie.point),
                ).filter { it.isNotBlank() }.joinToString(" · "),
                certification = uiState.movie.certification,
                overview = uiState.movie.content,
                providers = providers,
                directorList = directorList,
                castList = castList,
                recommendMovies = uiState.connectionMovie?.toUiModels() ?: emptyList(),
                trailer = uiState.movie.trailer?.toUiModel(),
                watchLinkProviderName = "",
                isSaved = uiState.isBookMarked,
                onSaveClick = {
                    if(uiState.isBookMarked) {
                        onAction(DetailContract.Action.DeleteBookMark)
                    } else {
                        onAction(DetailContract.Action.SaveBookMark)
                    }
                },
                onWatchLinkClick = { onAction(DetailContract.Action.GoLink) },
                onBackClick = onBackClick,
                modifier = modifier,
            )

            // 시청 링크 팝업
            if (uiState.showSelectLink) {
                OttSelectDialog(
                    providers = providers,
                    onSelect = { onAction(DetailContract.Action.SelectOtt(it)) },
                    onDismiss = { onAction(DetailContract.Action.DismissSelect) },
                )
            }
        }
    }
}

/** 상세 불러오기 실패: 뒤로가기 + 안내 문구 + 다시 시도. (Success 화면의 상단 바는 여기 없으므로 뒤로가기를 따로 둔다) */
@Composable
private fun DetailFailed(
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovieTheme.colors.mainBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .height(TopBarHeight)
                .padding(start = MovieSpacing.screenHorizontal - MovieSpacing.space12),
            contentAlignment = Alignment.CenterStart,
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(DesignSystemR.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.detail_back),
                    tint = MovieTheme.colors.white,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = MovieSpacing.screenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.detail_failed_title),
                style = MovieTheme.typography.sectionTitle,
                color = MovieTheme.colors.white,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space8))
            Text(
                text = stringResource(R.string.detail_failed_desc),
                style = MovieTheme.typography.body,
                color = MovieTheme.colors.subText,
                textAlign = TextAlign.Center,
            )
        }

        MovieButton(
            text = stringResource(R.string.detail_failed_retry),
            onClick = onRetryClick,
            modifier = Modifier.padding(
                horizontal = MovieSpacing.screenHorizontal,
                vertical = MovieSpacing.space16,
            ),
        )
    }
}

/** 영화 상세 화면. 데이터는 전부 파라미터로 받는다(상태 없음). */
@Composable
internal fun DetailContent(
    backdropUrl: String?,                         // 상단 배경 이미지
    title: String,                                // 리틀 포레스트
    metaText: String,                             // 2018 · 드라마 · 103분 · 12세 관람가 · 평점 7.4
    certification: String,                        // 관람 등급 (ALL / 12 / 15 / 18). 빈 값이면 배지 숨김
    overview: String,                             // 줄거리
    providers: List<DetailWatchProviderUiModel>,  // 볼 수 있는 곳
    directorList : List<DetailCastUiModel>,        // 감독진
    castList : List<DetailCastUiModel>,           // 출연진
    recommendMovies : List<DetailRecommendUiModel>, // 연관 영화
    trailer : DetailTrailerUiModel?,              // 예고편 (없으면 섹션 숨김)
    watchLinkProviderName: String,               // 하단 버튼 "넷플릭스 시청 링크 열기"
    isSaved: Boolean,                            // 보관함 저장 여부 (상단 바 북마크 아이콘)
    onSaveClick: () -> Unit,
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
                    Spacer(modifier = Modifier.height(MovieSpacing.space4))
                    CertificationBadge(certification = certification)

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
                    Spacer(modifier = Modifier.height(MovieSpacing.space16))
                    TrailerView(trailer = trailer)
                    Spacer(modifier = Modifier.height(MovieSpacing.space24))
                    RecommendMovieView(recommendMovies = recommendMovies)
                }
            }

            // 3층: 상단 바 (뒤로가기 + 제목 + 저장). 맨 위라 본문이 올라와도 항상 보이고 눌린다.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // 배경: 스크롤할수록 진해져서 아래로 지나가는 본문을 가린다
                    .drawBehind { drawRect(bgColor.copy(alpha = collapseFraction())) }
                    .statusBarsPadding()
                    .height(TopBarHeight)
                    // IconButton은 터치 영역(48dp)이 아이콘보다 커서, 그만큼 빼야 아이콘이 화면 여백에 맞는다
                    .padding(horizontal = MovieSpacing.screenHorizontal - MovieSpacing.space12),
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
                SaveButton(
                    isSaved = isSaved,
                    onClick = onSaveClick,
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

/** 보관함 저장 토글. 저장되면 채운 북마크, 아니면 테두리 북마크. */
@Composable
private fun SaveButton(
    isSaved: Boolean,
    onClick: () -> Unit,
) {
    // IconToggleButton: 접근성에서 "저장하기, 선택됨/선택 안 됨"으로 읽힌다
    IconToggleButton(
        checked = isSaved,
        onCheckedChange = { onClick() },
    ) {
        Icon(
            painter = painterResource(
                if (isSaved) DesignSystemR.drawable.ic_bookmark_filled else DesignSystemR.drawable.ic_bookmark,
            ),
            contentDescription = stringResource(R.string.detail_save),
            tint = MovieTheme.colors.white,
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

/** 관람 등급: 색 배지(15+) + 문구(15세이상). 등급 값이 없으면 아무것도 그리지 않는다. */
@Composable
private fun CertificationBadge(certification: String) {
    val grade = CertificationGrade.from(certification) ?: return

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = grade.badgeText,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(grade.color)
                .padding(horizontal = MovieSpacing.space4, vertical = MovieSpacing.space2),
            style = MovieTheme.typography.meta.copy(fontWeight = FontWeight.Bold),
            color = MovieTheme.colors.white,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space8))
        Text(
            text = stringResource(grade.labelRes),
            style = MovieTheme.typography.meta,
            color = MovieTheme.colors.subText,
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
    if(directors.isNotEmpty()) {
        CastListView(humanList = directors, titleText = stringResource(R.string.detail_director_title))
    }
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

                // 사람 아이콘을 깔고 그 위에 사진을 올린다.
                // 사진이 없거나(빈 URL) 로딩 중·실패면 AsyncImage가 아무것도 안 그려서 아이콘이 보인다.
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MovieTheme.colors.chipBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DesignSystemR.drawable.ic_person),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MovieTheme.colors.subText,
                    )
                    AsyncImage(
                        model = it.castImg,
                        contentDescription = null, // 옆 텍스트(이름)가 같은 의미를 전달한다
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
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

/**
 * 예고편. 유튜브 embed 페이지를 WebView로 띄운다.
 * - trailer가 null이면 섹션 자체를 그리지 않는다 (movie 타입은 예고편이 없을 수 있음)
 * - 화면이 백그라운드로 가면 재생을 멈추고, 떠나면 WebView를 해제한다
 */
@SuppressLint("SetJavaScriptEnabled") // 유튜브 플레이어는 JS 없이는 동작하지 않는다
@Composable
fun TrailerView(
    trailer : DetailTrailerUiModel?,
    modifier: Modifier = Modifier,
) {
    if (trailer == null) return

    Text(
        text = stringResource(R.string.detail_trailer_title),
        style = MovieTheme.typography.body,
        color = MovieTheme.colors.subText,
    )
    Spacer(modifier = Modifier.height(MovieSpacing.groupGap))

    val playerModifier = modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(CardShape)
        .background(MovieTheme.colors.cardBg)

    // Preview에서는 WebView를 만들 수 없으니 자리만 표시한다
    if (LocalInspectionMode.current) {
        Box(modifier = playerModifier)
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val webView = remember(context) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true // 자동재생 금지, 사용자가 눌러야 재생
            webViewClient = WebViewClient()                   // 링크를 외부 브라우저로 넘기지 않고 안에서 처리
            webChromeClient = WebChromeClient()               // 플레이어 UI 렌더링용. 없으면 일부 기기에서 검은 화면
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
    }

    // 백그라운드 전환 시 재생 정지, 컴포지션에서 빠지면 WebView 해제
    DisposableEffect(lifecycleOwner, webView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webView.onPause()
                Lifecycle.Event.ON_RESUME -> webView.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = playerModifier,
        update = { view ->
            // 같은 영상이면 다시 로드하지 않는다 (recomposition마다 플레이어가 초기화되는 것 방지)
            // loadDataWithBaseURL 뒤에는 view.url이 base URL이라 비교가 안 되므로 tag에 key를 남겨 둔다
            if (view.tag != trailer.key) {
                view.tag = trailer.key
                view.loadDataWithBaseURL(
                    DetailTrailerUiModel.EMBED_BASE_URL,
                    trailer.embedHtml,
                    "text/html",
                    "utf-8",
                    null,
                )
            }
        },
    )
}

/** 연관 영화. 가로 스크롤 포스터 목록 */
@Composable
fun RecommendMovieView(modifier: Modifier = Modifier, recommendMovies : List<DetailRecommendUiModel>) {
    if (recommendMovies.isEmpty()) return
    Text(
        text = stringResource(R.string.detail_recommend_title),
        style = MovieTheme.typography.largeTitle,
        color = MovieTheme.colors.white,
    )
    Spacer(modifier = Modifier.height(MovieSpacing.groupGap))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space12),
    ) {
        recommendMovies.forEach {
            Column(
                modifier = Modifier.width(120.dp), // 포스터 폭에 맞춰 제목·평점도 같은 폭으로 정렬
            ) {
                AsyncImage(
                    model = it.poster,
                    contentDescription = null, // 아래 제목 텍스트가 같은 의미를 전달한다
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)        // 영화 포스터 표준 비율 2:3
                        .clip(RoundedCornerShape(4.dp))
                        .background(MovieTheme.colors.chipBg), // 로딩 중 / 이미지 없을 때
                    contentScale = ContentScale.FillBounds,
                )
                Spacer(modifier = Modifier.height(MovieSpacing.space8))
                Text(
                    text = it.title,
                    style = MovieTheme.typography.body,
                    color = MovieTheme.colors.white,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(MovieSpacing.space2))
                Text(
                    text = stringResource(R.string.detail_recommend_point, it.point),
                    style = MovieTheme.typography.meta,
                    color = MovieTheme.colors.subText,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D, heightDp = 640)
@Composable
private fun DetailFailedPreview() {
    MovieTheme {
        DetailFailed(onRetryClick = {}, onBackClick = {})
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
            certification = "12",
            overview = "도시에서 지친 혜원은 고향 집으로 내려와, 직접 기른 작물로 사계절 동안 밥을 지어 먹으며 지낸다. " +
                "친구들과 함께 계절을 보내며 자신이 떠나온 이유와 돌아온 이유를 천천히 마주한다.",
            providers = listOf(
                DetailWatchProviderUiModel(1, "넷플릭스", isSubscribed = true, imgLogo = "", link = ""),
                DetailWatchProviderUiModel(2, "왓챠", isSubscribed = false, imgLogo = "", link = ""),
                DetailWatchProviderUiModel(3, "쿠팡플레이", isSubscribed = false, imgLogo = "", link = ""),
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
            recommendMovies = listOf(
                DetailRecommendUiModel(1, "movie", "리틀 포레스트", 7.4f, ""),
                DetailRecommendUiModel(2, "movie", "카모메 식당", 7.2f, ""),
                DetailRecommendUiModel(3, "tv", "삼시세끼", 8.1f, ""),
            ),
            trailer = DetailTrailerUiModel(key = "yoilHfqA8PQ", name = "공식 티저 예고편"),
            watchLinkProviderName = "넷플릭스",
            isSaved = false,
            onSaveClick = {},
            onWatchLinkClick = {},
            onBackClick = {},
        )
    }
}
