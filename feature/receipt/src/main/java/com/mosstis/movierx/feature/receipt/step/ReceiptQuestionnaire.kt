package com.mosstis.movierx.feature.receipt.step

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.feature.receipt.R
import com.mosstis.movierx.feature.receipt.model.ReceiptMood
import com.mosstis.movierx.feature.receipt.model.ReceiptNation
import com.mosstis.movierx.feature.receipt.model.ReceiptPeriod
import com.mosstis.movierx.feature.receipt.model.ReceiptTime
import com.mosstis.movierx.feature.receipt.model.color

private const val MOOD_COLUMN_COUNT = 3
private val CardShape = RoundedCornerShape(12.dp)
private val BoxShape = RoundedCornerShape(10.dp)
private val SegmentShape = RoundedCornerShape(8.dp)

// 기분 카드: 위아래 여백(12+12) + 점(8) + 간격(12) + 라벨 한 줄. 글자 크기를 키운 기기까지 고려해 넉넉히 잡는다.
private val MoodCardHeight = 72.dp
private val MoodLabelMinFontSize = 11.sp // 라벨 자동 축소의 하한. 이보다 작으면 읽기 어렵다.

/** 문진표 step1: 종류, 개봉 기간, 국내/해외, 볼 수 있는 시간을 고르는 화면. */
@Composable
internal fun ReceiptQuestionnaire(
    selectedMood: ReceiptMood?,
    onMoodClick: (ReceiptMood) -> Unit,
    selectedPeriod: ReceiptPeriod?,
    onPeriodClick: (ReceiptPeriod) -> Unit,
    selectedNation: ReceiptNation?,
    onNationClick: (ReceiptNation) -> Unit,
    selectedTime: ReceiptTime?,
    onTimeClick: (ReceiptTime) -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        ReceiptHeader(onHistoryClick = onHistoryClick)

        Spacer(modifier = Modifier.height(MovieSpacing.space24))
        ReceiptSectionTitle(number = 1, title = stringResource(R.string.receipt_mood_title))
        Spacer(modifier = Modifier.height(MovieSpacing.groupGap))
        MoodGrid(
            selectedMood = selectedMood,
            onMoodClick = onMoodClick,
        )
        if (selectedMood != null) {
            Spacer(modifier = Modifier.height(MovieSpacing.groupGap))
            MoodDescription(mood = selectedMood)
        }

        Spacer(modifier = Modifier.height(MovieSpacing.sectionGap))
        ReceiptSectionTitle(number = 2, title = stringResource(R.string.receipt_period_title))
        Spacer(modifier = Modifier.height(MovieSpacing.groupGap))
        ChoiceSegment(
            items = ReceiptPeriod.entries,
            selected = selectedPeriod,
            labelRes = { it.labelRes },
            onClick = onPeriodClick,
        )

        Spacer(modifier = Modifier.height(MovieSpacing.sectionGap))
        ReceiptSectionTitle(number = 3, title = stringResource(R.string.receipt_nation_title))
        Spacer(modifier = Modifier.height(MovieSpacing.groupGap))
        ChoiceSegment(
            items = ReceiptNation.entries,
            selected = selectedNation,
            labelRes = { it.labelRes },
            onClick = onNationClick,
        )

        Spacer(modifier = Modifier.height(MovieSpacing.sectionGap))
        ReceiptSectionTitle(number = 4, title = stringResource(R.string.receipt_time_title))
        Spacer(modifier = Modifier.height(MovieSpacing.groupGap))
        ChoiceSegment(
            items = ReceiptTime.entries,
            selected = selectedTime,
            labelRes = { it.labelRes },
            onClick = onTimeClick,
        )
    }
}

@Composable
private fun ReceiptHeader(onHistoryClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.receipt_title),
            modifier = Modifier.weight(1f),
            style = MovieTheme.typography.largeTitle,
            color = MovieTheme.colors.white,
        )

        // 2.0 에서 개발
//        Text(
//            text = stringResource(R.string.receipt_history),
//            modifier = Modifier
//                .clip(SegmentShape)
//                .clickable(onClick = onHistoryClick)
//                .padding(MovieSpacing.space4),
//            style = MovieTheme.typography.meta,
//            color = MovieTheme.colors.subText,
//        )
    }
}

@Composable
private fun ReceiptSectionTitle(
    number: Int,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space8),
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .border(1.dp, MovieTheme.colors.subText, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MovieTheme.typography.meta,
                color = MovieTheme.colors.subText,
            )
        }
        Text(
            text = title,
            style = MovieTheme.typography.sectionTitle,
            color = MovieTheme.colors.white,
        )
    }
}

/** LazyGrid는 세로 스크롤 안에 넣을 수 없어서 Row를 묶어서 3열로 배치한다. */
@Composable
private fun MoodGrid(
    selectedMood: ReceiptMood?,
    onMoodClick: (ReceiptMood) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MovieSpacing.space8)) {
        ReceiptMood.entries.chunked(MOOD_COLUMN_COUNT).forEach { rowMoods ->
            Row(horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space8)) {
                rowMoods.forEach { mood ->
                    MoodCard(
                        mood = mood,
                        isSelected = mood == selectedMood,
                        onClick = { onMoodClick(mood) },
                        modifier = Modifier.weight(1f),
                    )
                }
                // 마지막 줄이 3개보다 적어도 카드 폭이 같도록 빈 칸을 채운다.
                repeat(MOOD_COLUMN_COUNT - rowMoods.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MoodCard(
    mood: ReceiptMood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MovieTheme.colors
    val borderModifier = if (isSelected) {
        Modifier.border(1.dp, colors.white, CardShape)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            // 카드들이 라벨 길이와 상관없이 같은 크기가 되도록 높이를 고정한다. (폭은 MoodGrid의 weight로 같음)
            .height(MoodCardHeight)
            .clip(CardShape)
            .background(if (isSelected) colors.selectedBg else colors.cardBg)
            .then(borderModifier)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(MovieSpacing.space12),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(mood.color, CircleShape),
        )
        Spacer(modifier = Modifier.height(MovieSpacing.space12))
        // 시스템 글자 크기를 키운 기기에서는 4글자 라벨이 카드 폭을 넘는다.
        // 말줄임(…)을 쓰면 라벨이 잘리고, … 문자가 다른 폰트로 그려져 그 카드만 줄 높이가 커지는 문제도 있었다.
        // 그래서 말줄임 대신, 남는 공간에 맞게 글자 크기를 단계적으로 줄여(autoSize) 라벨 전체를 보여준다.
        BasicText(
            text = stringResource(mood.labelRes),
            style = MovieTheme.typography.sectionTitle.copy(color = colors.white),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(
                minFontSize = MoodLabelMinFontSize,
                maxFontSize = MovieTheme.typography.sectionTitle.fontSize,
            ),
        )
    }
}

@Composable
private fun MoodDescription(mood: ReceiptMood) {
    val colors = MovieTheme.colors
    val label = stringResource(mood.labelRes)
    val description = stringResource(mood.descriptionRes)

    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = colors.white, fontWeight = FontWeight.Bold)) {
                append(label)
            }
            withStyle(SpanStyle(color = colors.subText)) {
                append(" · ")
                append(description)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(BoxShape)
            .background(colors.cardBg)
            .padding(
                horizontal = MovieSpacing.space16,
                vertical = MovieSpacing.space12,
            ),
        style = MovieTheme.typography.body,
    )
}

/** 한 줄 세그먼트 선택. 영화/시리즈, 국내/해외, 시간 질문이 같은 모양을 쓴다. */
@Composable
private fun <T> ChoiceSegment(
    items: List<T>,
    selected: T?,
    labelRes: (T) -> Int,
    onClick: (T) -> Unit,
) {
    val colors = MovieTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BoxShape)
            .background(colors.cardBg)
            .padding(MovieSpacing.space4),
    ) {
        items.forEach { item ->
            val isSelected = item == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(SegmentShape)
                    .background(if (isSelected) colors.selectedBg else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onClick(item) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(labelRes(item)),
                    style = if (isSelected) {
                        MovieTheme.typography.body.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MovieTheme.typography.body
                    },
                    color = if (isSelected) colors.white else colors.subText,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReceiptQuestionnairePreview() {
    MovieTheme {
        ReceiptQuestionnaire(
            selectedMood = ReceiptMood.TIRED,
            onMoodClick = {},
            selectedPeriod = ReceiptPeriod.ANY,
            onPeriodClick = {},
            selectedNation = ReceiptNation.ANY,
            onNationClick = {},
            selectedTime = ReceiptTime.WITHIN_120,
            onTimeClick = {},
            onHistoryClick = {},
            modifier = Modifier.padding(MovieSpacing.screenHorizontal),
        )
    }
}
