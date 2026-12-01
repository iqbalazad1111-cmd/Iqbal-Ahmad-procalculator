package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleUnit {
    DEG,
    RAD
}

enum class MathErrorType {
    DIVIDE_BY_ZERO,
    DOMAIN,
    SYNTAX,
    OVERFLOW
}

sealed interface EvalResult {
    data class Success(val formatted: String, val value: Double) : EvalResult
    data class Error(val type: MathErrorType) : EvalResult
    data object Empty : EvalResult
}

/**
 * Precision expression parser and evaluator supporting:
 * - Exact BigDecimal decimal arithmetic (+, -, *, /) when purely algebraic without transcendental overflow
 * - Full scientific functions: sin, cos, tan, asin, acos, atan, ln, log, sqrt, cbrt, abs, exp
 * - Postfix operators: % (context-aware percentage), ! (factorial), ² / ³
 * - Constants: π, e
 * - Implicit multiplication: 2π, 3(4+5), (2)(3), 2sin(30)
 * - Auto-closing unclosed parentheses for live preview
 */
object MathEngine {

    private val DECIMAL_MC = MathContext(16, RoundingMode.HALF_UP)

    private sealed interface Token {
        data class Number(val raw: String, val bd: BigDecimal) : Token
        data class Operator(val symbol: Char) : Token // +, -, *, /, ^
        data class Function(val name: String) : Token
        data object LeftParen : Token
        data object RightParen : Token
        data object Percent : Token
        data object Factorial : Token
    }

    fun evaluate(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): EvalResult {
        val cleaned = expression.trim()
        if (cleaned.isEmpty()) return EvalResult.Empty

        val normalized = normalizeExpression(cleaned)
        if (normalized.isEmpty()) return EvalResult.Empty

        val tokens = try {
            tokenize(normalized)
        } catch (_: SyntaxException) {
            return EvalResult.Error(MathErrorType.SYNTAX)
        }

        if (tokens.isEmpty()) return EvalResult.Empty

        // Auto-balance open parentheses for seamless live evaluation
        val balanced = autoCloseParentheses(tokens)
        val withImplicitMul = insertImplicitMultiplication(balanced)

        // Try exact BigDecimal evaluation first if expression uses only +, -, *, /, %, (), numbers
        if (canUseExactBigDecimal(withImplicitMul)) {
            return try {
                val bd = Parser(withImplicitMul, angleUnit).parseBigDecimal()
                val dbl = bd.toDouble()
                if (dbl.isInfinite() || dbl.isNaN()) {
                    EvalResult.Error(MathErrorType.OVERFLOW)
                } else {
                    EvalResult.Success(formatBigDecimal(bd), dbl)
                }
            } catch (_: DivideByZeroException) {
                EvalResult.Error(MathErrorType.DIVIDE_BY_ZERO)
            } catch (_: DomainException) {
                EvalResult.Error(MathErrorType.DOMAIN)
            } catch (_: SyntaxException) {
                EvalResult.Error(MathErrorType.SYNTAX)
            } catch (_: ArithmeticException) {
                EvalResult.Error(MathErrorType.OVERFLOW)
            }
        }

        return try {
            val result = Parser(withImplicitMul, angleUnit).parseDouble()
            if (result.isNaN()) {
                EvalResult.Error(MathErrorType.DOMAIN)
            } else if (result.isInfinite()) {
                EvalResult.Error(MathErrorType.OVERFLOW)
            } else {
                EvalResult.Success(formatDouble(result), result)
            }
        } catch (_: DivideByZeroException) {
            EvalResult.Error(MathErrorType.DIVIDE_BY_ZERO)
        } catch (_: DomainException) {
            EvalResult.Error(MathErrorType.DOMAIN)
        } catch (_: SyntaxException) {
            EvalResult.Error(MathErrorType.SYNTAX)
        }
    }

    private fun normalizeExpression(input: String): String {
        return input
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .replace(",", "")
            .replace(" ", "")
    }

    private fun tokenize(expr: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val n = expr.length
        while (i < n) {
            val ch = expr[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < n && (expr[i].isDigit() || expr[i] == '.')) {
                        if (expr[i] == '.') dotCount++
                        if (dotCount > 1) throw SyntaxException()
                        i++
                    }
                    // Support scientific E notation like 1.5E-4 or 2e10
                    if (i < n && (expr[i] == 'E' || expr[i] == 'e') &&
                        (i + 1 < n && (expr[i + 1].isDigit() || expr[i + 1] == '+' || expr[i + 1] == '-'))
                    ) {
                        val nextAfterE = if (expr[i + 1] == '+' || expr[i + 1] == '-') i + 2 else i + 1
                        if (nextAfterE < n && expr[nextAfterE].isDigit()) {
                            i = nextAfterE
                            while (i < n && expr[i].isDigit()) i++
                        }
                    }
                    val numStr = expr.substring(start, i)
                    if (numStr == ".") throw SyntaxException()
                    val normalizedNum = if (numStr.startsWith(".")) "0$numStr" else numStr
                    val bd = normalizedNum.toBigDecimalOrNull() ?: throw SyntaxException()
                    tokens.add(Token.Number(normalizedNum, bd))
                }
                ch == 'π' -> {
                    tokens.add(Token.Number("π", BigDecimal(PI, DECIMAL_MC)))
                    i++
                }
                ch == 'e' -> {
                    // Distinguish constant 'e' vs function "exp"
                    if (expr.startsWith("exp", i)) {
                        tokens.add(Token.Function("exp"))
                        i += 3
                    } else {
                        tokens.add(Token.Number("e", BigDecimal(Math.E, DECIMAL_MC)))
                        i++
                    }
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < n && expr[i].isLetter()) i++
                    val word = expr.substring(start, i).lowercase()
                    when (word) {
                        "sin", "cos", "tan", "asin", "acos", "atan",
                        "ln", "log", "sqrt", "cbrt", "abs", "exp" -> {
                            tokens.add(Token.Function(word))
                        }
                        "pi" -> tokens.add(Token.Number("π", BigDecimal(PI, DECIMAL_MC)))
                        else -> throw SyntaxException()
                    }
                }
                ch == '(' -> {
                    tokens.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }
                ch == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                ch == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }
                ch in charArrayOf('+', '-', '*', '/', '^') -> {
                    tokens.add(Token.Operator(ch))
                    i++
                }
                else -> throw SyntaxException()
            }
        }
        return tokens
    }

    private fun autoCloseParentheses(tokens: List<Token>): List<Token> {
        var openCount = 0
        for (token in tokens) {
            if (token is Token.LeftParen) openCount++
            else if (token is Token.RightParen) openCount--
            if (openCount < 0) throw SyntaxException()
        }
        if (openCount == 0) return tokens
        val result = tokens.toMutableList()
        repeat(openCount) { result.add(Token.RightParen) }
        return result
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.isEmpty()) return tokens
        val result = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val current = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.RightParen ||
                    prev is Token.Percent ||
                    prev is Token.Factorial
                val currStartsValue = current is Token.LeftParen ||
                    current is Token.Function ||
                    (current is Token.Number && (prev is Token.RightParen || prev is Token.Percent || prev is Token.Factorial || (prev is Token.Number && (prev.raw == "π" || prev.raw == "e" || current.raw == "π" || current.raw == "e"))))
                if (prevEndsValue && currStartsValue) {
                    result.add(Token.Operator('*'))
                }
            }
            result.add(current)
        }
        return result
    }

    private fun canUseExactBigDecimal(tokens: List<Token>): Boolean {
        return tokens.all { token ->
            when (token) {
                is Token.Number -> token.raw != "π" && token.raw != "e"
                is Token.Operator -> token.symbol != '^'
                Token.LeftParen, Token.RightParen, Token.Percent -> true
                else -> false
            }
        }
    }

    private class DivideByZeroException : RuntimeException()
    private class DomainException : RuntimeException()
    private class SyntaxException : RuntimeException()

    private class Parser(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit
    ) {
        private var pos = 0

        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        // --- Exact BigDecimal recursive descent ---
        fun parseBigDecimal(): BigDecimal {
            val value = parseBdAddSub()
            if (pos != tokens.size) throw SyntaxException()
            return value
        }

        private fun parseBdAddSub(): BigDecimal {
            var left = parseBdMulDiv()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '+' || op == '-') {
                    consume()
                    // Check if RHS is a simple percentage term like 100 + 10% -> 100 + (100 * 0.10)
                    val isSimplePercent = isNextSinglePercentTerm()
                    val right = parseBdMulDiv()
                    left = if (isSimplePercent) {
                        val delta = left.multiply(right, DECIMAL_MC)
                        if (op == '+') left.add(delta, DECIMAL_MC) else left.subtract(delta, DECIMAL_MC)
                    } else {
                        if (op == '+') left.add(right, DECIMAL_MC) else left.subtract(right, DECIMAL_MC)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun isNextSinglePercentTerm(): Boolean {
            // Look ahead: optional unary +/- followed by Number followed by Percent, and NOT followed by *, /, ^
            var idx = pos
            if (tokens.getOrNull(idx) is Token.Operator) {
                val sym = (tokens[idx] as Token.Operator).symbol
                if (sym == '+' || sym == '-') idx++ else return false
            }
            if (tokens.getOrNull(idx) !is Token.Number) return false
            idx++
            if (tokens.getOrNull(idx) !is Token.Percent) return false
            idx++
            val after = tokens.getOrNull(idx)
            return after == null || (after is Token.Operator && (after.symbol == '+' || after.symbol == '-')) || after is Token.RightParen
        }

        private fun parseBdMulDiv(): BigDecimal {
            var left = parseBdUnary()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parseBdUnary()
                    left = if (op == '*') {
                        left.multiply(right, DECIMAL_MC)
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) throw DivideByZeroException()
                        left.divide(right, DECIMAL_MC)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseBdUnary(): BigDecimal {
            val tok = peek()
            if (tok is Token.Operator && (tok.symbol == '+' || tok.symbol == '-')) {
                consume()
                val v = parseBdUnary()
                return if (tok.symbol == '-') v.negate() else v
            }
            return parseBdPostfix()
        }

        private fun parseBdPostfix(): BigDecimal {
            var value = parseBdPrimary()
            while (peek() is Token.Percent) {
                consume()
                value = value.divide(BigDecimal(100), DECIMAL_MC)
            }
            return value
        }

        private fun parseBdPrimary(): BigDecimal {
            return when (val tok = peek()) {
                is Token.Number -> {
                    consume()
                    tok.bd
                }
                is Token.LeftParen -> {
                    consume()
                    val inner = parseBdAddSub()
                    if (peek() !is Token.RightParen) throw SyntaxException()
                    consume()
                    inner
                }
                else -> throw SyntaxException()
            }
        }

        // --- Double scientific recursive descent ---
        fun parseDouble(): Double {
            val value = parseAddSub()
            if (pos != tokens.size) throw SyntaxException()
            return value
        }

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '+' || op == '-') {
                    consume()
                    val isSimplePercent = isNextSinglePercentTerm()
                    val right = parseMulDiv()
                    left = if (isSimplePercent) {
                        val delta = left * right
                        if (op == '+') left + delta else left - delta
                    } else {
                        if (op == '+') left + right else left - right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseMulDiv(): Double {
            var left = parseUnary()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parseUnary()
                    left = if (op == '*') {
                        left * right
                    } else {
                        if (right == 0.0) throw DivideByZeroException()
                        left / right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val tok = peek()
            if (tok is Token.Operator && (tok.symbol == '+' || tok.symbol == '-')) {
                consume()
                val v = parseUnary()
                return if (tok.symbol == '-') -v else v
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val tok = peek()
            if (tok is Token.Operator && tok.symbol == '^') {
                consume()
                // Right-associative power, allowing unary minus in exponent (e.g. 2^-3)
                val exponent = parseUnary()
                val res = base.pow(exponent)
                if (res.isNaN()) throw DomainException()
                return res
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    is Token.Factorial -> {
                        consume()
                        value = factorial(value)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            return when (val tok = peek()) {
                is Token.Number -> {
                    consume()
                    tok.bd.toDouble()
                }
                is Token.LeftParen -> {
                    consume()
                    val inner = parseAddSub()
                    if (peek() !is Token.RightParen) throw SyntaxException()
                    consume()
                    inner
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() is Token.LeftParen) {
                        consume()
                        val inner = parseAddSub()
                        if (peek() !is Token.RightParen) throw SyntaxException()
                        consume()
                        inner
                    } else {
                        parseUnary()
                    }
                    applyFunction(tok.name, arg)
                }
                else -> throw SyntaxException()
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> cleanTrig(sin(toRadiansIfDeg(arg)))
                "cos" -> cleanTrig(cos(toRadiansIfDeg(arg)))
                "tan" -> {
                    if (angleUnit == AngleUnit.DEG) {
                        val mod = ((arg % 180.0) + 180.0) % 180.0
                        if (abs(mod - 90.0) < 1e-12) throw DomainException()
                    } else {
                        val halfPi = PI / 2.0
                        val k = kotlin.math.round((arg - halfPi) / PI)
                        if (abs(arg - (halfPi + k * PI)) < 1e-12) throw DomainException()
                    }
                    cleanTrig(tan(toRadiansIfDeg(arg)))
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    fromRadiansIfDeg(asin(arg))
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    fromRadiansIfDeg(acos(arg))
                }
                "atan" -> fromRadiansIfDeg(atan(arg))
                "ln" -> {
                    if (arg <= 0.0) throw DomainException()
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw DomainException()
                    log10(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw DomainException()
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                else -> throw SyntaxException()
            }
        }

        private fun toRadiansIfDeg(value: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toRadians(value) else value

        private fun fromRadiansIfDeg(value: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toDegrees(value) else value

        private fun cleanTrig(value: Double): Double {
            return if (abs(value) < 1e-12) 0.0 else value
        }

        private fun factorial(n: Double): Double {
            if (n < 0.0 || n != kotlin.math.floor(n) || n > 170.0) throw DomainException()
            var acc = 1.0
            for (i in 2..n.toInt()) {
                acc *= i
            }
            return acc
        }
    }

    fun formatBigDecimal(bd: BigDecimal): String {
        val normalized = if (bd.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            bd.stripTrailingZeros()
        }
        val absVal = normalized.abs()
        if (absVal > BigDecimal.ZERO && (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-8"))) {
            return formatDouble(normalized.toDouble())
        }
        val plain = normalized.toPlainString()
        return addThousandsGrouping(plain)
    }

    fun formatDouble(value: Double): String {
        if (value == 0.0) return "0"
        val absVal = abs(value)
        if (absVal >= 1e12 || absVal < 1e-8) {
            val formatted = String.format(java.util.Locale.US, "%.8E", value)
            val parts = formatted.split("E")
            val mantissa = parts[0].trimEnd('0').trimEnd('.')
            val exp = parts[1].toInt()
            return "${mantissa}E$exp"
        }
        val bd = BigDecimal.valueOf(value)
            .round(MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        val finalBd = if (bd.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else bd
        return addThousandsGrouping(finalBd.toPlainString())
    }

    private fun addThousandsGrouping(plain: String): String {
        val negative = plain.startsWith("-")
        val unsigned = if (negative) plain.substring(1) else plain
        val dotIndex = unsigned.indexOf('.')
        val intPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
        val fracPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""

        val groupedInt = buildString {
            for (i in intPart.indices) {
                if (i > 0 && (intPart.length - i) % 3 == 0) append(',')
                append(intPart[i])
            }
        }
        return (if (negative) "-" else "") + groupedInt + fracPart
    }
}
