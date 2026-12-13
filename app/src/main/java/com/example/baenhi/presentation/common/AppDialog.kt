package com.example.baenhi.presentation.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens

/** Visual variant of an [AppDialog]. */
enum class AppDialogStyle {
    /** Full-bleed sheet-style page with a header bar - used by info / tool modals. */
    FullScreenPage,

    /** Large centered surface with rounded corners - used for pickers and about dialogs. */
    Centered,

    /** Compact confirmation / alert with an icon, title, message and actions. */
    Alert
}

/**
 * The single modal shell for the entire app.
 *
 * Every modal uses this composable, which guarantees:
 *  - the same rounded corners, colors, spacing and scrim on phone and tablet,
 *  - responsive width (fills the screen on phones, caps at a comfortable width on tablets),
 *  - smooth spring entry/exit animations,
 *  - a consistent header with title, subtitle, optional leading back/close and trailing action,
 *  - scrollable content and a pinned action bar with the standard "Close" + primary button pair.
 *
 * Use [AppDialogStyle.FullScreenPage] for content-heavy modals (holidays list, panjika, duas),
 * [AppDialogStyle.Centered] for pickers, and [AppDialogStyle.Alert] for confirmations.
 */
@Composable
fun AppDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    style: AppDialogStyle = AppDialogStyle.Centered,
    subtitle: String? = null,
    badge: String? = null,
    leadingBack: Boolean = false,
    scrollable: Boolean = true,
    dismissible: Boolean = true,
    headerActions: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    // Keep the dialog composed while its exit animation runs; returning as
    // soon as `visible` flipped false (the old code) killed the exit motion.
    val transition = remember { MutableTransitionState(false) }
    transition.targetState = visible
    if (!transition.currentState && !transition.targetState) return
    val latestDismiss by rememberUpdatedState(onDismissRequest)

    Dialog(
        onDismissRequest = { if (dismissible) latestDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = style != AppDialogStyle.Centered,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible,
            decorFitsSystemWindows = style != AppDialogStyle.FullScreenPage
        )
    ) {
        AnimatedVisibility(
            visibleState = transition,
            enter = fadeIn(tween(200)) +
                slideInVertically(spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)) { it / 14 } +
                scaleIn(tween(220), initialScale = 0.97f),
            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 18 } +
                scaleOut(tween(160), targetScale = 0.98f)
        ) {
            when (style) {
                AppDialogStyle.FullScreenPage -> AppDialogPage(
                    onDismiss = { latestDismiss() },
                    isBn = isBanglaUi(),
                    title = title,
                    subtitle = subtitle,
                    badge = badge,
                    leadingBack = leadingBack,
                    scrollable = scrollable,
                    headerActions = headerActions,
                    footer = footer,
                    testTag = testTag,
                    modifier = modifier,
                    content = content
                )
                AppDialogStyle.Centered -> AppDialogCentered(
                    title = title,
                    subtitle = subtitle,
                    badge = badge,
                    headerActions = headerActions,
                    footer = footer,
                    scrollable = scrollable,
                    testTag = testTag,
                    modifier = modifier,
                    content = content
                )
                AppDialogStyle.Alert -> AppDialogAlert(
                    title = title,
                    subtitle = subtitle,
                    footer = footer,
                    testTag = testTag,
                    modifier = modifier,
                    content = content
                )
            }
        }
    }
}

@Composable
private fun AppDialogPage(
    onDismiss: () -> Unit,
    isBn: Boolean,
    title: String,
    subtitle: String?,
    badge: String?,
    leadingBack: Boolean,
    scrollable: Boolean,
    headerActions: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)?,
    testTag: String?,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = rememberAppColors()
    val dimens = rememberAppDimens()
    Surface(
        modifier = modifier
            .fillMaxSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        color = colors.screenBg
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            DialogHeader(isBn, title, subtitle, badge, leadingBack, onDismiss, headerActions)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(horizontal = dimens.screenGutter, vertical = dimens.sectionGap / 2),
                verticalArrangement = Arrangement.spacedBy(dimens.cardGap),
                content = content
            )
            footer?.let {
                HorizontalDivider(color = colors.divider)
                Box(Modifier.fillMaxWidth().padding(horizontal = dimens.screenGutter, vertical = 12.dp)) { it() }
            }
        }
    }
}

@Composable
private fun AppDialogCentered(
    title: String,
    subtitle: String?,
    badge: String?,
    headerActions: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)?,
    scrollable: Boolean,
    testTag: String?,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = rememberAppColors()
    val dimens = rememberAppDimens()
    BoxWithConstraints(
        Modifier.fillMaxSize().imePadding().padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        val maxDialogWidth: Dp = minOf(maxWidth * 0.92f, 520.dp)
        Surface(
            modifier = modifier
                .widthIn(max = maxDialogWidth)
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            shape = AppShape.dialog,
            color = colors.cardBg,
            tonalElevation = 2.dp,
            shadowElevation = 18.dp
        ) {
            Column {
                Column(Modifier.padding(horizontal = dimens.cardPadding, vertical = dimens.cardPadding / 1.25f)) {
                    if (badge != null) {
                        AppPill(badge)
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    if (subtitle != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(subtitle, style = AppTextStyles.cardBody(), color = colors.textSecondary)
                    }
                }
                HorizontalDivider(color = colors.divider)
                Column(
                    modifier = Modifier
                        .heightIn(max = this@BoxWithConstraints.maxHeight * 0.62f)
                        .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                        .padding(horizontal = dimens.cardPadding, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = content
                )
                if (footer != null || headerActions != null) {
                    HorizontalDivider(color = colors.divider)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.cardPadding, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        footer?.invoke()
                    }
                }
            }
        }
    }
}

@Composable
private fun AppDialogAlert(
    title: String,
    subtitle: String?,
    footer: (@Composable () -> Unit)?,
    testTag: String?,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = rememberAppColors()
    val dimens = rememberAppDimens()
    Box(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
    Surface(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = AppShape.dialog,
        color = colors.cardBg,
        shadowElevation = 16.dp
    ) {
        Column(Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = AppTextStyles.cardBody(), color = colors.textSecondary)
            }
            content()
            if (footer != null) {
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { footer() }
            }
        }
    }
    }
}

@Composable
private fun DialogHeader(
    isBn: Boolean,
    title: String,
    subtitle: String?,
    badge: String?,
    leadingBack: Boolean,
    onDismiss: () -> Unit,
    headerActions: (@Composable () -> Unit)?
) {
    val colors = rememberAppColors()
    val dimens = rememberAppDimens()
    Surface(color = colors.headerBg, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.screenGutter / 1.5f, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingBack) {
                DialogBackButton(onClick = onDismiss, contentDescription = if (isBn) "ফিরে যান" else "Back")
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Column(Modifier.weight(1f)) {
                if (badge != null) AppPill(badge)
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
                if (subtitle != null) {
                    Text(subtitle, style = AppTextStyles.caption(), color = colors.textSecondary, maxLines = 1)
                }
            }
            headerActions ?: IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = if (isBn) "বন্ধ করুন" else "Close")
            }
        }
    }
}

/**
 * Standard footer buttons for any [AppDialog].
 * Close is always outlined; the primary action is filled and animates a subtle press ripple.
 */
@Composable
fun DialogActions(
    closeText: String,
    modifier: Modifier = Modifier,
    primaryText: String? = null,
    destructive: Boolean = false,
    onClose: () -> Unit,
    onPrimary: (() -> Unit)? = null
) {
    val colors = rememberAppColors()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text(closeText) }
        if (primaryText != null && onPrimary != null) {
            Button(
                onClick = onPrimary,
                modifier = Modifier.weight(1.4f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (destructive) colors.fridayColor else colors.green
                )
            ) { Text(primaryText) }
        }
    }
}

/** Reads the current app language without needing a settings parameter. */
@Composable
private fun isBanglaUi(): Boolean = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"

/** Simple close icon button used by full-screen page headers. */
@Composable
fun DialogBackButton(onClick: () -> Unit, contentDescription: String = "Back") {
    IconButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = contentDescription)
    }
}

/** Compact row used inside dialogs for "label: value" detail rows. */
@Composable
fun DialogDetailRow(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = AppShape.small,
        color = colors.cardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.divider),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(label, style = AppTextStyles.cardHeader(), color = colors.green)
            Spacer(Modifier.height(3.dp))
            Text(value, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}

/** Round icon container used in alert headers. */
@Composable
fun DialogBadgeIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color = rememberAppColors().green) {
    Surface(shape = CircleShape, color = tint.copy(alpha = 0.12f)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(12.dp).size(24.dp))
    }
}
