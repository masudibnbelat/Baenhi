package com.example.baenhi.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.baenhi.ui.theme.rememberAppDimens

/**
 * Caps content width on tablets so text lines stay readable, and centers it.
 * On phones ([maxWidth]) is never hit, so it behaves like `fillMaxWidth()`.
 */
@Composable
fun ResponsiveContent(
    modifier: Modifier = Modifier,
    maxWidth: Dp = rememberAppDimens().contentMaxWidth,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = maxWidth).fillMaxWidth(), content = content)
    }
}

/**
 * Picks a column count for grids/paired card rows based on available width.
 * Phones get 2 columns, small tablets 3, large tablets 4.
 */
@Composable
fun adaptiveColumns(minItemWidth: Dp = 168.dp): Int {
    // Read the window width directly; the old version hid the calculation
    // inside an empty BoxWithConstraints, which emitted a stray layout node
    // and only worked by composition-order luck.
    val widthDp = LocalConfiguration.current.screenWidthDp
    return (widthDp / minItemWidth.value.toInt().coerceAtLeast(1)).coerceIn(2, 4)
}

/** True when the viewport is at least tablet-sized; screens can switch to two-pane layouts. */
@Composable
fun isWideLayout(): Boolean = LocalConfiguration.current.screenWidthDp >= 840

/**
 * Two-up card row that gracefully stacks on very narrow screens instead of squeezing cards.
 * Used by the home "at a glance" grid.
 */
@Composable
fun PairedCardsRow(
    modifier: Modifier = Modifier,
    spacing: Dp = rememberAppDimens().cardGap,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth < 320.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                Box(Modifier.fillMaxWidth()) { first() }
                Box(Modifier.fillMaxWidth()) { second() }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                Box(Modifier.weight(1f)) { first() }
                Box(Modifier.weight(1f)) { second() }
            }
        }
    }
}

/** Scrollable screen column with the standard responsive gutter applied. */
@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val dimens = rememberAppDimens()
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = dimens.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenGutter),
            content = content
        )
    }
}
