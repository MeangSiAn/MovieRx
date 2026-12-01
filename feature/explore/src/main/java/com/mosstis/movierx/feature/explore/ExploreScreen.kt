package com.mosstis.movierx.feature.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.component.MovieLoading
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.explore.model.ExploreBannerUiModel
import com.mosstis.movierx.feature.explore.model.ExploreOttUiModel
import com.mosstis.movierx.feature.explore.model.ExploreRankUiModel
import com.mosstis.movierx.feature.explore.model.ExploreTab
import com.mosstis.movierx.feature.explore.model.toBannerUiModels
import com.mosstis.movierx.feature.explore.model.toProviderUiModel
import com.mosstis.movierx.feature.explore.model.toRankUiModels
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

private val OttLogoShape = RoundedCornerShape(14.dp)
private val OttRingGap = 4.dp
private val OttRingShape = RoundedCornerShape(18.dp) // 로고 모서리(14) + 간격(4)
private val HeroHeight = 400.dp          // 상태바 뒤까지 그리는 상단 배너 높이
private val OttLogoSize = 56.dp
private val RankItemWidth = 132.dp       // 순위 숫자 + 포스터
private val RankPosterWidth = 92.dp
private val RankPosterHeight = 130.dp
private val SmallLogoShape = RoundedCornerShape(4.dp)

@Composable
fun ExploreScreen(
    uiState: ExploreContract.State,
    onAction: (ExploreContract.Action) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 첫 진입(아직 아무 데이터도 없음)일 때만 화면 전체 로딩.
    // 탭/OTT 변경으로 다시 불러올 때는 화면을 유지하고 TOP 영역에만 로딩을 보여준다.
    if (uiState.isLoading && uiState.bannerItems.isEmpty() && uiState.providers.isEmpty()) {
        MovieLoading(modifier = modifier)
        return
    }

    // 상단 배너(bannerItems)이 바뀔 때만 다시 매핑
    val pickLabel = stringResource(R.string.explore_pick_label)
    val banners = remember (uiState.bannerItems, pickLabel) {
        uiState.bannerItems.toBannerUiModels(label = pickLabel)
    }

    // TOP 10: 목록이나 선택 OTT(로고 결정에 쓰임)가 바뀔 때만 다시 매핑
    val topRanks = remember(uiState.ottContentsItems, uiState.selectOttId) {
        uiState.ottContentsItems.toRankUiModels(selectedOttId = uiState.selectOttId)
    }

    ExploreContent(
        banners = banners,
        selectedTab = uiState.selectType,
        otts = uiState.providers.toProviderUiModel(), // 여긴 바귈 가능성 없음
        selectedOttId = uiState.selectOttId,
        selectedOttName = uiState.selectOttName,
        topRanks = topRanks,
        isTopLoading = uiState.isLoading,
        onSearchClick = onSearchClick,
        onBannerClick = {},
        onTabClick = { onAction(ExploreContract.Action.OnTabClick(it)) },
        onOttClick = { onAction(ExploreContract.Action.OnOttClick(it.id, it.name)) },
        onTopMoreClick = {},
        onRankClick = {},
        modifier = modifier,
    )
}

/** 둘러보기 화면. 데이터는 전부 파라미터로 받는다(상태 없음). */
@Composable
internal fun ExploreContent(
    banners: List<ExploreBannerUiModel>,        // 상단 큐레이션 배너
    selectedTab: ExploreTab,                    // 전체 / 영화 / 시리즈
    otts: List<ExploreOttUiModel>,              // OTT 바로가기
    selectedOttId: Int,                         // 선택된 OTT id (-1이면 선택 없음)
    selectedOttName : String,                   // 선택된 OTT name
    topRanks: List<ExploreRankUiModel>,         // 오늘의 TOP 10
    isTopLoading: Boolean,                      // TOP 리스트 다시 불러오는 중 (탭/OTT 변경)
    onSearchClick: () -> Unit,
    onBannerClick: (ExploreBannerUiModel) -> Unit,
    onTabClick: (ExploreTab) -> Unit,
    onOttClick: (ExploreOttUiModel) -> Unit,
    onTopMoreClick: () -> Unit,
    onRankClick: (ExploreRankUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovieTheme.colors.mainBg)
            .verticalScroll(rememberScrollState()),
    ) {
        // 배너는 상태바 뒤까지 그리고, 제목/검색은 배너 위에 겹친다.
        Box(modifier = Modifier.fillMaxWidth()) {
            ExploreHero(
                banners = banners,
                onBannerClick = onBannerClick,
            )
            ExploreTopBar(onSearchClick = onSearchClick)
        }

        ExploreTabRow(
            selectedTab = selectedTab,
            onTabClick = onTabClick,
        )

        if (otts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(MovieSpacing.space20))
            OttShortcutRow(otts = otts, selectedOttId = selectedOttId, onOttClick = onOttClick)
        }

        if (topRanks.isNotEmpty() || isTopLoading) {
            Spacer(modifier = Modifier.height(MovieSpacing.sectionGap))
            TopRankSection(
                ranks = topRanks,
                selectOttName = selectedOttName,
                isLoading = isTopLoading,
                onMoreClick = onTopMoreClick,
                onRankClick = onRankClick,
            )
        }

        Spacer(modifier = Modifier.height(MovieSpacing.space24))
    }
}

/** "둘러보기" 제목 + 검색 버튼. 배너 위에 겹쳐서 그린다. */
@Composable
private fun ExploreTopBar(onSearchClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                start = MovieSpacing.screenHorizontal,
                end = MovieSpacing.screenHorizontal - MovieSpacing.space12, // IconButton 터치 영역만큼 보정
                top = MovieSpacing.space8,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.explore_title),
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.largeTitle,
            color = MovieTheme.colors.white,
        )
        IconButton(onClick = onSearchClick) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_search),
                contentDescription = stringResource(R.string.explore_search),
                tint = MovieTheme.colors.white,
            )
        }
    }
}

/** 상단 큐레이션 배너: 좌우로 넘기는 페이저 + 페이지 점. */
@Composable
private fun ExploreHero(
    banners: List<ExploreBannerUiModel>,
    onBannerClick: (ExploreBannerUiModel) -> Unit,
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HeroHeight)
            .background(MovieTheme.colors.cardBg), // 배너가 없거나 로딩 중일 때
    ) {

        // 자동 스와이프 처리
        val pagerState = rememberPagerState(pageCount = { banners.size })
        val pagerIsDragged by pagerState.interactionSource.collectIsDraggedAsState()
        val pageInteractionSource = remember { MutableInteractionSource() }
        val pageIsPressed by pageInteractionSource.collectIsPressedAsState()
        // 화면이 가려지면(백그라운드 등) RESUMED가 아니게 되어 자동 넘김이 멈춘다
        val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
        val isResumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
        val auto = !pageIsPressed && !pagerIsDragged && isResumed
        if(auto && banners.size > 1) {
            LaunchedEffect(pagerState) {
                while(true) {
                    delay(2000.milliseconds)
                    val count = pagerState.pageCount
                    if(count > 1) {
                        val nextPage = (pagerState.currentPage + 1) % count
                        pagerState.animateScrollToPage(nextPage)
                    }
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { banners[it].id },
        ) { page ->
            HeroBannerItem(
                banner = banners[page],
                onClick = { onBannerClick(banners[page]) },
            )
        }

        if (banners.size > 1) {
            PagerIndicator(
                pageCount = banners.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = MovieSpacing.screenHorizontal,
                        bottom = MovieSpacing.space16,
                    ),
            )
        }
    }
}

/** 배너 한 장: 배경 이미지 + 그라데이션 + 라벨/부제/제목/OTT·메타. */
@Composable
private fun HeroBannerItem(
    banner: ExploreBannerUiModel,
    onClick: () -> Unit,
) {
    val colors = MovieTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        AsyncImage(
            model = banner.backdropUrl,
            contentDescription = null, // 장식용 이미지 (제목이 아래 텍스트로 있음)
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to colors.mainBg.copy(alpha = 0.5f), // 상단: 제목/검색 아이콘이 잘 보이게
                        0.35f to Color.Transparent,
                        1f to colors.mainBg,                    // 하단: 화면 배경과 자연스럽게 이어짐
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    start = MovieSpacing.screenHorizontal,
                    end = MovieSpacing.screenHorizontal,
                    bottom = MovieSpacing.space32, // 아래 페이지 점 자리
                ),
        ) {
            Text(
                text = banner.label,
                modifier = Modifier
                    .clip(SmallLogoShape)
                    .background(colors.white)
                    .padding(horizontal = MovieSpacing.space8, vertical = MovieSpacing.space2),
                style = MovieTheme.typography.meta.copy(fontWeight = FontWeight.Bold),
                color = colors.black,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space12))
            Text(
                text = banner.subtitle,
                style = MovieTheme.typography.body,
                color = colors.white.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space4))
            Text(
                text = banner.title,
                style = MovieTheme.typography.largeBigTitle.copy(fontSize = 30.sp, lineHeight = 38.sp),
                color = colors.white,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(MovieSpacing.space12))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (banner.ottLogoUrl.isNotBlank()) {
                    AsyncImage(
                        model = banner.ottLogoUrl,
                        contentDescription = null, // 옆 텍스트(OTT 이름)가 같은 의미를 전달한다
                        modifier = Modifier
                            .size(18.dp)
                            .clip(SmallLogoShape)
                            .background(colors.chipBg),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(modifier = Modifier.width(MovieSpacing.space8))
                }
                Text(
                    // OTT가 없는 작품은 메타만 보여준다
                    text = listOf(banner.ottName, banner.metaText).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MovieTheme.typography.meta,
                    color = colors.white.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 페이지 점: 현재 페이지는 길게, 나머지는 작은 점. */
@Composable
private fun PagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isCurrent = index == currentPage
            Box(
                modifier = Modifier
                    .size(width = if (isCurrent) 14.dp else 5.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrent) MovieTheme.colors.white else MovieTheme.colors.white.copy(alpha = 0.35f),
                    ),
            )
        }
    }
}

/** 전체 / 영화 / 시리즈 탭. 선택된 탭만 흰색 + 밑줄. */
@Composable
private fun ExploreTabRow(
    selectedTab: ExploreTab,
    onTabClick: (ExploreTab) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.padding(horizontal = MovieSpacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space20),
        ) {
            ExploreTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                // 밑줄 폭을 글자 폭에 맞추려고 IntrinsicSize.Max 사용
                Column(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onTabClick(tab) },
                        ),
                ) {
                    Text(
                        text = stringResource(tab.labelRes),
                        modifier = Modifier.padding(vertical = MovieSpacing.space12),
                        style = MovieTheme.typography.sectionTitle,
                        color = if (isSelected) MovieTheme.colors.white else MovieTheme.colors.subText,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (isSelected) MovieTheme.colors.white else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MovieTheme.colors.chipBg)
    }
}

/** OTT 바로가기: 로고 + 이름, 가로 스크롤. */
@Composable
private fun OttShortcutRow(
    otts: List<ExploreOttUiModel>,
    selectedOttId: Int,
    onOttClick: (ExploreOttUiModel) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = MovieSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space12),
    ) {
        items(items = otts, key = { it.id }) { ott ->
            val isSelected = ott.id == selectedOttId
            Column(
                modifier = Modifier
                    .width(OttLogoSize + OttRingGap * 2)
                    // 하나가 선택되면 나머지는 흐리게 해서 선택된 것이 로고 색과 상관없이 드러나게 한다
                    .alpha(if (selectedOttId != -1 && !isSelected) 0.4f else 1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = { onOttClick(ott) }),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncImage(
                    model = ott.logoUrl,
                    contentDescription = null, // 아래 텍스트(OTT 이름)가 같은 의미를 전달한다
                    modifier = Modifier
                        // 선택 링: 로고 바깥에 간격(OttRingGap)을 두고 테두리를 그린다.
                        // 로고에 바로 붙이면 웨이브처럼 흰 배경 로고에서는 테두리가 묻히기 때문.
                        // 링 자리는 항상 잡아 두고 색만 바꿔 선택이 바뀌어도 크기가 흔들리지 않게 한다.
                        .size(OttLogoSize + OttRingGap * 2)
                        .border(
                            width = 2.dp,
                            color = if (isSelected) MovieTheme.colors.white else Color.Transparent,
                            shape = OttRingShape,
                        )
                        .padding(OttRingGap)
                        .clip(OttLogoShape)
                        .background(MovieTheme.colors.chipBg), // 로딩 중 / 이미지 없을 때
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.height(MovieSpacing.space8))
                Text(
                    text = ott.name,
                    style = if (isSelected) {
                        MovieTheme.typography.meta.copy(fontWeight = FontWeight.SemiBold)
                    } else {
                        MovieTheme.typography.meta
                    },
                    color = if (isSelected) MovieTheme.colors.white else MovieTheme.colors.subText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** "오늘의 TOP 10" 제목 + 더보기 + 순위 목록. */
@Composable
private fun TopRankSection(
    ranks: List<ExploreRankUiModel>,
    selectOttName: String,
    isLoading: Boolean,
    onMoreClick: () -> Unit,
    onRankClick: (ExploreRankUiModel) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MovieSpacing.screenHorizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.explore_pick_label, selectOttName),
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.screenTitle,
            color = MovieTheme.colors.white,
        )
        Text(
            text = stringResource(R.string.explore_more),
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(role = Role.Button, onClick = onMoreClick)
                .padding(MovieSpacing.space4),
            style = MovieTheme.typography.meta,
            color = MovieTheme.colors.subText,
        )
    }
    Spacer(modifier = Modifier.height(MovieSpacing.space12))
    // 다시 불러오는 동안 기존 리스트는 흐리게 남겨 두고 가운데 로딩 표시 (영역 높이가 바뀌어 화면이 튀지 않게)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RankPosterHeight),
        contentAlignment = Alignment.Center,
    ) {
        LazyRow(
            modifier = Modifier.alpha(if (isLoading) 0.3f else 1f),
            contentPadding = PaddingValues(horizontal = MovieSpacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space4),
            userScrollEnabled = !isLoading,
        ) {
            items(items = ranks, key = { it.rank }) { item ->
                RankItem(item = item, onClick = { if (!isLoading) onRankClick(item) })
            }
        }
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MovieTheme.colors.white,
                trackColor = MovieTheme.colors.chipBg,
                strokeWidth = 3.dp,
            )
        }
    }
}

/** 순위 한 칸: 외곽선 큰 숫자가 포스터 왼쪽 아래에 겹친다. */
@Composable
private fun RankItem(
    item: ExploreRankUiModel,
    onClick: () -> Unit,
) {
    val colors = MovieTheme.colors
    val strokeWidth = with(LocalDensity.current) { 1.5.dp.toPx() }

    Box(
        modifier = Modifier
            .width(RankItemWidth)
            .height(RankPosterHeight)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        // 포스터: 오른쪽에 붙이고, 왼쪽 남는 자리에 숫자가 들어간다
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(RankPosterWidth)
                .height(RankPosterHeight)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.chipBg), // 로딩 중 / 이미지 없을 때
        ) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = null, // 아래 제목이 같은 의미를 전달한다
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            // 제목이 잘 보이도록 아래쪽만 어둡게
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.55f to Color.Transparent,
                            1f to colors.black.copy(alpha = 0.8f),
                        ),
                    ),
            )
            AsyncImage(
                model = item.ottLogoUrl,
                contentDescription = null,
                modifier = Modifier
                    .padding(MovieSpacing.space4)
                    .size(16.dp)
                    .clip(SmallLogoShape)
                    .background(colors.chipBg),
                contentScale = ContentScale.Crop,
            )
            Text(
                text = item.title,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = MovieSpacing.space16, // 숫자와 겹치지 않게
                        end = MovieSpacing.space4,
                        bottom = MovieSpacing.space8,
                    ),
                style = MovieTheme.typography.meta.copy(fontWeight = FontWeight.Bold),
                color = colors.white,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // 외곽선 숫자 (안은 비우고 테두리만 그린다)
        Text(
            text = item.rank.toString(),
            modifier = Modifier.align(Alignment.BottomStart),
            style = MovieTheme.typography.rankNumber.copy(
                drawStyle = Stroke(width = strokeWidth),
                lineHeight = MovieTheme.typography.rankNumber.fontSize,
            ),
            color = colors.subText,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D, heightDp = 800)
@Composable
private fun ExploreContentPreview() {
    MovieTheme {
        ExploreContent(
            banners = listOf(
                ExploreBannerUiModel(
                    id = 1,
                    mediaType = "movie",
                    label = "인기 PICK",
                    subtitle = "세 자매와 막내의 사계절",
                    title = "바닷마을\n다이어리",
                    backdropUrl = "",
                    ottName = "티빙",
                    ottLogoUrl = "",
                    metaText = "2015 · 드라마 · ★ 7.9",
                ),
                ExploreBannerUiModel(2, "movie", "처방전 PICK", "부제", "리틀 포레스트", "", "넷플릭스", "", "2018 · 드라마 · ★ 7.4"),
                ExploreBannerUiModel(3, "movie", "처방전 PICK", "부제", "패터슨", "", "왓챠", "", "2016 · 드라마 · ★ 7.2"),
            ),
            selectedTab = ExploreTab.ALL,
            otts = listOf(
                ExploreOttUiModel(8, "넷플릭스", ""),
                ExploreOttUiModel(1883, "티빙", ""),
                ExploreOttUiModel(1881, "쿠팡플레이", ""),
                ExploreOttUiModel(356, "웨이브", ""),
                ExploreOttUiModel(337, "디즈니+", ""),
            ),
            topRanks = listOf(
                ExploreRankUiModel(1, 101, "movie", "나이브스 아웃", "", ""),
                ExploreRankUiModel(2, 102, "movie", "베테랑", "", ""),
                ExploreRankUiModel(3, 103, "movie", "어바웃 타임", "", ""),
            ),
            onSearchClick = {},
            onBannerClick = {},
            onTabClick = {},
            onOttClick = {},
            isTopLoading = false,
            selectedOttId = 8,
            selectedOttName = "",
            onTopMoreClick = {},
            onRankClick = {},
        )
    }
}
