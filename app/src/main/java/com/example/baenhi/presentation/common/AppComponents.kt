package com.example.baenhi.presentation.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens

/**
 * Core reusable card used across the whole app: home stat cards, tools shelf, settings cards.
 *
 * One implementation gives a consistent radius, border, elevation and a subtle press-scale
 * animation. Screens compose content inside it rather than re-declaring `Card(...)`.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = rememberAppColors().cardBg,
    bordered: Boolean = true,
    contentPadding: androidx.compose.ui.unit.Dp = rememberAppDimens().cardPadding,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = rememberAppColors()
    val interaction = remember { MutableInteractionSource() }
    val animatedContainer by animateColorAsState(containerColor, label = "AppCardColor")
    val cardModifier = modifier.clip(AppShape.card).pressScale(interaction, pressedScale = 0.985f)
    val border = if (bordered) BorderStroke(1.dp, colors.border) else null
    val cardColors = CardDefaults.cardColors(
        containerColor = animatedContainer,
        contentColor = colors.textPrimary
    )
    // Flat design: a thin border separates cards, no shadow.
    val elevation = CardDefaults.cardElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp
    )
    val body: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content
        )
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            interactionSource = interaction,
            shape = AppShape.card,
            colors = cardColors,
            border = border,
            elevation = elevation,
            modifier = cardModifier,
            content = body
        )
    } else {
        // Not clickable: a plain Card. (A disabled clickable Card greyed the
        // content and announced itself as disabled to accessibility services.)
        Card(
            shape = AppShape.card,
            colors = cardColors,
            border = border,
            elevation = elevation,
            modifier = cardModifier,
            content = body
        )
    }
}

/** Small rounded label used for card categories ("তিথি", "Prayer Times", ...). */
@Composable
fun AppPill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = rememberAppColors().primary,
    containerColor: Color? = null,
    maxLines: Int = 2
) {
    val colors = rememberAppColors()
    Surface(
        shape = AppShape.pill,
        color = containerColor ?: color.copy(alpha = if (colors.isDark) 0.22f else 0.11f),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = AppTextStyles.cardHeader(),
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Standard information card: category pill + optional artwork + bold title + secondary body.
 * Used by the home "at a glance" grid and any other summary tile.
 */
@Composable
fun StatCard(
    header: String,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    extraTag: String? = null,
    artwork: (@Composable () -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    val colors = rememberAppColors()
    AppCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = rememberAppDimens().cardPaddingCompact
    ) {
        Box(Modifier.fillMaxWidth()) {
            // The emoji lives only as a big faint watermark in the
            // card background, clipped at the bottom-right corner —
            // no side circle/small duplicate squeezing the text, so
            // title and body keep the full card width.
            if (!extraTag.isNullOrEmpty()) {
                Text(
                    text = extraTag,
                    fontSize = 150.sp,
                    // Colour emoji ignore text-colour alpha, so fade
                    // the whole layer instead or it stays invisible/
                    // full-strength depending on the glyph.
                    modifier = Modifier
                        .matchParentSize()
                        .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                        .offset(x = 18.dp, y = 22.dp)
                        .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppPill(header)
            // Caller-supplied artwork (e.g. a drawn badge) still shows;
            // a plain emoji extraTag is background-only, above.
            if (artwork != null) artwork()
        }
        Spacer(Modifier.height(2.dp))
        // Title and body wrap fully — text is never cut off.
        Text(
            text = title,
            style = AppTextStyles.cardTitle(),
            color = colors.textPrimary
        )
        Text(
            text = body,
            style = AppTextStyles.cardBody(),
            color = colors.textSecondary
        )
            }
        }
    }
}

/** Section header: bold title, optional trailing action text. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val colors = rememberAppColors()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(18.dp)
                .clip(AppShape.pill)
                .background(colors.primary)
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        action?.invoke()
    }
}

/** Screen title used at the top of every tab/screen. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    subtitle: String? = null
) {
    val colors = rememberAppColors()
    val dimens = rememberAppDimens()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = dimens.sectionGap / 2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = AppTextStyles.screenTitle(), color = colors.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = AppTextStyles.cardBody(), color = colors.textSecondary)
            }
        }
        trailing?.invoke()
    }
}

/**
 * Quick action button used on the home screen (icon bubble + label).
 * Sized for [RowScope] with equal weight and a full 48dp touch target.
 */
@Composable
fun RowScope.QuickAction(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    testTag: String = "",
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .weight(1f)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .pressScale(interaction)
            .heightIn(min = 48.dp)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(shape = RoundedCornerShape(16.dp), color = colors.primaryPillBg) {
            Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.padding(11.dp).size(22.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

/**
 * Compact metric tile inside the home hero (label above, value below).
 * [labelColor]/[valueColor] default to the normal text colours; the hero
 * passes its on-hero colours so the metric stays legible on the gradient.
 * Text wraps instead of clipping, so narrow screens and large font scales
 * grow the tile rather than cutting words off.
 */
@Composable
fun RowScope.HeroMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    labelColor: Color? = null,
    valueColor: Color? = null,
    icon: (@Composable () -> Unit)? = null
) {
    val colors = rememberAppColors()
    Column(
        modifier = modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        icon?.invoke()
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor ?: colors.textSecondary,
            textAlign = TextAlign.Center,
            softWrap = true
        )
        Text(
            value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor ?: colors.textPrimary,
            textAlign = TextAlign.Center,
            softWrap = true
        )
    }
}

/**
 * Empty-state block for lists/grids ("no tools found", "no events").
 */
@Composable
fun EmptyState(
    title: String,
    message: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    action: (@Composable () -> Unit)? = null
) {
    val colors = rememberAppColors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            Surface(shape = CircleShape, color = colors.primaryPillBg) {
                Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.padding(14.dp).size(26.dp))
            }
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, textAlign = TextAlign.Center)
        if (message != null) {
            Text(message, style = AppTextStyles.cardBody(), color = colors.textSecondary, textAlign = TextAlign.Center)
        }
        action?.invoke()
    }
}

/** Star toggle used by the tools shelf favorites. */
@Composable
fun FavoriteToggle(
    checked: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = rememberAppColors()
    val starScale by animateFloatAsState(
        targetValue = if (checked) 1.18f else 1f,
        animationSpec = AppMotion.bounce(),
        label = "favoritePop"
    )
    IconToggleButton(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier) {
        Icon(
            imageVector = if (checked) Icons.Filled.Star else Icons.Filled.StarBorder,
            contentDescription = contentDescription,
            tint = if (checked) colors.primary else colors.textSecondary,
            modifier = Modifier.size(20.dp).graphicsLayer { scaleX = starScale; scaleY = starScale }
        )
    }
}

/** Disclosure chevron used on tappable rows. */
@Composable
fun Chevron(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Outlined.ExpandMore,
        contentDescription = null,
        tint = rememberAppColors().textSecondary,
        modifier = modifier.size(18.dp)
    )
}

/**
 * Tappable settings/info row: title + optional subtitle + optional trailing content.
 * Shared by Settings, About and any list-style surface.
 */
@Composable
fun AppListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    testTag: String = "",
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = rememberAppColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .then(if (onClick != null) Modifier.clip(AppShape.medium).clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 48.dp)
            .padding(horizontal = 2.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (onClick != null) {
            Chevron()
        }
    }
}

