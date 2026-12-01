package com.example

import com.example.engine.AngleUnit
import com.example.engine.EvalResult
import com.example.engine.MathEngine
import com.example.engine.MathErrorType
import com.example.engine.UnitCategory
import com.example.engine.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEngineTest {

    @Test
    fun exactDecimalArithmetic_avoidsFloatingPointDrift() {
        val result = MathEngine.evaluate("0.1 + 0.2")
        assertTrue(result is EvalResult.Success)
        assertEquals("0.3", (result as EvalResult.Success).formatted)
    }

    @Test
    fun operatorPrecedenceAndParentheses() {
        val result = MathEngine.evaluate("2 + 3 × 4 − (6 ÷ 2)")
        assertEquals("11", (result as EvalResult.Success).formatted)
    }

    @Test
    fun implicitMultiplicationAndConstants() {
        val res1 = MathEngine.evaluate("2(3 + 4)")
        assertEquals("14", (res1 as EvalResult.Success).formatted)

        val res2 = MathEngine.evaluate("2π", AngleUnit.RAD)
        assertEquals(2 * Math.PI, (res2 as EvalResult.Success).value, 1e-9)
    }

    @Test
    fun percentageContextAwareBehavior() {
        val addPct = MathEngine.evaluate("200 + 10%")
        assertEquals("220", (addPct as EvalResult.Success).formatted)

        val subPct = MathEngine.evaluate("200 − 15%")
        assertEquals("170", (subPct as EvalResult.Success).formatted)

        val standalonePct = MathEngine.evaluate("50%")
        assertEquals("0.5", (standalonePct as EvalResult.Success).formatted)
    }

    @Test
    fun scientificFunctionsInDegreesAndRadians() {
        val sin30 = MathEngine.evaluate("sin(30)", AngleUnit.DEG)
        assertEquals("0.5", (sin30 as EvalResult.Success).formatted)

        val cos60 = MathEngine.evaluate("cos(60", AngleUnit.DEG) // auto-close paren
        assertEquals("0.5", (cos60 as EvalResult.Success).formatted)

        val lnE = MathEngine.evaluate("ln(e)", AngleUnit.RAD)
        assertEquals("1", (lnE as EvalResult.Success).formatted)

        val fact = MathEngine.evaluate("5!")
        assertEquals("120", (fact as EvalResult.Success).formatted)
    }

    @Test
    fun errorHandling_divideByZeroAndDomain() {
        val divZero = MathEngine.evaluate("10 ÷ 0")
        assertEquals(EvalResult.Error(MathErrorType.DIVIDE_BY_ZERO), divZero)

        val sqrtNeg = MathEngine.evaluate("√(−4)")
        assertEquals(EvalResult.Error(MathErrorType.DOMAIN), sqrtNeg)
    }

    @Test
    fun unitConverter_temperatureAndLength() {
        val tempUnits = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.TEMPERATURE)
        val c = tempUnits.first { it.id == "c" }
        val f = tempUnits.first { it.id == "f" }
        assertEquals(212.0, UnitConverterEngine.convert(100.0, UnitCategory.TEMPERATURE, c, f), 1e-9)

        val lenUnits = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.LENGTH)
        val km = lenUnits.first { it.id == "km" }
        val m = lenUnits.first { it.id == "m" }
        assertEquals(5000.0, UnitConverterEngine.convert(5.0, UnitCategory.LENGTH, km, m), 1e-9)
    }
}
