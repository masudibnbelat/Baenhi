package com.example.baenhi.presentation.misc

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.util.Locale
import kotlin.math.roundToInt

// =========================================================================
// 1. ইউনিট কনভার্টার (Unit Converter) — fully offline
// =========================================================================

private enum class UnitCategory(val bn: String, val en: String) {
    LENGTH("দৈর্ঘ্য", "Length"),
    WEIGHT("ভর", "Weight"),
    TEMPERATURE("তাপমাত্রা", "Temperature"),
    AREA("জমির পরিমাণ", "Land area")
}

/** (labelBn, labelEn, factor to the category's base unit) */
private data class UnitDef(val bn: String, val en: String, val factor: Double)

private val LENGTH_UNITS = listOf(
    UnitDef("মিটার", "Metre", 1.0),
    UnitDef("কিলোমিটার", "Kilometre", 1000.0),
    UnitDef("সেন্টিমিটার", "Centimetre", 0.01),
    UnitDef("ফুট", "Foot", 0.3048),
    UnitDef("ইঞ্চি", "Inch", 0.0254),
    UnitDef("মাইল", "Mile", 1609.344),
    UnitDef("গজ", "Yard", 0.9144)
)

private val WEIGHT_UNITS = listOf(
    UnitDef("কেজি", "Kilogram", 1.0),
    UnitDef("গ্রাম", "Gram", 0.001),
    UnitDef("মণ", "Mon (40 kg)", 40.0),
    UnitDef("সের", "Seer (0.93 kg)", 0.9331),
    UnitDef("পাউন্ড", "Pound", 0.45359237),
    UnitDef("টন", "Tonne", 1000.0)
)

private val AREA_UNITS = listOf(
    UnitDef("বর্গমিটার", "Square metre", 1.0),
    UnitDef("শতাংশ", "Shotangsho", 40.4686),
    UnitDef("কাঠা", "Katha (Bangladesh)", 66.8902),
    UnitDef("বিঘা", "Bigha (Bangladesh)", 1337.8),
    UnitDef("একর", "Acre", 4046.86),
    UnitDef("হেক্টর", "Hectare", 10000.0),
    UnitDef("বর্গফুট", "Square foot", 0.092903)
)

private fun celsiusToUnit(c: Double, unit: String): Double = when (unit) {
    "°C" -> c
    "°F" -> c * 9 / 5 + 32
    else -> c + 273.15
}

private fun unitToCelsius(v: Double, unit: String): Double = when (unit) {
    "°C" -> v
    "°F" -> (v - 32) * 5 / 9
    else -> v - 273.15
}

@Composable
fun FullScreenUnitConverterDialog(onDismiss: () -> Unit, isBn: Boolean = true) {
    val colors = rememberAppColors()
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    var amount by remember { mutableStateOf("1") }

    val units = when (category) {
        UnitCategory.LENGTH -> LENGTH_UNITS
        UnitCategory.WEIGHT -> WEIGHT_UNITS
        UnitCategory.TEMPERATURE -> emptyList()
        UnitCategory.AREA -> AREA_UNITS
    }
    var fromIndex by remember(category) { mutableStateOf(0) }
    var toIndex by remember(category) { mutableStateOf(1) }

    val value = amount.parseNumber()
    val results: List<Pair<String, String>> = remember(category, value, fromIndex, isBn) {
        if (category == UnitCategory.TEMPERATURE) {
            val c = unitToCelsius(value, "°C")
            listOf(
                "°C" to format(c),
                "°F" to format(celsiusToUnit(c, "°F")),
                "K" to format(celsiusToUnit(c, "K"))
            )
        } else {
            val base = value * units[fromIndex].factor
            units.map { u ->
                (if (isBn) u.bn else u.en) to format(base / u.factor)
            }
        }
    }

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "ইউনিট কনভার্টার" else "Unit converter",
        subtitle = if (isBn) "অফলাইনেই সব একক রূপান্তর" else "Convert every unit offline",
        badge = "🔁",
        style = AppDialogStyle.FullScreenPage,
    ) {
        // Category chips
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            UnitCategory.entries.forEach { c ->
                val active = c == category
                Surface(
                    onClick = { category = c; fromIndex = 0; toIndex = 1 },
                    shape = AppShape.pill,
                    color = if (active) colors.primary else colors.cardBg,
                    border = BorderStroke(1.dp, if (active) colors.primary else colors.border),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isBn) c.bn else c.en,
                        modifier = Modifier.padding(vertical = 15.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = if (active) colors.onPrimary else colors.textSecondary
                    )
                }
            }
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { ta -> amount = ta.filter { it.isDigit() || it == '.' || it == '-' }.take(15) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(16.dp),
            label = { Text(if (isBn) "পরিমাণ" else "Amount") },
            prefix = if (category != UnitCategory.TEMPERATURE) {
                { Text((if (isBn) units[fromIndex].bn else units[fromIndex].en) + " = ") }
            } else null
        )

        if (category != UnitCategory.TEMPERATURE) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                units.forEachIndexed { i, u ->
                    val active = i == fromIndex
                    Surface(
                        onClick = { fromIndex = i },
                        shape = AppShape.pill,
                        color = if (active) colors.primaryPillBg else colors.cardBg,
                        border = BorderStroke(1.dp, if (active) colors.primary else colors.border)
                    ) {
                        Text(
                            text = if (isBn) u.bn else u.en,
                            fontSize = 11.sp,
                            color = if (active) colors.primary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 15.dp)
                        )
                    }
                }
            }
        }

        Text(
            if (isBn) "ফলাফল" else "Results",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.primary
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            results.forEach { (label, res) ->
                Surface(
                    shape = AppShape.small,
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = colors.textSecondary, fontSize = 13.sp)
                        Text(
                            if (isBn) NumberUtils.toBengaliDigits(res) else res,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

private fun format(v: Double): String = when {
    !v.isFinite() -> "—"
    v == v.safeRoundToInt().toDouble() -> v.safeRoundToInt().toString()
    else -> String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
}

/** roundToInt() throws on NaN/Infinity — user-typed numbers can produce both. */
private fun Double.safeRoundToInt(): Int =
    if (isFinite()) coerceIn(Int.MIN_VALUE.toDouble(), Int.MAX_VALUE.toDouble()).roundToInt() else 0

/** Parses English or Bengali digits ("৫০০" is the default numeral system). */
private fun String.parseNumber(): Double =
    NumberUtils.toEnglishDigits(this).toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
