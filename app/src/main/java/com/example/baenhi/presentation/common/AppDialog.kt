package com.example.baenhi.presentation.common

import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.baenhi.ui.theme.AppShape
import kotlinx.coroutines.launch
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.Palette
import com.example.baenhi.ui.theme.percentHeight
import com.example.baenhi.ui.theme.percentWidth
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens

/** Visual variant of an [AppDialog]. */
enum class AppDialogStyle {
    /** Full-bleed page with the shared modal header — info / tool modals. */
    FullScreenPage,

    /** Centered card, 92% of screen width — pickers and detail modals. */
    Centered,

    /** Compact confirmation / alert card. */
    Alert
}

/**
 * The single reusable modal shell for the whole app.
 *
 * Design (v2.5.7): flat card surface from theme variables, a thin red
 * gradient line on top, round close/back buttons, titles and subtitles that
 * wrap instead of being cut, and percent-based sizing — width 92% of the
 * screen (capped on tablets), height at most 88%, padding as a percent of
 * the width — so it fits every device. Entry/exit is a short fade + rise,
 * light enough for low-end phones.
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
    // Keep the dialog composed while its exit animation runs.
    val transition = remember { MutableTransitionState(false) }
    transition.targetState = visible
    if (!transition.currentState && !transition.targetState) return
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    var closeSignal by remember { mutableIntStateOf(0) }
    val requestClose: () -> Unit = { if (dismissible) closeSignal++ }
    androidx.activity.compose.BackHandler(enabled = dismissible) { requestClose() }

    BottomSheetDialog(
        onDismissRequest = { if (dismissible) latestDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible
        ),
        closeSignal = closeSignal,
        // Data-heavy pages open full screen (2026-12-18).
        heightFraction = if (style == AppDialogStyle.FullScreenPage) 1f else null
    ) {
        when (style) {
            AppDialogStyle.FullScreenPage -> AppDialogPage(
                onDismiss = requestClose,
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
            AppDialogStyle.Centered, AppDialogStyle.Alert -> AppDialogCard(
                leadingBack = leadingBack,
                onDismiss = requestClose,
                title = title,
                subtitle = subtitle,
                badge = badge,
                headerActions = headerActions,
                footer = footer,
                scrollable = scrollable,
                testTag = testTag,
                modifier = modifier,
                maxWidthFraction = if (style == AppDialogStyle.Alert) 0.94f else 1f,
                content = content
            )
        }
    }
}

/**
 * The one close button every modal uses: red circle, white X — the same
 * in light and dark mode.
 */
@Composable
fun RedCloseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    val isBn = isBanglaUi()
    Surface(
        shape = CircleShape,
        color = colors.primary,
        shadowElevation = 4.dp,
        modifier = modifier.size(40.dp)
    ) {
        androidx.compose.material3.IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = if (isBn) "বন্ধ করুন" else "Close",
                tint = Palette.OnPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Small drag-handle pill at the top of every bottom sheet. */
@Composable
fun SheetHandle(modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Box(
        modifier
            .fillMaxWidth()
            .background(colors.screenBg)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .width(44.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.primary.copy(alpha = 0.55f))
        )
    }
}

/**
 * THE one reusable modal shell for the whole app (2026-12-18 redesign).
 * Every modal — AppDialog and every custom dialog — goes through here, so
 * they all behave the same:
 * - slides up from the bottom, animated
 * - height only as tall as the content needs (max 92% of screen), so
 *   there is never a big empty area inside the sheet
 * - drag the handle down to dismiss
 * - tapping outside the sheet closes it
 * - the background behind is NOT darkened; it is blurred instead
 *   (Android 12+ blur-behind; older versions just get no dim)
 */
@Composable
fun BottomSheetDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    heightFraction: Float? = null,
    closeSignal: Int = 0,
    content: @Composable () -> Unit
) {
    val colors = rememberAppColors()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    var closing by remember { mutableStateOf(false) }
    val transition = remember { MutableTransitionState(false) }
    transition.targetState = !closing
    val dragOffset = remember { Animatable(0f) }

    fun requestClose() {
        if (closing) return
        closing = true
        scope.launch {
            kotlinx.coroutines.delay(260)
            latestDismiss()
        }
    }
    LaunchedEffect(closeSignal) {
        if (closeSignal > 0) requestClose()
    }

    Dialog(
        onDismissRequest = { requestClose() },
        properties = DialogProperties(
            dismissOnBackPress = properties.dismissOnBackPress,
            dismissOnClickOutside = properties.dismissOnClickOutside,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        // No dim, no tint, no blur: app screen stays visible behind
        // the sheet, only the sheet shadow falls on it (2026-12-18).
        val view = LocalView.current
        SideEffect {
            // Walk up: LocalView's direct parent is not always the
            // DialogWindowProvider, which left the window opaque white.
            var parentView: android.view.ViewParent? = view.parent
            var window: android.view.Window? =
                (view as? DialogWindowProvider)?.window
            while (window == null && parentView != null) {
                if (parentView is DialogWindowProvider) {
                    window = parentView.window
                    break
                }
                parentView = (parentView as? android.view.View)?.parent
            }
            if (window != null) {
                window.setDimAmount(0f)
                // Fully transparent outside the sheet: the app screen
                // behind must be visible, only the sheet shadow shows.
                window.setBackgroundDrawableResource(android.R.color.transparent)
                window.decorView.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                // Status-bar icons must stay visible over the sheet:
                // dark icons in light mode, light icons in dark mode.
                val insetsController = androidx.core.view.WindowInsetsControllerCompat(window, view)
                insetsController.isAppearanceLightStatusBars = !colors.isDark
                insetsController.isAppearanceLightNavigationBars = !colors.isDark
            }
        }
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (properties.dismissOnClickOutside) requestClose()
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            val fullScreen = (heightFraction ?: 0.92f) >= 1f
            val maxSheetHeight = maxHeight * (heightFraction ?: 0.92f)
            AnimatedVisibility(
                visibleState = transition,
                enter = slideInVertically(
                    tween(340, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                ) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(240)) { it } + fadeOut(tween(160))
            ) {
                val sheetShape = if (fullScreen) RoundedCornerShape(0.dp)
                    else RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                Surface(
                    shape = sheetShape,
                    color = colors.screenBg,
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (fullScreen) Modifier.fillMaxHeight()
                            else Modifier.heightIn(max = maxSheetHeight)
                        )
                        .offset { androidx.compose.ui.unit.IntOffset(0, dragOffset.value.toInt()) }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* taps on the sheet itself never close it */ }
                ) {
                    Column(
                        Modifier
                            .clip(sheetShape)
                            .then(if (fullScreen) Modifier.fillMaxHeight() else Modifier)
                            .then(if (fullScreen) Modifier.statusBarsPadding() else Modifier)
                    ) {
                        SheetHandle(
                            modifier = Modifier.pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        scope.launch {
                                            dragOffset.snapTo(
                                                (dragOffset.value + dragAmount).coerceAtLeast(0f)
                                            )
                                        }
                                    },
                                    onDragEnd = {
                                        val threshold = with(density) { 70.dp.toPx() }
                                        scope.launch {
                                            if (dragOffset.value > threshold) {
                                                dragOffset.animateTo(
                                                    dragOffset.value + with(density) { 600.dp.toPx() },
                                                    tween(220)
                                                )
                                                latestDismiss()
                                            } else {
                                                dragOffset.animateTo(0f, tween(220))
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch { dragOffset.animateTo(0f, tween(220)) }
                                    }
                                )
                            }
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .then(if (fullScreen) Modifier.weight(1f) else Modifier)
                        ) { content() }
                    }
                }
            }
        }
    }
}

/** Hardware/gesture back for custom modal shells: always closes the modal. */
@Composable
fun ModalBackHandler(onDismiss: () -> Unit) {
    val latest by rememberUpdatedState(onDismiss)
    androidx.activity.compose.BackHandler(enabled = true) { latest() }
}

/** Thin red gradient line — the one accent every modal shares. */
@Composable
fun ThinGradientLine(modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Box(
        modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(Brush.horizontalGradient(colors.headerGradientColors))
    )
}

/** Round icon button used for modal back/close. */
@Composable
fun ModalIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color? = null
) {
    val colors = rememberAppColors()
    Surface(
        shape = CircleShape,
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier.size(44.dp)
    ) {
        androidx.compose.material3.IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint ?: colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Shared modal header: back/close button, wrapping title + subtitle,
 * optional badge pill and trailing actions, thin gradient line below.
 * Custom full-screen dialogs use this instead of building their own header.
 */
@Composable
fun ModalHeader(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badge: String? = null,
    leadingBack: Boolean = true,
    showClose: Boolean = true,
    headerActions: (@Composable () -> Unit)? = null
) {
    val colors = rememberAppColors()
    val dimens = rememberAppDimens()
    val isBn = isBanglaUi()
    Column(modifier.fillMaxWidth().background(colors.screenBg)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimens.screenGutter,
                    vertical = percentHeight(0.01f).coerceIn(7.dp, 11.dp)
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(percentWidth(0.025f).coerceIn(8.dp, 14.dp))
        ) {
            if (leadingBack) {
                ModalIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (isBn) "ফিরে যান" else "Back",
                    onClick = onDismiss
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Title shrinks instead of wrapping to a second line.
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = when {
                                title.length > 30 -> 13.sp
                                title.length > 24 -> 14.5.sp
                                title.length > 18 -> 15.5.sp
                                else -> 16.sp
                            }
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) AppPill(badge)
                }
                if (subtitle != null) {
                    Text(subtitle, style = AppTextStyles.caption(), color = colors.textSecondary)
                }
            }
            if (headerActions != null) {
                headerActions()
            }
            if (showClose) {
                RedCloseButton(onClick = onDismiss)
            }
        }
        ThinGradientLine()
    }
}

/** Shared modal footer with one full-width close button. */
@Composable
fun ModalCloseFooter(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    closeText: String? = null
) {
    val colors = rememberAppColors()
    val dimens = rememberAppDimens()
    val isBn = isBanglaUi()
    Column(modifier.fillMaxWidth().background(colors.screenBg)) {
        HorizontalDivider(color = colors.divider)
        Box(
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimens.screenGutter,
                    vertical = percentHeight(0.014f).coerceIn(10.dp, 16.dp)
                )
        ) {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    closeText ?: if (isBn) "বন্ধ করুন" else "Close",
                    color = Palette.OnPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AppDialogPage(
    onDismiss: () -> Unit,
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
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        color = colors.screenBg
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            ModalHeader(
                title = title,
                subtitle = subtitle,
                badge = badge,
                // Full-screen data pages: back button top-left, no X.
                leadingBack = true,
                showClose = false,
                onDismiss = onDismiss,
                headerActions = headerActions
            )
            Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = dimens.contentMaxWidth)
                        .fillMaxWidth()
                        .then(
                            if (scrollable) Modifier.verticalScroll(rememberScrollState())
                            else Modifier.fillMaxHeight()
                        )
                        .padding(
                            horizontal = dimens.screenGutter,
                            vertical = percentHeight(0.018f).coerceIn(12.dp, 20.dp)
                        ),
                    verticalArrangement = Arrangement.spacedBy(dimens.cardGap),
                    content = content
                )
            }
            footer?.let {
                HorizontalDivider(color = colors.divider)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(colors.screenBg)
                        .padding(
                            horizontal = dimens.screenGutter,
                            vertical = percentHeight(0.014f).coerceIn(10.dp, 16.dp)
                        )
                ) { it() }
            }
        }
    }
}

@Composable
private fun AppDialogCard(
    leadingBack: Boolean = false,
    onDismiss: () -> Unit,
    title: String,
    subtitle: String?,
    badge: String?,
    headerActions: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)?,
    scrollable: Boolean,
    testTag: String?,
    modifier: Modifier,
    maxWidthFraction: Float,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = rememberAppColors()
    val isBn = isBanglaUi()
    BoxWithConstraints(
        Modifier.fillMaxWidth().imePadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Bottom sheet: full width (capped on tablets), height as needed.
        val dialogWidth = minOf(maxWidth * maxWidthFraction, 640.dp)
        val sidePadding = (dialogWidth * 0.055f).coerceIn(16.dp, 26.dp)
        Surface(
            modifier = modifier
                .width(dialogWidth)
                .heightIn(max = maxHeight * 0.92f)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            shape = AppShape.dialog,
            color = colors.cardBg,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 8.dp
        ) {
            Column(Modifier.clip(AppShape.dialog)) {
                ThinGradientLine()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = sidePadding, end = sidePadding * 0.7f, top = sidePadding * 0.85f),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (leadingBack) {
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isBn) "ফিরে যান" else "Back",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (badge != null) AppPill(badge)
                        }
                        if (subtitle != null) {
                            Text(
                                subtitle,
                                style = AppTextStyles.cardBody(),
                                color = colors.textSecondary
                            )
                        }
                    }
                    if (headerActions != null) {
                        headerActions()
                        RedCloseButton(onClick = onDismiss)
                    } else {
                        RedCloseButton(onClick = onDismiss)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                        .padding(horizontal = sidePadding, vertical = sidePadding * 0.7f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
                if (footer != null) {
                    HorizontalDivider(color = colors.divider)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = sidePadding, vertical = sidePadding * 0.65f)
                    ) { footer() }
                } else {
                    Spacer(Modifier.height(sidePadding * 0.4f))
                }
            }
        }
    }
}

/**
 * Standard footer buttons for any modal. Close is outlined, the primary
 * action is filled; labels wrap to two lines instead of being cut.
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
        horizontalArrangement = Arrangement.spacedBy(percentWidth(0.025f).coerceIn(8.dp, 14.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
        ) {
            Text(closeText, color = colors.textPrimary, textAlign = TextAlign.Center)
        }
        if (primaryText != null && onPrimary != null) {
            Button(
                onClick = onPrimary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1.4f).heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (destructive) colors.fridayColor else colors.primary
                )
            ) {
                Text(primaryText, color = Palette.OnPrimary, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Reads the current app language without needing a settings parameter. */
@Composable
private fun isBanglaUi(): Boolean =
    com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"

/** Simple close icon button used by full-screen page headers. */
@Composable
fun DialogBackButton(onClick: () -> Unit, contentDescription: String = "Back") {
    ModalIconButton(
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = contentDescription,
        onClick = onClick
    )
}

/** Compact row used inside dialogs for "label: value" detail rows. Text wraps fully. */
@Composable
fun DialogDetailRow(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = AppShape.medium,
        color = colors.headerBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(
                horizontal = percentWidth(0.04f).coerceIn(12.dp, 18.dp),
                vertical = percentHeight(0.012f).coerceIn(9.dp, 14.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(label, style = AppTextStyles.cardHeader(), color = colors.primary)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}

/** Round icon container used in alert headers. */
@Composable
fun DialogBadgeIcon(icon: ImageVector, tint: Color = rememberAppColors().primary) {
    Surface(shape = CircleShape, color = tint.copy(alpha = 0.12f)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(12.dp).size(24.dp))
    }
}
