package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorPreferencesRepository
import com.example.data.HistoryEntry
import com.example.engine.AngleUnit
import com.example.engine.ConversionUnit
import com.example.engine.EvalResult
import com.example.engine.MathEngine
import com.example.engine.MathErrorType
import com.example.engine.UnitCategory
import com.example.engine.UnitConverterEngine
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "",
    val errorType: MathErrorType? = null,
    val justEvaluated: Boolean = false,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val isScientificExpanded: Boolean = false,
    val isSecondFunctionActive: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val hapticsEnabled: Boolean = true,
    val memoryValue: String = "0",
    val hasMemory: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val isHistorySheetOpen: Boolean = false
)

data class ConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val fromUnit: ConversionUnit = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.LENGTH)[3], // km
    val toUnit: ConversionUnit = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.LENGTH)[2], // m
    val inputText: String = "1",
    val outputText: String = "1,000"
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CalculatorPreferencesRepository(application.applicationContext)

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    private val _converterState = MutableStateFlow(ConverterUiState())
    val converterState: StateFlow<ConverterUiState> = _converterState.asStateFlow()

    private val binaryOperators = setOf('+', '−', '×', '÷', '^')

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { stored ->
                _calcState.update { state ->
                    val memNumeric = stored.memoryValue.toDoubleOrNull() ?: 0.0
                    val updated = state.copy(
                        themeMode = stored.themeMode,
                        angleUnit = stored.angleUnit,
                        hapticsEnabled = stored.hapticsEnabled,
                        isScientificExpanded = stored.scientificExpanded,
                        memoryValue = stored.memoryValue,
                        hasMemory = memNumeric != 0.0,
                        history = stored.history
                    )
                    recomputeLivePreview(updated)
                }
            }
        }
    }

    fun onDigit(digit: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            // Prevent multiple leading zeros like 00
            val next = if (base == "0" && digit == "0") {
                "0"
            } else if (base == "0" && digit != ".") {
                digit
            } else {
                base + digit
            }
            recomputeLivePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onDecimal() {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            // Check current number segment already has a decimal point
            val lastSegment = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastSegment.contains('.')) return@update state
            val prefix = if (base.isEmpty() || base.last() in binaryOperators || base.last() == '(') "0." else "."
            recomputeLivePreview(state.copy(expression = base + prefix, justEvaluated = false, errorType = null))
        }
    }

    fun onOperator(op: String) {
        _calcState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                return@update if (op == "−") {
                    recomputeLivePreview(state.copy(expression = "−", justEvaluated = false, errorType = null))
                } else {
                    state
                }
            }

            val lastChar = current.last()
            val nextExpr = when {
                lastChar in binaryOperators -> {
                    // Allow negative exponent or unary minus after ×, ÷, ^, (
                    if (op == "−" && (lastChar == '×' || lastChar == '÷' || lastChar == '^')) {
                        current + op
                    } else if (current.length == 1 && lastChar == '−') {
                        current
                    } else {
                        // Replace trailing binary operator
                        val trimmed = current.dropLast(1)
                        if (trimmed.isNotEmpty() && trimmed.last() in binaryOperators) {
                            trimmed.dropLast(1) + op
                        } else {
                            trimmed + op
                        }
                    }
                }
                lastChar == '(' -> {
                    if (op == "−") current + op else current
                }
                else -> current + op
            }
            recomputeLivePreview(state.copy(expression = nextExpr, justEvaluated = false, errorType = null))
        }
    }

    fun onSmartParenthesis() {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()
            val canClose = openCount > closeCount && last != null &&
                (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%' || last == '!' || last == '²' || last == '³')
            val next = base + if (canClose) ")" else "("
            recomputeLivePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onOpenParen() {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recomputeLivePreview(state.copy(expression = "$base(", justEvaluated = false, errorType = null))
        }
    }

    fun onCloseParen() {
        _calcState.update { state ->
            val base = state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            if (openCount <= closeCount) return@update state
            val last = base.lastOrNull() ?: return@update state
            if (last in binaryOperators || last == '(') return@update state
            recomputeLivePreview(state.copy(expression = "$base)", justEvaluated = false, errorType = null))
        }
    }

    fun onPercent() {
        _calcState.update { state ->
            val base = state.expression
            val last = base.lastOrNull() ?: return@update state
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
                recomputeLivePreview(state.copy(expression = "$base%", justEvaluated = false, errorType = null))
            } else {
                state
            }
        }
    }

    fun onToggleSign() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update recomputeLivePreview(state.copy(expression = "−", justEvaluated = false))
            }
            if (expr == "−") {
                return@update recomputeLivePreview(state.copy(expression = "", justEvaluated = false))
            }
            // Toggle leading sign or wrap last number in (−x)
            val toggled = if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' || it == ',' }) {
                expr.drop(1)
            } else if (expr.all { it.isDigit() || it == '.' || it == ',' }) {
                "−$expr"
            } else if (expr.endsWith(")")) {
                val idx = expr.lastIndexOf("(−")
                if (idx >= 0) {
                    val inner = expr.substring(idx + 2, expr.length - 1)
                    if (inner.none { it in binaryOperators }) {
                        expr.substring(0, idx) + inner
                    } else {
                        "−($expr)"
                    }
                } else {
                    "−($expr)"
                }
            } else {
                val tailDigits = expr.takeLastWhile { it.isDigit() || it == '.' }
                if (tailDigits.isNotEmpty()) {
                    val prefix = expr.dropLast(tailDigits.length)
                    "$prefix(−$tailDigits)"
                } else {
                    "$expr(−"
                }
            }
            recomputeLivePreview(state.copy(expression = toggled, justEvaluated = false, errorType = null))
        }
    }

    fun onFunction(funcPrefix: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated) {
                val cleanResult = state.expression
                if (cleanResult.isNotEmpty()) "$funcPrefix$cleanResult)" else funcPrefix
            } else {
                state.expression + funcPrefix
            }
            recomputeLivePreview(state.copy(expression = base, justEvaluated = false, errorType = null))
        }
    }

    fun onConstant(symbol: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recomputeLivePreview(state.copy(expression = base + symbol, justEvaluated = false, errorType = null))
        }
    }

    fun onPostfix(symbol: String) {
        _calcState.update { state ->
            val expr = state.expression
            val last = expr.lastOrNull() ?: return@update state
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
                recomputeLivePreview(state.copy(expression = expr + symbol, justEvaluated = false, errorType = null))
            } else {
                state
            }
        }
    }

    fun onBackspace() {
        _calcState.update { state ->
            if (state.expression.isEmpty()) return@update state
            if (state.justEvaluated) {
                return@update recomputeLivePreview(state.copy(expression = "", livePreview = "", justEvaluated = false, errorType = null))
            }
            val expr = state.expression
            val multiTokens = listOf(
                "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
                "sin(", "cos(", "tan(",
                "log(", "ln(", "√(", "∛(", "exp(", "abs("
            )
            val matchedToken = multiTokens.firstOrNull { expr.endsWith(it) }
            val next = if (matchedToken != null) {
                expr.dropLast(matchedToken.length)
            } else {
                expr.dropLast(1)
            }
            recomputeLivePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onClear() {
        _calcState.update { state ->
            state.copy(
                expression = "",
                livePreview = "",
                errorType = null,
                justEvaluated = false
            )
        }
    }

    fun onEquals() {
        val current = _calcState.value
        if (current.expression.isBlank()) return
        when (val result = MathEngine.evaluate(current.expression, current.angleUnit)) {
            is EvalResult.Success -> {
                val entry = HistoryEntry(
                    id = System.currentTimeMillis(),
                    expression = current.expression,
                    result = result.formatted,
                    timestampMillis = System.currentTimeMillis()
                )
                val updatedHistory = (listOf(entry) + current.history).take(60)
                _calcState.update {
                    it.copy(
                        expression = result.formatted,
                        livePreview = "",
                        errorType = null,
                        justEvaluated = true,
                        history = updatedHistory
                    )
                }
                viewModelScope.launch {
                    repository.saveHistory(updatedHistory)
                }
            }
            is EvalResult.Error -> {
                _calcState.update {
                    it.copy(
                        errorType = result.type,
                        livePreview = ""
                    )
                }
            }
            EvalResult.Empty -> Unit
        }
    }

    fun onToggleScientific() {
        val next = !_calcState.value.isScientificExpanded
        _calcState.update { it.copy(isScientificExpanded = next) }
        viewModelScope.launch { repository.setScientificExpanded(next) }
    }

    fun onToggleSecondFunction() {
        _calcState.update { it.copy(isSecondFunctionActive = !it.isSecondFunctionActive) }
    }

    fun onToggleAngleUnit() {
        val next = if (_calcState.value.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
        _calcState.update { recomputeLivePreview(it.copy(angleUnit = next)) }
        viewModelScope.launch { repository.setAngleUnit(next) }
    }

    fun onMemoryClear() {
        _calcState.update { it.copy(memoryValue = "0", hasMemory = false) }
        viewModelScope.launch { repository.setMemoryValue("0") }
    }

    fun onMemoryRecall() {
        val mem = _calcState.value.memoryValue
        val formatted = mem.toBigDecimalOrNull()?.let { MathEngine.formatBigDecimal(it) } ?: mem
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recomputeLivePreview(state.copy(expression = base + formatted, justEvaluated = false, errorType = null))
        }
    }

    fun onMemoryAdd() {
        updateMemory(add = true)
    }

    fun onMemorySubtract() {
        updateMemory(add = false)
    }

    private fun updateMemory(add: Boolean) {
        val state = _calcState.value
        val eval = MathEngine.evaluate(state.expression, state.angleUnit)
        val delta = when (eval) {
            is EvalResult.Success -> eval.value
            else -> return
        }
        val currentMem = state.memoryValue.toDoubleOrNull() ?: 0.0
        val nextMem = if (add) currentMem + delta else currentMem - delta
        val cleanStr = BigDecimal.valueOf(nextMem).stripTrailingZeros().toPlainString()
        _calcState.update { it.copy(memoryValue = cleanStr, hasMemory = nextMem != 0.0) }
        viewModelScope.launch { repository.setMemoryValue(cleanStr) }
    }

    fun setHistorySheetOpen(open: Boolean) {
        _calcState.update { it.copy(isHistorySheetOpen = open) }
    }

    fun onUseHistoryItem(text: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = if (base.isEmpty()) text else base + text
            recomputeLivePreview(
                state.copy(
                    expression = next,
                    justEvaluated = false,
                    errorType = null,
                    isHistorySheetOpen = false
                )
            )
        }
    }

    fun onDeleteHistoryItem(id: Long) {
        val updated = _calcState.value.history.filterNot { it.id == id }
        _calcState.update { it.copy(history = updated) }
        viewModelScope.launch { repository.saveHistory(updated) }
    }

    fun onClearHistory() {
        _calcState.update { it.copy(history = emptyList()) }
        viewModelScope.launch { repository.saveHistory(emptyList()) }
    }

    fun onCycleThemeMode() {
        val next = when (_calcState.value.themeMode) {
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
        onSetThemeMode(next)
    }

    fun onSetThemeMode(mode: ThemeMode) {
        _calcState.update { it.copy(themeMode = mode) }
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun onSetHapticsEnabled(enabled: Boolean) {
        _calcState.update { it.copy(hapticsEnabled = enabled) }
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    private fun recomputeLivePreview(state: CalculatorUiState): CalculatorUiState {
        if (state.expression.isBlank() || state.justEvaluated) {
            return state.copy(livePreview = "")
        }
        val eval = MathEngine.evaluate(state.expression, state.angleUnit)
        return when (eval) {
            is EvalResult.Success -> {
                val rawNorm = state.expression.replace(",", "")
                val resNorm = eval.formatted.replace(",", "")
                // Don't show redundant "= 5" when user only typed "5"
                if (rawNorm == resNorm) state.copy(livePreview = "")
                else state.copy(livePreview = eval.formatted)
            }
            else -> state.copy(livePreview = "")
        }
    }

    // --- Converter Actions ---
    fun onSelectCategory(category: UnitCategory) {
        val units = UnitConverterEngine.unitsByCategory.getValue(category)
        val from = units.first()
        val to = units.getOrElse(1) { units.first() }
        val input = if (_converterState.value.inputText == "−") "0" else _converterState.value.inputText
        _converterState.update {
            recomputeConverter(it.copy(category = category, fromUnit = from, toUnit = to, inputText = input))
        }
    }

    fun onSelectFromUnit(unit: ConversionUnit) {
        _converterState.update { recomputeConverter(it.copy(fromUnit = unit)) }
    }

    fun onSelectToUnit(unit: ConversionUnit) {
        _converterState.update { recomputeConverter(it.copy(toUnit = unit)) }
    }

    fun onSwapUnits() {
        _converterState.update {
            recomputeConverter(it.copy(fromUnit = it.toUnit, toUnit = it.fromUnit))
        }
    }

    fun onConverterKey(key: String) {
        _converterState.update { state ->
            val current = state.inputText
            val next = when {
                key == "." && current.contains('.') -> current
                key == "." && (current.isEmpty() || current == "−") -> "${current}0."
                current == "0" && key != "." -> key
                current == "−0" && key != "." -> "−$key"
                current.length >= 15 -> current
                else -> current + key
            }
            recomputeConverter(state.copy(inputText = next))
        }
    }

    fun onConverterBackspace() {
        _converterState.update { state ->
            val dropped = state.inputText.dropLast(1)
            val next = if (dropped.isEmpty() || dropped == "−") "0" else dropped
            recomputeConverter(state.copy(inputText = next))
        }
    }

    fun onConverterClear() {
        _converterState.update { recomputeConverter(it.copy(inputText = "0")) }
    }

    fun onConverterToggleSign() {
        _converterState.update { state ->
            if (state.category != UnitCategory.TEMPERATURE) return@update state
            val next = if (state.inputText.startsWith("−")) {
                state.inputText.drop(1)
            } else if (state.inputText == "0") {
                state.inputText
            } else {
                "−${state.inputText}"
            }
            recomputeConverter(state.copy(inputText = next))
        }
    }

    private fun recomputeConverter(state: ConverterUiState): ConverterUiState {
        val clean = state.inputText.replace("−", "-")
        val numeric = clean.toDoubleOrNull() ?: 0.0
        val converted = UnitConverterEngine.convert(numeric, state.category, state.fromUnit, state.toUnit)
        return state.copy(outputText = UnitConverterEngine.formatConverted(converted))
    }
}
