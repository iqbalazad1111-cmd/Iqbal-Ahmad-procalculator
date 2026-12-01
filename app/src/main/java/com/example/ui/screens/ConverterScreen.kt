package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.ConversionUnit
import com.example.engine.UnitCategory
import com.example.engine.UnitConverterEngine
import com.example.ui.components.KeyVariant
import com.example.ui.components.TactileKey
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.ConverterUiState

@Composable
fun ConverterScreen(
    state: ConverterUiState,
    hapticsEnabled: Boolean,
    onSelectCategory: (UnitCategory) -> Unit,
    onSelectFromUnit: (ConversionUnit) -> Unit,
    onSelectToUnit: (ConversionUnit) -> Unit,
    onSwapUnits: () -> Unit,
    onKey: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onToggleSign: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.copied_to_clipboard)
    val units = UnitConverterEngine.unitsByCategory.getValue(state.category)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 720.dp

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ConverterHeaderAndCategories(
                        selectedCategory = state.category,
                        onSelectCategory = onSelectCategory
                    )
                    ConverterCards(
                        state = state,
                        units = units,
                        onSelectFromUnit = onSelectFromUnit,
                        onSelectToUnit = onSelectToUnit,
                        onSwapUnits = onSwapUnits,
                        onCopyOutput = {
                            clipboard.setText(AnnotatedString(state.outputText))
                            onShowMessage(copiedMessage)
                        }
                    )
                }

                ConverterKeypad(
                    isTemperature = state.category == UnitCategory.TEMPERATURE,
                    hapticsEnabled = hapticsEnabled,
                    onKey = onKey,
                    onBackspace = onBackspace,
                    onClear = onClear,
                    onToggleSign = onToggleSign,
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ConverterHeaderAndCategories(
                    selectedCategory = state.category,
                    onSelectCategory = onSelectCategory
                )

                ConverterCards(
                    state = state,
                    units = units,
                    onSelectFromUnit = onSelectFromUnit,
                    onSelectToUnit = onSelectToUnit,
                    onSwapUnits = onSwapUnits,
                    onCopyOutput = {
                        clipboard.setText(AnnotatedString(state.outputText))
                        onShowMessage(copiedMessage)
                    }
                )

                ConverterKeypad(
                    isTemperature = state.category == UnitCategory.TEMPERATURE,
                    hapticsEnabled = hapticsEnabled,
                    onKey = onKey,
                    onBackspace = onBackspace,
                    onClear = onClear,
                    onToggleSign = onToggleSign,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ConverterHeaderAndCategories(
    selectedCategory: UnitCategory,
    onSelectCategory: (UnitCategory) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.converter_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(UnitCategory.entries) { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(cat) },
                    label = {
                        Text(
                            text = cat.title,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = categoryIcon(cat),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("category_${cat.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun ConverterCards(
    state: ConverterUiState,
    units: List<ConversionUnit>,
    onSelectFromUnit: (ConversionUnit) -> Unit,
    onSelectToUnit: (ConversionUnit) -> Unit,
    onSwapUnits: () -> Unit,
    onCopyOutput: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            UnitValueCard(
                label = stringResource(R.string.converter_from),
                unit = state.fromUnit,
                valueText = state.inputText,
                units = units,
                isOutput = false,
                onSelectUnit = onSelectFromUnit,
                onCopy = null,
                testTag = "converter_from_card"
            )

            UnitValueCard(
                label = stringResource(R.string.converter_to),
                unit = state.toUnit,
                valueText = state.outputText,
                units = units,
                isOutput = true,
                onSelectUnit = onSelectToUnit,
                onCopy = onCopyOutput,
                testTag = "converter_to_card"
            )
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            tonalElevation = 6.dp,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.Center)
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onSwapUnits)
                .testTag("swap_units_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = stringResource(R.string.cd_swap_units),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun UnitValueCard(
    label: String,
    unit: ConversionUnit,
    valueText: String,
    units: List<ConversionUnit>,
    isOutput: Boolean,
    onSelectUnit: (ConversionUnit) -> Unit,
    onCopy: (() -> Unit)?,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }
    val palette = ApexTheme.calcPalette
    val scroll = rememberScrollState()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.displayBackground,
        border = BorderStroke(1.dp, palette.displayBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.subtleLabel,
                    letterSpacing = 1.sp
                )

                Box {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { expanded = true }
                            .testTag("${testTag}_unit_selector")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${unit.name} (${unit.symbol})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Select unit",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        units.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${option.name} (${option.symbol})",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                },
                                onClick = {
                                    expanded = false
                                    onSelectUnit(option)
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (onCopy != null) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_converted_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = palette.subtleLabel,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(8.dp))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scroll),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = "$valueText ${unit.symbol}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 26.sp,
                        color = if (isOutput) palette.livePreviewAccent else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ConverterKeypad(
    isTemperature: Boolean,
    hapticsEnabled: Boolean,
    onKey: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onToggleSign: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            TactileKey("7", { onKey("7") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_7")
            TactileKey("8", { onKey("8") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_8")
            TactileKey("9", { onKey("9") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_9")
            TactileKey("AC", onClear, Modifier.weight(1f).fillMaxHeight(), KeyVariant.CLEAR, hapticsEnabled, fontSize = 18.sp, testTag = "conv_ac")
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("4", { onKey("4") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_4")
            TactileKey("5", { onKey("5") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_5")
            TactileKey("6", { onKey("6") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_6")
            TactileKey(
                label = "DEL",
                onClick = onBackspace,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                variant = KeyVariant.OPERATOR,
                hapticsEnabled = hapticsEnabled,
                testTag = "conv_del",
                customContent = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("1", { onKey("1") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_1")
            TactileKey("2", { onKey("2") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_2")
            TactileKey("3", { onKey("3") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_3")
            TactileKey(
                label = "+/−",
                onClick = onToggleSign,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                variant = if (isTemperature) KeyVariant.FUNCTION else KeyVariant.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                fontSize = 18.sp,
                testTag = "conv_sign"
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            TactileKey("00", { onKey("0"); onKey("0") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, fontSize = 20.sp, testTag = "conv_00")
            TactileKey("0", { onKey("0") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMBER, hapticsEnabled, testTag = "conv_0")
            TactileKey(".", { onKey(".") }, Modifier.weight(2f).fillMaxHeight(), KeyVariant.FUNCTION, hapticsEnabled, fontSize = 24.sp, testTag = "conv_dot")
        }
    }
}

private fun categoryIcon(category: UnitCategory): ImageVector {
    return when (category) {
        UnitCategory.LENGTH -> Icons.Rounded.Straighten
        UnitCategory.WEIGHT -> Icons.Rounded.Scale
        UnitCategory.TEMPERATURE -> Icons.Rounded.Thermostat
        UnitCategory.AREA -> Icons.Rounded.SquareFoot
        UnitCategory.VOLUME -> Icons.Rounded.WaterDrop
        UnitCategory.SPEED -> Icons.Rounded.Speed
        UnitCategory.DATA -> Icons.Rounded.Storage
        UnitCategory.TIME -> Icons.Rounded.Schedule
    }
}
