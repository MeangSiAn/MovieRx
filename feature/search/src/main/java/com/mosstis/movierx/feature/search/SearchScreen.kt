package com.mosstis.movierx.feature.search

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.search.model.SearchResultUiModel
import com.mosstis.movierx.feature.search.model.toSearchResultUiModels
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import com.mosstis.movierx.core.designsystem.R as DesignSystemR

private val SearchBarShape = RoundedCornerShape(12.dp)
private val PosterShape = RoundedCornerShape(8.dp)
private const val LoadMoreThreshold = 3 // 끝에서 몇 개 남았을 때 미리 불러올지

@Composable
fun SearchScreen(
    uiState: SearchContract.State,
    onAction: (SearchContract.Action) -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 페이지가 붙을 때마다 리스트가 바뀌므로, 결과가 바뀔 때만 다시 매핑
    val results = remember(uiState.searchMovies) { uiState.searchMovies.toSearchResultUiModels() }

    SearchContent(
        query = uiState.query,
        results = results,
        totalCount = uiState.totalCount,
        isLoadingMore = uiState.isLoadingMore,
        onQueryChange = { onAction(SearchContract.Action.ChangeQuery(it)) },
        onClearClick = { onAction(SearchContract.Action.ClearQuery) },
        onSearch = { onAction(SearchContract.Action.Search) },
        onCancelClick = onCancelClick,
        onResultClick = { onAction(SearchContract.Action.ClickMovie(it.mediaType, it.id)) },
        onLoadMore = { onAction(SearchContract.Action.LoadNextPage) },
        modifier = modifier,
    )
}

/** 검색 화면. 데이터는 전부 파라미터로 받는다(상태 없음). */
@Composable
internal fun SearchContent(
    query: String,
    results: List<SearchResultUiModel>,
    totalCount: Int,                            // 전체 결과 수 (검색 결과 N)
    isLoadingMore: Boolean,                     // 다음 페이지 불러오는 중 (목록 맨 아래 로딩)
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearch: () -> Unit,                       // 키보드 검색 버튼
    onCancelClick: () -> Unit,
    onResultClick: (SearchResultUiModel) -> Unit,
    onLoadMore: () -> Unit,                     // 목록 끝에 닿음
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovieTheme.colors.mainBg)
            .statusBarsPadding(),
    ) {
        SearchTopBar(
            query = query,
            onQueryChange = onQueryChange,
            onClearClick = onClearClick,
            onSearch = {
                focusManager.clearFocus() // 키보드 내리기
                onSearch()
            },
            onCancelClick = onCancelClick,
        )

        when {
            // 검색어가 없으면 아무것도 보여주지 않는다
            query.isBlank() -> Unit
            results.isEmpty() -> SearchEmpty()
            else -> SearchResultList(
                query = query,
                results = results,
                totalCount = totalCount,
                isLoadingMore = isLoadingMore,
                onLoadMore = onLoadMore,
                onResultClick = {
                    focusManager.clearFocus()
                    onResultClick(it)
                },
            )
        }
    }
}

/** 검색창 + 취소 버튼 */
@Composable
private fun SearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearch: () -> Unit,
    onCancelClick: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    // 처음 들어왔을 때 검색어가 비어 있으면 바로 입력할 수 있게 키보드를 올린다.
    // (다른 탭에 갔다 돌아왔을 때 검색어가 있으면 결과를 보던 중이므로 올리지 않는다)
    LaunchedEffect(Unit) {
        if (query.isEmpty()) focusRequester.requestFocus()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = MovieSpacing.screenHorizontal,
                end = MovieSpacing.space8,
                top = MovieSpacing.space8,
                bottom = MovieSpacing.space8,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(SearchBarShape)
                .background(MovieTheme.colors.cardBg)
                .padding(start = MovieSpacing.space12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_search),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MovieTheme.colors.subText,
            )
            Spacer(modifier = Modifier.width(MovieSpacing.space8))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                singleLine = true,
                textStyle = MovieTheme.typography.body.copy(color = MovieTheme.colors.white),
                cursorBrush = SolidColor(MovieTheme.colors.white),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MovieTheme.typography.body,
                                color = MovieTheme.colors.subText,
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = onClearClick) {
                    Icon(
                        painter = painterResource(DesignSystemR.drawable.ic_close),
                        contentDescription = stringResource(R.string.search_clear),
                        modifier = Modifier.size(14.dp),
                        tint = MovieTheme.colors.subText,
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(MovieSpacing.space12))
            }
        }

        Text(
            text = stringResource(R.string.search_cancel),
            modifier = Modifier
                .clip(SearchBarShape)
                .clickable(role = Role.Button, onClick = onCancelClick)
                .padding(horizontal = MovieSpacing.space12, vertical = MovieSpacing.space12),
            style = MovieTheme.typography.body,
            color = MovieTheme.colors.subText,
        )
    }
}

/** "검색 결과 N" + 결과 목록 */
@Composable
private fun SearchResultList(
    query: String,
    results: List<SearchResultUiModel>,
    totalCount: Int,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    onResultClick: (SearchResultUiModel) -> Unit,
) {
    val listState = rememberLazyListState()
    // LaunchedEffect는 처음 받은 람다를 계속 쓰므로, 최신 onLoadMore를 보도록 감싼다
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    // 마지막 아이템이 끝에서 LoadMoreThreshold개 안쪽으로 들어오면 다음 페이지 요청.
    // snapshotFlow로 스크롤 상태를 읽어서 스크롤할 때마다 recomposition이 일어나지 않게 한다.
    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@snapshotFlow false
            lastVisible >= layoutInfo.totalItemsCount - 1 - LoadMoreThreshold
        }
            .distinctUntilChanged() // false → true로 바뀌는 순간에만 (끝에 머물러 있는 동안 계속 요청하지 않게)
            .filter { it }
            .collect { currentOnLoadMore() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
    ) {
        item {
            Text(
                text = stringResource(R.string.search_result_count, totalCount),
                modifier = Modifier.padding(
                    horizontal = MovieSpacing.screenHorizontal,
                    vertical = MovieSpacing.space12,
                ),
                style = MovieTheme.typography.meta,
                color = MovieTheme.colors.subText,
            )
        }
        itemsIndexed(results, key = { _, item -> "${item.mediaType}_${item.id}" }) { index, item ->
            SearchResultRow(
                query = query,
                item = item,
                onClick = { onResultClick(item) },
            )
            if (index < results.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = MovieSpacing.screenHorizontal),
                    thickness = 1.dp,
                    color = MovieTheme.colors.chipBg,
                )
            }
        }
        if (isLoadingMore) {
            item(key = "loading_more") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = MovieSpacing.space16),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MovieTheme.colors.white,
                        trackColor = MovieTheme.colors.chipBg,
                        strokeWidth = 2.dp,
                    )
                }
            }
        }
    }
}

/** 결과 한 줄: 포스터 + 제목(검색어 강조) + 연도·종류 + OTT */
@Composable
private fun SearchResultRow(
    query: String,
    item: SearchResultUiModel,
    onClick: () -> Unit,
) {
    val highlight = MovieTheme.colors.highlight
    val title = remember(item.title, query, highlight) {
        highlightQuery(text = item.title, query = query, color = highlight)
    }
    val typeLabel = stringResource(
        if (item.mediaType == "tv") R.string.search_type_series else R.string.search_type_movie,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MovieSpacing.screenHorizontal, vertical = MovieSpacing.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = item.posterUrl,
            contentDescription = null,
            modifier = Modifier
                .width(56.dp)
                .height(76.dp)
                .clip(PosterShape)
                .background(MovieTheme.colors.cardBg),
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.width(MovieSpacing.space16))
        Column(verticalArrangement = Arrangement.spacedBy(MovieSpacing.space8)) {
            Text(
                text = title,
                style = MovieTheme.typography.body.copy(fontWeight = FontWeight.SemiBold),
                color = MovieTheme.colors.white,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${item.year} · $typeLabel",
                    style = MovieTheme.typography.meta,
                    color = MovieTheme.colors.subText,
                )
                Spacer(modifier = Modifier.width(MovieSpacing.space8))
                if (item.ottName != null) {
                    OttChip(name = item.ottName)
                } else {
                    Text(
                        text = stringResource(R.string.search_not_in_my_ott),
                        style = MovieTheme.typography.smallText,
                        color = MovieTheme.colors.subText.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
private fun OttChip(name: String) {
    Text(
        text = name,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MovieTheme.colors.chipBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = MovieTheme.typography.smallText.copy(fontWeight = FontWeight.SemiBold),
        color = MovieTheme.colors.white,
    )
}

@Composable
private fun SearchEmpty() {
    Text(
        text = stringResource(R.string.search_empty),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MovieSpacing.space32 * 2),
        style = MovieTheme.typography.body,
        color = MovieTheme.colors.subText,
        textAlign = TextAlign.Center,
    )
}

/** [text]에서 [query]와 일치하는 부분(대소문자 무시)을 [color]로 칠한다. */
private fun highlightQuery(text: String, query: String, color: Color): AnnotatedString {
    val keyword = query.trim()
    if (keyword.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        var start = 0
        while (true) {
            val index = text.indexOf(keyword, startIndex = start, ignoreCase = true)
            if (index < 0) break
            append(text.substring(start, index))
            withStyle(SpanStyle(color = color)) {
                append(text.substring(index, index + keyword.length))
            }
            start = index + keyword.length
        }
        append(text.substring(start))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0B0D, heightDp = 700)
@Composable
private fun SearchContentPreview() {
    MovieTheme {
        SearchContent(
            query = "리틀",
            results = listOf(
                SearchResultUiModel(1, "movie", "리틀 포레스트", "", "2018", "넷플릭스"),
                SearchResultUiModel(2, "movie", "리틀 미스 선샤인", "", "2006", "디즈니+"),
                SearchResultUiModel(3, "tv", "리틀 드러머 걸", "", "2018", null),
                SearchResultUiModel(4, "movie", "리틀 위민", "", "2019", "티빙"),
            ),
            onQueryChange = {},
            onClearClick = {},
            onSearch = {},
            onCancelClick = {},
            onResultClick = {},
            totalCount = 12,
            isLoadingMore = false,
            onLoadMore = {},
        )
    }
}
