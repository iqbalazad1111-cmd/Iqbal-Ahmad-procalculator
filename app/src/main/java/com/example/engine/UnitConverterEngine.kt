package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class UnitCategory(val title: String) {
    LENGTH("Length"),
    WEIGHT("Weight"),
    TEMPERATURE("Temp"),
    AREA("Area"),
    VOLUME("Volume"),
    SPEED("Speed"),
    DATA("Data"),
    TIME("Time")
}

data class ConversionUnit(
    val id: String,
    val name: String,
    val symbol: String,
    val toBaseFactor: Double = 1.0
)

object UnitConverterEngine {

    private val MC = MathContext(12, RoundingMode.HALF_UP)

    val unitsByCategory: Map<UnitCategory, List<ConversionUnit>> = mapOf(
        UnitCategory.LENGTH to listOf(
            ConversionUnit("mm", "Millimeter", "mm", 0.001),
            ConversionUnit("cm", "Centimeter", "cm", 0.01),
            ConversionUnit("m", "Meter", "m", 1.0),
            ConversionUnit("km", "Kilometer", "km", 1000.0),
            ConversionUnit("in", "Inch", "in", 0.0254),
            ConversionUnit("ft", "Foot", "ft", 0.3048),
            ConversionUnit("yd", "Yard", "yd", 0.9144),
            ConversionUnit("mi", "Mile", "mi", 1609.344),
            ConversionUnit("nmi", "Nautical Mile", "nmi", 1852.0)
        ),
        UnitCategory.WEIGHT to listOf(
            ConversionUnit("mg", "Milligram", "mg", 0.000001),
            ConversionUnit("g", "Gram", "g", 0.001),
            ConversionUnit("kg", "Kilogram", "kg", 1.0),
            ConversionUnit("t", "Metric Ton", "t", 1000.0),
            ConversionUnit("oz", "Ounce", "oz", 0.028349523125),
            ConversionUnit("lb", "Pound", "lb", 0.45359237),
            ConversionUnit("st", "Stone", "st", 6.35029318)
        ),
        UnitCategory.TEMPERATURE to listOf(
            ConversionUnit("c", "Celsius", "°C"),
            ConversionUnit("f", "Fahrenheit", "°F"),
            ConversionUnit("k", "Kelvin", "K")
        ),
        UnitCategory.AREA to listOf(
            ConversionUnit("mm2", "Sq Millimeter", "mm²", 1e-6),
            ConversionUnit("cm2", "Sq Centimeter", "cm²", 1e-4),
            ConversionUnit("m2", "Sq Meter", "m²", 1.0),
            ConversionUnit("ha", "Hectare", "ha", 10000.0),
            ConversionUnit("km2", "Sq Kilometer", "km²", 1e6),
            ConversionUnit("in2", "Sq Inch", "in²", 0.00064516),
            ConversionUnit("ft2", "Sq Foot", "ft²", 0.09290304),
            ConversionUnit("ac", "Acre", "ac", 4046.8564224),
            ConversionUnit("mi2", "Sq Mile", "mi²", 2589988.110336)
        ),
        UnitCategory.VOLUME to listOf(
            ConversionUnit("ml", "Milliliter", "mL", 0.001),
            ConversionUnit("l", "Liter", "L", 1.0),
            ConversionUnit("m3", "Cubic Meter", "m³", 1000.0),
            ConversionUnit("tsp", "Teaspoon (US)", "tsp", 0.00492892159375),
            ConversionUnit("tbsp", "Tablespoon (US)", "tbsp", 0.01478676478125),
            ConversionUnit("floz", "Fluid Ounce (US)", "fl oz", 0.0295735295625),
            ConversionUnit("cup", "Cup (US)", "cup", 0.2365882365),
            ConversionUnit("gal", "Gallon (US)", "gal", 3.785411784)
        ),
        UnitCategory.SPEED to listOf(
            ConversionUnit("mps", "Meters / sec", "m/s", 1.0),
            ConversionUnit("kmh", "Kilometers / hr", "km/h", 1.0 / 3.6),
            ConversionUnit("mph", "Miles / hr", "mph", 0.44704),
            ConversionUnit("kn", "Knot", "kn", 1852.0 / 3600.0),
            ConversionUnit("fps", "Feet / sec", "ft/s", 0.3048)
        ),
        UnitCategory.DATA to listOf(
            ConversionUnit("b", "Byte", "B", 1.0),
            ConversionUnit("kb", "Kilobyte", "KB", 1000.0),
            ConversionUnit("mb", "Megabyte", "MB", 1_000_000.0),
            ConversionUnit("gb", "Gigabyte", "GB", 1_000_000_000.0),
            ConversionUnit("tb", "Terabyte", "TB", 1_000_000_000_000.0),
            ConversionUnit("kib", "Kibibyte", "KiB", 1024.0),
            ConversionUnit("mib", "Mebibyte", "MiB", 1_048_576.0),
            ConversionUnit("gib", "Gibibyte", "GiB", 1_073_741_824.0)
        ),
        UnitCategory.TIME to listOf(
            ConversionUnit("ms", "Millisecond", "ms", 0.001),
            ConversionUnit("s", "Second", "s", 1.0),
            ConversionUnit("min", "Minute", "min", 60.0),
            ConversionUnit("h", "Hour", "h", 3600.0),
            ConversionUnit("d", "Day", "d", 86400.0),
            ConversionUnit("wk", "Week", "wk", 604800.0),
            ConversionUnit("yr", "Year (365d)", "yr", 31536000.0)
        )
    )

    fun convert(
        value: Double,
        category: UnitCategory,
        from: ConversionUnit,
        to: ConversionUnit
    ): Double {
        if (from.id == to.id) return value
        if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "c" -> value
                "f" -> (value - 32.0) * 5.0 / 9.0
                "k" -> value - 273.15
                else -> value
            }
            return when (to.id) {
                "c" -> celsius
                "f" -> celsius * 9.0 / 5.0 + 32.0
                "k" -> celsius + 273.15
                else -> celsius
            }
        }
        val baseValue = value * from.toBaseFactor
        return baseValue / to.toBaseFactor
    }

    fun formatConverted(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        if (value == 0.0) return "0"
        val bd = BigDecimal.valueOf(value).round(MC).stripTrailingZeros()
        val clean = if (bd.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else bd
        val absVal = clean.abs()
        return if (absVal > BigDecimal.ZERO && (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-7"))) {
            MathEngine.formatDouble(value)
        } else {
            MathEngine.formatBigDecimal(clean)
        }
    }
}
