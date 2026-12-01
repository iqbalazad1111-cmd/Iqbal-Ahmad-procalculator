package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ConverterScreen
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.launch

enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CALCULATOR(
        labelRes = R.string.nav_calculator,
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_calculator"
    ),
    CONVERTER(
        labelRes = R.string.nav_converter,
        selectedIcon = Icons.Rounded.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz,
        testTag = "nav_converter"
    ),
    ABOUT(
        labelRes = R.string.nav_about,
        selectedIcon = Icons.Rounded.Info,
        unselectedIcon = Icons.Outlined.Info,
        testTag = "nav_about"
    )
}

@Composable
fun MainScreen(viewModel: CalculatorViewModel) {
    val calcState by viewModel.calcState.collectAsStateWithLifecycle()
    val converterState by viewModel.converterState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.CALCULATOR) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = currentTab != AppTab.CALCULATOR) {
        currentTab = AppTab.CALCULATOR
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.CALCULATOR -> CalculatorScreen(
                                state = calcState,
                                onDigit = viewModel::onDigit,
                                onDecimal = viewModel::onDecimal,
                                onOperator = viewModel::onOperator,
                                onSmartParenthesis = viewModel::onSmartParenthesis,
                                onOpenParen = viewModel::onOpenParen,
                                onCloseParen = viewModel::onCloseParen,
                                onPercent = viewModel::onPercent,
                                onToggleSign = viewModel::onToggleSign,
                                onFunction = viewModel::onFunction,
                                onConstant = viewModel::onConstant,
                                onPostfix = viewModel::onPostfix,
                                onEquals = viewModel::onEquals,
                                onClear = viewModel::onClear,
                                onBackspace = viewModel::onBackspace,
                                onToggleScientific = viewModel::onToggleScientific,
                                onToggleSecondFunction = viewModel::onToggleSecondFunction,
                                onToggleAngleUnit = viewModel::onToggleAngleUnit,
                                onMemoryClear = viewModel::onMemoryClear,
                                onMemoryRecall = viewModel::onMemoryRecall,
                                onMemoryAdd = viewModel::onMemoryAdd,
                                onMemorySubtract = viewModel::onMemorySubtract,
                                onOpenHistory = { viewModel.setHistorySheetOpen(true) },
                                onCloseHistory = { viewModel.setHistorySheetOpen(false) },
                                onUseHistoryItem = viewModel::onUseHistoryItem,
                                onDeleteHistoryItem = viewModel::onDeleteHistoryItem,
                                onClearHistory = viewModel::onClearHistory,
                                onCycleThemeMode = viewModel::onCycleThemeMode,
                                onShowMessage = showMessage
                            )
                            AppTab.CONVERTER -> ConverterScreen(
                                state = converterState,
                                hapticsEnabled = calcState.hapticsEnabled,
                                onSelectCategory = viewModel::onSelectCategory,
                                onSelectFromUnit = viewModel::onSelectFromUnit,
                                onSelectToUnit = viewModel::onSelectToUnit,
                                onSwapUnits = viewModel::onSwapUnits,
                                onKey = viewModel::onConverterKey,
                                onBackspace = viewModel::onConverterBackspace,
                                onClear = viewModel::onConverterClear,
                                onToggleSign = viewModel::onConverterToggleSign,
                                onShowMessage = showMessage
                            )
                            AppTab.ABOUT -> AboutScreen(
                                themeMode = calcState.themeMode,
                                hapticsEnabled = calcState.hapticsEnabled,
                                onSetThemeMode = viewModel::onSetThemeMode,
                                onSetHapticsEnabled = viewModel::onSetHapticsEnabled,
                                onShowMessage = showMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
