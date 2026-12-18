package com.example.baenhi.presentation.misc

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.example.baenhi.presentation.common.pressScale
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.DialogActions
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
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
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = if (active) colors.onHeaderPrimary else colors.textSecondary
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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

// =========================================================================
// 2. BMI ক্যালকুলেটর (Body Mass Index)
// =========================================================================

@Composable
fun FullScreenBmiDialog(onDismiss: () -> Unit, isBn: Boolean = true) {
    val colors = rememberAppColors()
    var useFeetInch by remember { mutableStateOf(true) }
    var heightCm by remember { mutableStateOf("165") }
    var heightFeet by remember { mutableStateOf("5") }
    var heightInch by remember { mutableStateOf("5") }
    var weightKg by remember { mutableStateOf("60") }

    val totalCm = if (useFeetInch) {
        val feet = heightFeet.parseNumber().coerceIn(0.0, 9.0)
        val inch = heightInch.parseNumber().coerceIn(0.0, 11.99)
        (feet * 12.0 + inch) * 2.54
    } else {
        heightCm.parseNumber().coerceIn(0.0, 300.0)
    }
    val h = totalCm / 100.0
    val w = weightKg.parseNumber().coerceIn(0.0, 1000.0)
    val bmi = if (h > 0.3) (w / (h * h)).takeIf { it.isFinite() } ?: 0.0 else 0.0

    val (labelBn, labelEn, tint) = when {
        bmi <= 0 -> Triple("তথ্য দিন", "Enter values", colors.textSecondary)
        bmi < 18.5 -> Triple("কম ওজন", "Underweight", colors.primary)
        bmi < 25 -> Triple("স্বাভাবিক", "Normal", colors.primary)
        bmi < 30 -> Triple("অতিরিক্ত ওজন", "Overweight", colors.fridayColor)
        else -> Triple("স্থূলতা", "Obese", colors.fridayColor)
    }
    val idealLow = 18.5 * h * h
    val idealHigh = 24.9 * h * h
    val deltaKg = when {
        bmi <= 0 -> 0.0
        w < idealLow -> idealLow - w
        w > idealHigh -> w - idealHigh
        else -> 0.0
    }

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "বিএমআই ক্যালকুলেটর" else "BMI calculator",
        subtitle = if (isBn) "উচ্চতা ও ওজন দিয়ে শরীরের অবস্থা" else "Body mass index from height and weight",
        badge = "⚖️",
        style = AppDialogStyle.FullScreenPage,
    ) {
        // Height unit toggle: feet/inch (default) or centimetres
        Row(
            Modifier.fillMaxWidth()
                .background(colors.headerBg, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(true to (if (isBn) "ফুট / ইঞ্চি" else "Feet / inch"),
                   false to (if (isBn) "সেন্টিমিটার" else "Centimetre")).forEach { (feetMode, label) ->
                val selected = useFeetInch == feetMode
                val toggleInteraction = androidx.compose.runtime.remember {
                    androidx.compose.foundation.interaction.MutableInteractionSource()
                }
                val toggleColor by androidx.compose.animation.animateColorAsState(
                    if (selected) colors.cardBg else androidx.compose.ui.graphics.Color.Transparent,
                    label = "bmiToggle"
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = toggleColor,
                    border = if (selected) BorderStroke(1.dp, colors.border) else null,
                    modifier = Modifier.weight(1f)
                        .pressScale(toggleInteraction, pressedScale = 0.94f)
                        .clickable(interactionSource = toggleInteraction, indication = null) { useFeetInch = feetMode }
                ) {
                    Text(
                        label,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) colors.primary else colors.textSecondary,
                        softWrap = true
                    )
                }
            }
        }

        if (useFeetInch) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = heightFeet,
                    onValueChange = { s -> heightFeet = s.filter { it.isDigit() }.take(1) },
                    label = { Text(if (isBn) "উচ্চতা (ফুট)" else "Height (ft)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = heightInch,
                    onValueChange = { s -> heightInch = s.filter { it.isDigit() || it == '.' }.take(5) },
                    label = { Text(if (isBn) "ইঞ্চি" else "Inch") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weightKg,
                    onValueChange = { s -> weightKg = s.filter { it.isDigit() || it == '.' }.take(7) },
                    label = { Text(if (isBn) "ওজন (কেজি)" else "Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.2f)
                )
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = heightCm,
                    onValueChange = { s -> heightCm = s.filter { it.isDigit() || it == '.' }.take(6) },
                    label = { Text(if (isBn) "উচ্চতা (সেমি)" else "Height (cm)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weightKg,
                    onValueChange = { s -> weightKg = s.filter { it.isDigit() || it == '.' }.take(7) },
                    label = { Text(if (isBn) "ওজন (কেজি)" else "Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (totalCm > 0) {
            Text(
                text = if (isBn)
                    "উচ্চতা: ${String.format(Locale.US, "%.1f", totalCm)} সেমি • ওজন পাউন্ডে: ${String.format(Locale.US, "%.1f", w * 2.20462)} lb"
                else
                    "Height: ${String.format(Locale.US, "%.1f", totalCm)} cm • Weight: ${String.format(Locale.US, "%.1f", w * 2.20462)} lb",
                style = AppTextStyles.caption(),
                color = colors.textSecondary,
                softWrap = true
            )
        }

        Surface(
            shape = AppShape.card,
            color = colors.primaryPillBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    if (bmi > 0) String.format(Locale.US, "%.1f", bmi) else "—",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tint
                )
                Text(if (isBn) labelBn else labelEn, color = tint, fontWeight = FontWeight.Bold, softWrap = true)
                // BMI gauge: marker position is a percent of the 14–40 scale
                if (bmi > 0) {
                    val fraction = ((bmi - 14.0) / 26.0).coerceIn(0.0, 1.0).toFloat()
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val trackWidth = maxWidth
                        Box(
                            Modifier.fillMaxWidth().height(8.dp)
                                .background(colors.cardBg, RoundedCornerShape(50))
                        )
                        Box(
                            Modifier.fillMaxWidth(fraction).height(8.dp)
                                .background(colors.primary, RoundedCornerShape(50))
                        )
                        Text(
                            "▼",
                            color = colors.primary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = (trackWidth * fraction - 6.dp).coerceAtLeast(0.dp))
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("14", style = AppTextStyles.caption(), color = colors.textSecondary)
                        Text("18.5", style = AppTextStyles.caption(), color = colors.textSecondary)
                        Text("25", style = AppTextStyles.caption(), color = colors.textSecondary)
                        Text("30", style = AppTextStyles.caption(), color = colors.textSecondary)
                        Text("40", style = AppTextStyles.caption(), color = colors.textSecondary)
                    }
                }
            }
        }

        if (bmi > 0) {
            Text(
                text = if (isBn)
                    "আপনার উচ্চতার জন্য আদর্শ ওজন ${idealLow.safeRoundToInt()}–${idealHigh.safeRoundToInt()} কেজি"
                else
                    "Healthy weight for your height: ${idealLow.safeRoundToInt()}–${idealHigh.safeRoundToInt()} kg",
                style = AppTextStyles.cardBody(),
                color = colors.textSecondary,
                softWrap = true
            )
            if (deltaKg > 0.5) {
                Text(
                    text = if (isBn) {
                        if (w < idealLow) "স্বাভাবিক সীমায় যেতে আরও প্রায় ${deltaKg.safeRoundToInt()} কেজি ওজন বাড়ানো দরকার।"
                        else "স্বাভাবিক সীমায় যেতে প্রায় ${deltaKg.safeRoundToInt()} কেজি ওজন কমানো দরকার।"
                    } else {
                        if (w < idealLow) "Gain about ${deltaKg.safeRoundToInt()} kg to reach the healthy range."
                        else "Lose about ${deltaKg.safeRoundToInt()} kg to reach the healthy range."
                    },
                    style = AppTextStyles.cardBody(),
                    color = colors.primary,
                    softWrap = true
                )
            }
            Text(
                text = if (isBn) "সীমা: ১৮.৫-এর নিচে কম ওজন • ১৮.৫–২৪.৯ স্বাভাবিক • ২৫–২৯.৯ অতিরিক্ত • ৩০+ স্থূলতা। বিএমআই শুধু একটি সূচক — ক্রীড়াবিদ ও শিশুদের ক্ষেত্রে ফল আলাদা হতে পারে।"
                else "Ranges: under 18.5 underweight • 18.5–24.9 normal • 25–29.9 overweight • 30+ obese. BMI is only an indicator — athletes and children can differ.",
                style = AppTextStyles.caption(),
                color = colors.textSecondary,
                softWrap = true
            )
        }
    }
}

// =========================================================================
// 3. ঋণ / কিস্তি ক্যালকুলেটর (Loan EMI)
// =========================================================================

@Composable
fun FullScreenLoanDialog(onDismiss: () -> Unit, isBn: Boolean = true) {
    val colors = rememberAppColors()
    var principal by remember { mutableStateOf("100000") }
    var rate by remember { mutableStateOf("10") }
    var months by remember { mutableStateOf("12") }

    val p = principal.parseNumber().coerceIn(0.0, 1_000_000_000.0)
    val annual = rate.parseNumber().coerceIn(0.0, 100.0)
    // Cap the term: 999999999 months overflowed pow() to Infinity/Infinity = NaN,
    // and roundToInt() on NaN crashed the dialog during composition.
    val n = (NumberUtils.toEnglishDigits(months).toIntOrNull() ?: 0).coerceIn(1, 600)
    val r = annual / 12.0 / 100.0

    val emiRaw = when {
        p <= 0 -> 0.0
        r == 0.0 -> p / n
        else -> p * r * Math.pow(1 + r, n.toDouble()) / (Math.pow(1 + r, n.toDouble()) - 1)
    }
    val emi = emiRaw.takeIf { it.isFinite() } ?: 0.0
    val total = emi * n
    val interest = total - p

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "ঋণ ও কিস্তি হিসাব" else "Loan & EMI",
        subtitle = if (isBn) "ব্যাংক/সেসিপি কিস্তি আগেই জেনে নিন" else "Know your monthly instalment up front",
        badge = "🏦",
        style = AppDialogStyle.FullScreenPage,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = principal,
                onValueChange = { s -> principal = s.filter { it.isDigit() }.take(12) },
                label = { Text(if (isBn) "ঋণের পরিমাণ" else "Principal") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.3f)
            )
            OutlinedTextField(
                value = rate,
                onValueChange = { s -> rate = s.filter { it.isDigit() || it == '.' }.take(6) },
                label = { Text(if (isBn) "বার্ষিক %" else "Rate %") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = months,
                onValueChange = { s -> months = s.filter { it.isDigit() }.take(4) },
                label = { Text(if (isBn) "মাস" else "Months") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.9f)
            )
        }

        Surface(shape = AppShape.card, color = colors.primaryPillBg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    if (isBn) "মাসিক কিস্তি" else "Monthly EMI",
                    color = colors.textSecondary, fontSize = 13.sp
                )
                Text(
                    "৳ ${NumberUtils.formatNumber(emi.safeRoundToInt(), useBengali = isBn)}",
                    fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = colors.primary
                )
            }
        }

        ResultRow(if (isBn) "মোট পরিশোধ" else "Total payable", total, isBn, colors.textPrimary)
        ResultRow(if (isBn) "মোট সুদ" else "Total interest", interest, isBn, colors.fridayColor)
        Text(
            if (isBn) "এটি একটি অনুমান; ব্যাংকের ফি/প্রসেসিং চার্জ আলাদা হতে পারে।"
            else "Estimate only; bank fees and processing charges are extra.",
            style = AppTextStyles.caption(),
            color = colors.textSecondary
        )
    }
}

@Composable
private fun ResultRow(label: String, amount: Double, isBn: Boolean, tint: androidx.compose.ui.graphics.Color) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            softWrap = true
        )
        Text(
            "৳ ${NumberUtils.formatNumber(amount.safeRoundToInt(), useBengali = isBn)}",
            color = tint, fontWeight = FontWeight.Bold, softWrap = true
        )
    }
}
