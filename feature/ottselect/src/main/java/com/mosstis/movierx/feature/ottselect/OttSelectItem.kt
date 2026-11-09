package com.mosstis.movierx.feature.ottselect

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mosstis.movierx.core.designsystem.theme.MovieSpacing
import com.mosstis.movierx.core.designsystem.theme.MovieTheme
import com.mosstis.movierx.domain.provider.model.Provider

private val ItemShape = RoundedCornerShape(12.dp)
private val CheckBoxShape = RoundedCornerShape(6.dp)
private val LogoShape = RoundedCornerShape(4.dp)

@Composable
internal fun OttSelectItem(
    provider: Provider,
    isSelected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MovieTheme.colors
    val borderModifier = if (isSelected) {
        Modifier.border(1.dp, colors.white, ItemShape)
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .clip(ItemShape)
            .background(if (isSelected) colors.selectedBg else colors.cardBg)
            .then(borderModifier)
            .toggleable(
                value = isSelected,
                role = Role.Checkbox,
                onValueChange = onSelectedChange,
            )
            .padding(
                horizontal = MovieSpacing.space16,
                vertical = MovieSpacing.space12,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space8),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.space4),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MovieSpacing.space4),
            ) {
                AsyncImage(
                    model = provider.logoImg,
                    contentDescription = null,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(LogoShape),
                    contentScale = ContentScale.Fit,
                )
                Text(
                    text = provider.ottNameKo,
                    style = MovieTheme.typography.sectionTitle,
                    color = colors.white,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = stringResource(R.string.ott_select_movie_count, provider.totalCount),
                style = MovieTheme.typography.meta,
                color = colors.subText,
                maxLines = 1,
            )
        }
        OttSelectCheckMark(isSelected = isSelected)
    }
}

@Composable
private fun OttSelectCheckMark(isSelected: Boolean) {
    val colors = MovieTheme.colors
    val modifier = if (isSelected) {
        Modifier.background(colors.white, CheckBoxShape)
    } else {
        Modifier.border(1.dp, colors.selectedBg, CheckBoxShape)
    }

    Box(
        modifier = Modifier
            .size(24.dp)
            .then(modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Canvas(modifier = Modifier.size(14.dp)) {
                val check = Path().apply {
                    moveTo(size.width * 0.1f, size.height * 0.5f)
                    lineTo(size.width * 0.4f, size.height * 0.8f)
                    lineTo(size.width * 0.9f, size.height * 0.2f)
                }
                drawPath(
                    path = check,
                    color = colors.black,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun OttSelectItemPreview() {
    MovieTheme {
        Column(
            modifier = Modifier.padding(MovieSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(MovieSpacing.space12),
        ) {
            OttSelectItem(
                provider = previewProvider,
                isSelected = true,
                onSelectedChange = {},
                modifier = Modifier.width(170.dp),
            )
            OttSelectItem(
                provider = previewProvider,
                isSelected = false,
                onSelectedChange = {},
                modifier = Modifier.width(170.dp),
            )
        }
    }
}

private val previewProvider = Provider(
    id = "8",
    ottNameKo = "넷플릭스",
    ottNameEn = "Netflix",
    logoImg = "",
    totalCount = 1240,
)
