package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HistoryEntry
import com.example.engine.AngleUnit
import com.example.engine.MathErrorType
import com.example.ui.components.KeyVariant
import com.example.ui.components.TactileKey
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.CalculatorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onSmartParenthesis: () -> Unit,
    onOpenParen: () -> Unit,
    onCloseParen: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onEquals: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onToggleScientific: () -> Unit,
    onToggleSecondFunction: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onOpenHistory: () -> Unit,
    onCloseHistory: () -> Unit,
    onUseHistoryItem: (String) -> Unit,
    onDeleteHistoryItem: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onCycleThemeMode: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.copied_to_clipboard)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 720.dp

        if (isExpanded) {
            // Canonical Two-Pane Tablet / Landscape Layout
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Pane: Scientific Pad + Live History Tape
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CalculatorTopUtilityBar(
                        state = state,
                        showHistoryButton = false,
                        showScientificToggle = false,
                        onToggleAngleUnit = onToggleAngleUnit,
                        onToggleScientific = onToggleScientific,
                        onOpenHistory = onOpenHistory,
                        onCycleThemeMode = onCycleThemeMode
                    )
                    ScientificKeypad(
                        state = state,
                        onToggleSecondFunction = onToggleSecondFunction,
                        onFunction = onFunction,
                        onConstant = onConstant,
                        onPostfix = onPostfix,
                        onOperator = onOperator,
                        onOpenParen = onOpenParen,
                        onCloseParen = onCloseParen,
                        onMemoryClear = onMemoryClear,
                        onMemoryRecall = onMemoryRecall,
                        onMemoryAdd = onMemoryAdd,
                        onMemorySubtract = onMemorySubtract
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ApexTheme.calcPalette.displayBorder)
                    ) {
                        HistoryTapePanel(
                            history = state.history,
                            onUseItem = onUseHistoryItem,
                            onDeleteItem = onDeleteHistoryItem,
                            onClearHistory = onClearHistory
                        )
                    }
                }

                // Right Pane: Display + Standard Pro Keypad
                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DisplayBezel(
                        state = state,
                        onBackspace = onBackspace,
                        onCopy = { text ->
                            clipboard.setText(AnnotatedString(text))
                            onShowMessage(copiedMessage)
                        },
                        modifier = Modifier.weight(0.32f)
                    )
                    StandardKeypad(
                        state = state,
                        onDigit = onDigit,
                        onDecimal = onDecimal,
                        onOperator = onOperator,
                        onSmartParenthesis = onSmartParenthesis,
                        onPercent = onPercent,
                        onToggleSign = onToggleSign,
                        onEquals = onEquals,
                        onClear = onClear,
                        modifier = Modifier.weight(0.68f)
                    )
                }
            }
        } else {
            // Compact / Portrait Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalculatorTopUtilityBar(
                    state = state,
                    showHistoryButton = true,
                    showScientificToggle = true,
                    onToggleAngleUnit = onToggleAngleUnit,
                    onToggleScientific = onToggleScientific,
                    onOpenHistory = onOpenHistory,
                    onCycleThemeMode = onCycleThemeMode
                )

                DisplayBezel(
                    state = state,
                    onBackspace = onBackspace,
                    onCopy = { text ->
                        clipboard.setText(AnnotatedString(text))
                        onShowMessage(copiedMessage)
                    },
                    modifier = Modifier.weight(if (state.isScientificExpanded) 0.27f else 0.34f)
                )

                AnimatedVisibility(
                    visible = state.isScientificExpanded,
                    enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                    exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
                ) {
                    ScientificKeypad(
                        state = state,
                        onToggleSecondFunction = onToggleSecondFunction,
                        onFunction = onFunction,
                        onConstant = onConstant,
                        onPostfix = onPostfix,
                        onOperator = onOperator,
                        onOpenParen = onOpenParen,
                        onCloseParen = onCloseParen,
                        onMemoryClear = onMemoryClear,
                        onMemoryRecall = onMemoryRecall,
                        onMemoryAdd = onMemoryAdd,
                        onMemorySubtract = onMemorySubtract
                    )
                }

                StandardKeypad(
                    state = state,
                    onDigit = onDigit,
                    onDecimal = onDecimal,
                    onOperator = onOperator,
                    onSmartParenthesis = onSmartParenthesis,
                    onPercent = onPercent,
                    onToggleSign = onToggleSign,
                    onEquals = onEquals,
                    onClear = onClear,
                    modifier = Modifier.weight(if (state.isScientificExpanded) 0.50f else 0.66f)
                )
            }
        }
    }

    if (state.isHistorySheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseHistory,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            HistoryTapePanel(
                history = state.history,
                onUseItem = onUseHistoryItem,
                onDeleteItem = onDeleteHistoryItem,
                onClearHistory = onClearHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
            )
        }
    }
}

@Composable
private fun CalculatorTopUtilityBar(
    state: CalculatorUiState,
    showHistoryButton: Boolean,
    showScientificToggle: Boolean,
    onToggleAngleUnit: () -> Unit,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onCycleThemeMode: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = stringResource(R.string.brand_badge),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, ApexTheme.calcPalette.keyBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleAngleUnit)
                    .testTag("angle_unit_toggle")
            ) {
                Text(
                    text = if (state.angleUnit == AngleUnit.DEG) {
                        stringResource(R.string.mode_deg)
                    } else {
                        stringResource(R.string.mode_rad)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showScientificToggle) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.isScientificExpanded) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleScientific)
                        .testTag("scientific_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Functions,
                            contentDescription = stringResource(R.string.cd_toggle_scientific),
                            tint = if (state.isScientificExpanded) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "SCI",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.isScientificExpanded) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            if (showHistoryButton) {
                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.testTag("history_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (state.history.isNotEmpty()) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text(
                                        text = if (state.history.size > 9) "9+" else state.history.size.toString(),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = stringResource(R.string.cd_open_history),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            IconButton(
                onClick = onCycleThemeMode,
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = when (state.themeMode) {
                        ThemeMode.DARK -> Icons.Rounded.DarkMode
                        ThemeMode.LIGHT -> Icons.Rounded.LightMode
                        ThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                    },
                    contentDescription = stringResource(R.string.cd_toggle_theme),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DisplayBezel(
    state: CalculatorUiState,
    onBackspace: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ApexTheme.calcPalette
    val scrollState = rememberScrollState()

    LaunchedEffect(state.expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val errorMessage = when (state.errorType) {
        MathErrorType.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
        MathErrorType.DOMAIN -> stringResource(R.string.error_domain)
        MathErrorType.SYNTAX -> stringResource(R.string.error_syntax)
        MathErrorType.OVERFLOW -> stringResource(R.string.error_overflow)
        null -> null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calculator_display"),
        shape = RoundedCornerShape(24.dp),
        color = palette.displayBackground,
        border = BorderStroke(1.dp, palette.displayBorder),
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.displayBackground,
                            palette.displayBackground.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Status & quick display actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.hasMemory) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "M ${state.memoryValue}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val copyCandidate = state.livePreview.ifEmpty {
                            if (state.expression.isNotEmpty() && state.errorType == null) state.expression else ""
                        }
                        if (copyCandidate.isNotEmpty()) {
                            IconButton(
                                onClick = { onCopy(copyCandidate) },
                                modifier = Modifier.testTag("copy_result_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_result),
                                    tint = palette.subtleLabel,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onBackspace,
                            modifier = Modifier.testTag("backspace_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = stringResource(R.string.cd_backspace),
                                tint = palette.operatorKeyContent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Expression + Live Result area
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    val exprLength = state.expression.length
                    val dynamicFontSize = when {
                        exprLength <= 10 -> 42.sp
                        exprLength <= 16 -> 34.sp
                        exprLength <= 24 -> 27.sp
                        else -> 22.sp
                    }

                    val operatorColor = palette.operatorKeyContent
                    val functionColor = palette.livePreviewAccent
                    val primaryColor = MaterialTheme.colorScheme.onSurface

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        if (state.expression.isEmpty()) {
                            Text(
                                text = "0",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 42.sp,
                                color = palette.subtleLabel.copy(alpha = 0.55f),
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = buildSyntaxHighlightedExpression(
                                    expression = state.expression,
                                    primaryColor = primaryColor,
                                    operatorColor = operatorColor,
                                    functionColor = functionColor
                                ),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = dynamicFontSize,
                                maxLines = 1,
                                modifier = Modifier.testTag("expression_text")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    AnimatedContent(
                        targetState = errorMessage ?: if (state.livePreview.isNotEmpty()) "= ${state.livePreview}" else "",
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "live_preview_anim"
                    ) { preview ->
                        Text(
                            text = preview,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (errorMessage != null) 16.sp else 22.sp,
                            color = if (errorMessage != null) {
                                MaterialTheme.colorScheme.error
                            } else {
                                palette.livePreviewAccent
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("live_preview_text")
                        )
                    }
                }
            }
        }
    }
}

private fun buildSyntaxHighlightedExpression(
    expression: String,
    primaryColor: Color,
    operatorColor: Color,
    functionColor: Color
): AnnotatedString = buildAnnotatedString {
    val operators = setOf('+', '−', '×', '÷', '^', '%')
    val sciChars = setOf('π', 'e', '√', '∛', '(', ')', '!', '²', '³')
    var i = 0
    while (i < expression.length) {
        val ch = expression[i]
        when {
            ch in operators -> {
                withStyle(SpanStyle(color = operatorColor)) { append(ch) }
                i++
            }
            ch in sciChars -> {
                withStyle(SpanStyle(color = functionColor)) { append(ch) }
                i++
            }
            ch.isLetter() -> {
                val start = i
                while (i < expression.length && (expression[i].isLetter() || expression[i] == '⁻' || expression[i] == '¹')) {
                    i++
                }
                withStyle(SpanStyle(color = functionColor)) {
                    append(expression.substring(start, i))
                }
            }
            else -> {
                withStyle(SpanStyle(color = primaryColor)) { append(ch) }
                i++
            }
        }
    }
}

@Composable
private fun ScientificKeypad(
    state: CalculatorUiState,
    onToggleSecondFunction: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onOperator: (String) -> Unit,
    onOpenParen: () -> Unit,
    onCloseParen: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit
) {
    val inv = state.isSecondFunctionActive
    val haptics = state.hapticsEnabled

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Memory & Constants Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TactileKey("2nd", onToggleSecondFunction, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, isActive = inv, fontSize = 13.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_2nd")
            TactileKey("MC", onMemoryClear, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 13.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_mc")
            TactileKey("MR", onMemoryRecall, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 13.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_mr")
            TactileKey("M+", onMemoryAdd, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 13.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_m_plus")
            TactileKey("M−", onMemorySubtract, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 13.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_m_minus")
            TactileKey("(", onOpenParen, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 15.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_open_paren")
        }

        // Trig & Logs Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TactileKey(
                label = if (inv) "sin⁻¹" else "sin",
                onClick = { onFunction(if (inv) "sin⁻¹(" else "sin(") },
                modifier = Modifier.weight(1f),
                variant = KeyVariant.SCIENTIFIC,
                hapticsEnabled = haptics,
                fontSize = 13.sp,
                shape = RoundedCornerShape(14.dp),
                testTag = "sci_sin"
            )
            TactileKey(
                label = if (inv) "cos⁻¹" else "cos",
                onClick = { onFunction(if (inv) "cos⁻¹(" else "cos(") },
                modifier = Modifier.weight(1f),
                variant = KeyVariant.SCIENTIFIC,
                hapticsEnabled = haptics,
                fontSize = 13.sp,
                shape = RoundedCornerShape(14.dp),
                testTag = "sci_cos"
            )
            TactileKey(
                label = if (inv) "tan⁻¹" else "tan",
                onClick = { onFunction(if (inv) "tan⁻¹(" else "tan(") },
                modifier = Modifier.weight(1f),
                variant = KeyVariant.SCIENTIFIC,
                hapticsEnabled = haptics,
                fontSize = 13.sp,
                shape = RoundedCornerShape(14.dp),
                testTag = "sci_tan"
            )
            TactileKey(
                label = if (inv) "eˣ" else "ln",
                onClick = { if (inv) onFunction("exp(") else onFunction("ln(") },
                modifier = Modifier.weight(1f),
                variant = KeyVariant.SCIENTIFIC,
                hapticsEnabled = haptics,
                fontSize = 13.sp,
                shape = RoundedCornerShape(14.dp),
                testTag = "sci_ln"
            )
            TactileKey(
                label = if (inv) "10ˣ" else "log",
                onClick = { if (inv) onConstant("10^") else onFunction("log(") },
                modifier = Modifier.weight(1f),
                variant = KeyVariant.SCIENTIFIC,
                hapticsEnabled = haptics,
                fontSize = 13.sp,
                shape = RoundedCornerShape(14.dp),
                testTag = "sci_log"
            )
            TactileKey(")", onCloseParen, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 15.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_close_paren")
        }

        // Roots, Powers & Constants Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TactileKey(
                label = if (inv) "∛" else "√",
                onClick = { onFunction(if (inv) "∛(" else "√(") },
                modifier = Modifier.weight(1f),
                variant = KeyVariant.SCIENTIFIC,
                hapticsEnabled = haptics,
                fontSize = 16.sp,
                shape = RoundedCornerShape(14.dp),
                testTag = "sci_sqrt"
            )
            TactileKey(
                label = if (inv) "x³" else "x²",
                onClick = { onPostfix(if (inv) "³" else "²") },
                modifier = Modifier.weight(1f),
                variant = KeyVariant.SCIENTIFIC,
                hapticsEnabled = haptics,
                fontSize = 14.sp,
                shape = RoundedCornerShape(14.dp),
                testTag = "sci_pow2"
            )
            TactileKey("xʸ", { onOperator("^") }, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 14.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_pow")
            TactileKey("n!", { onPostfix("!") }, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 14.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_fact")
            TactileKey("π", { onConstant("π") }, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 16.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_pi")
            TactileKey("e", { onConstant("e") }, Modifier.weight(1f), KeyVariant.SCIENTIFIC, haptics, fontSize = 15.sp, shape = RoundedCornerShape(14.dp), testTag = "sci_e")
        }
    }
}

@Composable
private fun StandardKeypad(
    state: CalculatorUiState,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onSmartParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onEquals: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = state.hapticsEnabled
    val spacing = 9.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("AC", onClear, Modifier.weight(1f).fillMaxHeight(), KeyVariant.CLEAR, haptics, fontSize = 20.sp, testTag = "key_ac")
            TactileKey("( )", onSmartParenthesis, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, haptics, fontSize = 20.sp, testTag = "key_paren")
            TactileKey("%", onPercent, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, haptics, fontSize = 22.sp, testTag = "key_percent")
            TactileKey("÷", { onOperator("÷") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.OPERATOR, haptics, fontSize = 26.sp, testTag = "key_div")
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("7", { onDigit("7") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_7")
            TactileKey("8", { onDigit("8") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_8")
            TactileKey("9", { onDigit("9") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_9")
            TactileKey("×", { onOperator("×") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.OPERATOR, haptics, fontSize = 26.sp, testTag = "key_mul")
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("4", { onDigit("4") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_4")
            TactileKey("5", { onDigit("5") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_5")
            TactileKey("6", { onDigit("6") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_6")
            TactileKey("−", { onOperator("−") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.OPERATOR, haptics, fontSize = 26.sp, testTag = "key_sub")
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("1", { onDigit("1") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_1")
            TactileKey("2", { onDigit("2") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_2")
            TactileKey("3", { onDigit("3") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_3")
            TactileKey("+", { onOperator("+") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.OPERATOR, haptics, fontSize = 26.sp, testTag = "key_add")
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("+/−", onToggleSign, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, haptics, fontSize = 19.sp, testTag = "key_sign")
            TactileKey("0", { onDigit("0") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 24.sp, testTag = "key_0")
            TactileKey(".", onDecimal, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, haptics, fontSize = 26.sp, testTag = "key_dot")
            TactileKey("=", onEquals, Modifier.weight(1f).fillMaxHeight(), KeyVariant.EQUALS, haptics, fontSize = 28.sp, testTag = "key_equals")
        }
    }
}

@Composable
private fun HistoryTapePanel(
    history: List<HistoryEntry>,
    onUseItem: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (history.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.history_tap_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (history.isNotEmpty()) {
                TextButton(
                    onClick = onClearHistory,
                    modifier = Modifier.testTag("history_clear_all")
                ) {
                    Text(
                        text = stringResource(R.string.history_clear_all),
                        color = MaterialTheme.colorScheme.error,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = ApexTheme.calcPalette.displayBorder)

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.history_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.history_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onUseItem(item.result) }
                            .testTag("history_item_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onDeleteItem(item.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete entry",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = item.expression,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    text = "= ${item.result}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 20.sp,
                                    color = ApexTheme.calcPalette.livePreviewAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
