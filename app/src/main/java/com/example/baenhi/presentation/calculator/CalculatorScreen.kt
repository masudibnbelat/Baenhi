package com.example.baenhi.presentation.calculator

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.R
import com.example.baenhi.domain.calculator.AngleMode
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    initialScientific: Boolean = false,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = rememberAppColors()
    val useBengali = uiState.settings.bengaliNumerals
    var showHistorySheet by remember { mutableStateOf(false) }

    LaunchedEffect(initialScientific) {
        viewModel.setScientific(initialScientific)
    }

    if (showHistorySheet) {
        CalculatorHistorySheet(
            history = uiState.history,
            searchQuery = uiState.searchQuery,
            useBengali = useBengali,
            onSearchChange = { viewModel.setSearchQuery(it) },
            onSelect = {
                viewModel.restoreExpression(it)
                showHistorySheet = false
            },
            onSelectResult = {
                viewModel.restoreResult(it)
                showHistorySheet = false
            },
            onDelete = { viewModel.deleteHistoryItem(it) },
            onClearAll = { viewModel.clearAllHistory() },
            onDismiss = { showHistorySheet = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .testTag("calc_mode_selector")
                    ) {
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            onClick = { viewModel.setScientific(false) },
                            selected = !uiState.isScientific,
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = colors.primary,
                                activeContentColor = colors.onPrimary,
                                activeBorderColor = colors.primary,
                                inactiveContainerColor = colors.cardBg,
                                inactiveContentColor = colors.textPrimary,
                                inactiveBorderColor = colors.border
                            )
                        ) {
                            Text(stringResource(R.string.calculator_normal), maxLines = 1)
                        }
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            onClick = { viewModel.setScientific(true) },
                            selected = uiState.isScientific,
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = colors.primary,
                                activeContentColor = colors.onPrimary,
                                activeBorderColor = colors.primary,
                                inactiveContainerColor = colors.cardBg,
                                inactiveContentColor = colors.textPrimary,
                                inactiveBorderColor = colors.border
                            )
                        ) {
                            Text(stringResource(R.string.calculator_scientific), maxLines = 1)
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("btn_open_history")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = stringResource(R.string.history_title),
                            tint = colors.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.screenBg
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Display Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.cardBg)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("calc_display_card"),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    // Angle Mode Indicator (when in scientific)
                    if (uiState.isScientific) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.primaryPillBg,
                                modifier = Modifier
                                    .clickable { viewModel.toggleAngleMode() }
                                    .testTag("btn_toggle_angle_mode")
                            ) {
                                Text(
                                    text = uiState.angleMode.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accentDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Expression
                    val exprScrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(exprScrollState, reverseScrolling = true),
                        horizontalArrangement = Arrangement.End
                    ) {
                        val displayExpr = if (uiState.expression.isEmpty()) "0"
                        else if (useBengali) NumberUtils.toBengaliDigits(uiState.expression)
                        else uiState.expression

                        Text(
                            text = displayExpr,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = if (displayExpr.length > 14) 28.sp else 38.sp
                            ),
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.testTag("calc_expression_text")
                        )
                    }

                    // Live Result
                    if (uiState.liveResult.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val displayResult = if (useBengali) NumberUtils.toBengaliDigits(uiState.liveResult)
                        else uiState.liveResult

                        Text(
                            text = if (displayResult.startsWith("Cannot") || displayResult.startsWith("Invalid")) displayResult else "= $displayResult",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.testTag("calc_live_result_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val buttonHeight: Dp = if (uiState.isScientific) 42.dp else 52.dp

                // Scientific Keypad Extension (when toggled on)
                AnimatedVisibility(
                    visible = uiState.isScientific,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CalcKey(label = "sin", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("sin") }
                            CalcKey(label = "cos", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("cos") }
                            CalcKey(label = "tan", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("tan") }
                            CalcKey(label = "π", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("π") }
                            CalcKey(label = "e", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("e") }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CalcKey(label = "ln", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("ln") }
                            CalcKey(label = "log", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("log") }
                            CalcKey(label = "√", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("sqrt") }
                            CalcKey(label = "x²", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("x²") }
                            CalcKey(label = "xʸ", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("^") }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CalcKey(label = "n!", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("n!") }
                            CalcKey(label = "asin", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("asin") }
                            CalcKey(label = "acos", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("acos") }
                            CalcKey(label = "atan", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("atan") }
                            CalcKey(label = "abs", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isSpecial = true) { viewModel.onKeyPress("abs") }
                        }
                    }
                }

                // Main Reorganized Keypad
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Row 1: C, ⌫, (, )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalcKey(
                            label = "C",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isClear = true
                        ) { viewModel.onKeyPress("C") }

                        CalcKey(
                            label = "DEL",
                            icon = Icons.AutoMirrored.Filled.Backspace,
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isSpecial = true
                        ) { viewModel.onKeyPress("DEL") }

                        CalcKey(
                            label = "(",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isSpecial = true
                        ) { viewModel.onKeyPress("(") }

                        CalcKey(
                            label = ")",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isSpecial = true
                        ) { viewModel.onKeyPress(")") }
                    }

                    // Row 2: ^, %, ±, ÷
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalcKey(
                            label = "^",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isSpecial = true
                        ) { viewModel.onKeyPress("^") }

                        CalcKey(
                            label = "%",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isSpecial = true
                        ) { viewModel.onKeyPress("%") }

                        CalcKey(
                            label = "±",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isSpecial = true
                        ) { viewModel.onKeyPress("±") }

                        CalcKey(
                            label = "÷",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isOperator = true
                        ) { viewModel.onKeyPress("÷") }
                    }

                    // Row 3: 7, 8, 9, ×
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val d7 = if (useBengali) "৭" else "7"
                        val d8 = if (useBengali) "৮" else "8"
                        val d9 = if (useBengali) "৯" else "9"
                        CalcKey(label = d7, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("7") }
                        CalcKey(label = d8, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("8") }
                        CalcKey(label = d9, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("9") }
                        CalcKey(label = "×", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isOperator = true) { viewModel.onKeyPress("×") }
                    }

                    // Row 4: 4, 5, 6, −
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val d4 = if (useBengali) "৪" else "4"
                        val d5 = if (useBengali) "৫" else "5"
                        val d6 = if (useBengali) "৬" else "6"
                        CalcKey(label = d4, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("4") }
                        CalcKey(label = d5, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("5") }
                        CalcKey(label = d6, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("6") }
                        CalcKey(label = "−", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isOperator = true) { viewModel.onKeyPress("-") }
                    }

                    // Row 5: 1, 2, 3, +
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val d1 = if (useBengali) "১" else "1"
                        val d2 = if (useBengali) "২" else "2"
                        val d3 = if (useBengali) "৩" else "3"
                        CalcKey(label = d1, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("1") }
                        CalcKey(label = d2, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("2") }
                        CalcKey(label = d3, keyHeight = buttonHeight, modifier = Modifier.weight(1f)) { viewModel.onKeyPress("3") }
                        CalcKey(label = "+", keyHeight = buttonHeight, modifier = Modifier.weight(1f), isOperator = true) { viewModel.onKeyPress("+") }
                    }

                    // Row 6: 0 (weight 2f), ., =
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val d0 = if (useBengali) "০" else "0"
                        CalcKey(
                            label = d0,
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(2f)
                        ) { viewModel.onKeyPress("0") }

                        CalcKey(
                            label = ".",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.onKeyPress(".") }

                        CalcKey(
                            label = "=",
                            keyHeight = buttonHeight,
                            modifier = Modifier.weight(1f),
                            isEquals = true
                        ) { viewModel.onKeyPress("=") }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    keyHeight: Dp = 52.dp,
    isOperator: Boolean = false,
    isSpecial: Boolean = false,
    isClear: Boolean = false,
    isEquals: Boolean = false,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val containerColor = when {
        isEquals -> colors.primary
        // Clear is destructive: keep semantic error red.
        isClear -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
        isOperator -> colors.primaryPillBg
        isSpecial -> colors.headerBg
        else -> colors.cardBg
    }

    val contentColor = when {
        isEquals -> colors.onPrimary
        isClear -> MaterialTheme.colorScheme.onErrorContainer
        isOperator -> colors.accentDeep
        isSpecial -> colors.textSecondary
        else -> colors.textPrimary
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(keyHeight)
            .clip(RoundedCornerShape(16.dp))
            .testTag("key_$label"),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.4f)),
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (label.length > 3) 15.sp else 21.sp
                    ),
                    fontWeight = if (isOperator || isEquals || isClear) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor
                )
            }
        }
    }
}
