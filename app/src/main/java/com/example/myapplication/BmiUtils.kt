package com.example.myapplication

import androidx.compose.ui.graphics.Color
import java.util.Calendar

/**
 * One tier of the BMI classification scale (used by both the gauge chart
 * and the full breakdown list on the Home screen).
 */
data class BmiCategory(
    val label: String,
    val min: Double,
    val max: Double,
    val color: Color,
    val rangeText: String
)

/** The gauge is drawn across this BMI range. */
const val GAUGE_MIN = 10.0
const val GAUGE_MAX = 50.0

val bmiCategories = listOf(
    BmiCategory("Very severely under weight", Double.NEGATIVE_INFINITY, 16.0, Color(0xFF29B6F6), "<16"),
    BmiCategory("Severely under weight", 16.0, 16.9, Color(0xFF4FC3F7), "16 - 16.9"),
    BmiCategory("Under weight", 17.0, 18.4, Color(0xFFB3E5FC), "17 - 18.4"),
    BmiCategory("Nomal (healthy weight)", 18.5, 24.9, Color(0xFF2ECC71), "18.5 - 24.9"),
    BmiCategory("Over weight", 25.0, 29.9, Color(0xFFFFC94D), "25 - 29.9"),
    BmiCategory("Obese Class I", 30.0, 34.9, Color(0xFF9B6BD6), "30 - 34.9"),
    BmiCategory("Obese Class II", 35.0, 39.9, Color(0xFFFF6F5E), "35 - 39.9"),
    BmiCategory("Obese Class III", 40.0, Double.POSITIVE_INFINITY, Color(0xFFE9436A), ">=40")
)

fun formatBmiNumber(value: Double): String =
    if (value == value.toInt().toDouble()) value.toInt().toString() else String.format("%.1f", value)

/** Simple one-word status shown under the big BMI number. */
fun BmiCategory.shortStatus(): String = when (this.label) {
    "Very severely under weight", "Severely under weight", "Under weight" -> "Underweight"
    "Nomal (healthy weight)" -> "Normal"
    "Over weight" -> "Overweight"
    else -> "Obese"
}

fun categoryForBmi(bmi: Double): BmiCategory =
    bmiCategories.firstOrNull { bmi < it.max || it.max == Double.POSITIVE_INFINITY }
        ?: bmiCategories.last()

object BmiCalculator {

    fun computeBmi(weightKg: Double, heightCm: Double): Double {
        if (heightCm <= 0.0) return 0.0
        val heightM = heightCm / 100.0
        return weightKg / (heightM * heightM)
    }

    /** Healthy weight range (18.5 - 24.9 BMI) for the given height. */
    fun idealWeightRangeKg(heightCm: Double): Pair<Double, Double> {
        val heightM = heightCm / 100.0
        val minW = 18.5 * heightM * heightM
        val maxW = 24.9 * heightM * heightM
        return minW to maxW
    }

    fun differenceFromIdeal(weightKg: Double, idealMinKg: Double): Double = weightKg - idealMinKg

    /** Deurenberg formula for estimated body fat percentage. */
    fun bodyFatPercent(bmi: Double, age: Int, gender: String): Double {
        val genderFactor = when (gender) {
            "Male" -> 1.0
            "Female" -> 0.0
            else -> 0.5
        }
        return (1.2 * bmi) + (0.23 * age) - (10.8 * genderFactor) - 5.4
    }
}

/** Convert a weight typed by the user (in [unit]) into kilograms. */
fun weightToKg(value: Double, unit: String): Double = when (unit) {
    "Lbs" -> value * 0.453592
    else -> value // Kgs
}

/**
 * Convert a height typed by the user (in [unit]) into centimeters.
 * For "Feet/Inches" the value is typed like 5.6 meaning 5 feet 6 inches
 * (the fractional part *10 is read as inches, matching the profile screen).
 */
fun heightToCm(value: Double, unit: String): Double = when (unit) {
    "Centimeter" -> value
    "Inches" -> value * 2.54
    else -> {
        val feet = value.toInt()
        val inches = Math.round((value - feet) * 10.0)
        ((feet * 12) + inches) * 2.54
    }
}

fun formatHeightFeetInches(heightCm: Double): String {
    val totalInches = heightCm / 2.54
    val feet = (totalInches / 12).toInt()
    val inches = Math.round(totalInches % 12)
    return "$feet'$inches\""
}

/** Parses a "28 Jun 2017" style date string produced by the DOB picker. */
fun ageFromDob(dob: String): Int {
    if (dob.isBlank()) return 0
    val parts = dob.trim().split(" ")
    if (parts.size < 3) return 0
    val day = parts[0].toIntOrNull() ?: 1
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val month = months.indexOf(parts[1]).coerceAtLeast(0)
    val year = parts[2].toIntOrNull() ?: return 0

    val dob0 = Calendar.getInstance().apply { set(year, month, day) }
    val today = Calendar.getInstance()

    var age = today.get(Calendar.YEAR) - dob0.get(Calendar.YEAR)
    if (today.get(Calendar.DAY_OF_YEAR) < dob0.get(Calendar.DAY_OF_YEAR)) {
        age -= 1
    }
    return age.coerceAtLeast(0)
}
