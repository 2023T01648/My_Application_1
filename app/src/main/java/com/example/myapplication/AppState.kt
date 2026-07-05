package com.example.myapplication

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A single saved weight measurement, shown in the Stats/history tab. */
data class WeightEntry(
    val dateLabel: String,
    val weightKg: Double,
    val bmi: Double
)

/** The active profile created from the "Calculate your BMI" form. */
data class UserProfile(
    val fullName: String = "",
    val dob: String = "",
    val age: Int = 0,
    val gender: String = "Male",
    val weightKg: Double = 0.0,
    val heightCm: Double = 0.0,
    val weightUnit: String = "Kgs",
    val heightUnit: String = "Feet/Inches"
) {
    val hasData: Boolean get() = fullName.isNotBlank() && weightKg > 0.0 && heightCm > 0.0
}

/**
 * Very small shared state holder (no ViewModel/DI needed for this project)
 * that every screen reads from / writes to so the whole app stays in sync.
 */
class BmiAppState {
    var profile = mutableStateOf(UserProfile())
        private set

    val history = mutableStateListOf<WeightEntry>()

    fun saveProfile(newProfile: UserProfile) {
        profile.value = newProfile
        logCurrentWeight(newProfile.weightKg)
    }

    /** Used by the quick "Add Weight" tab to update just the weight and re-log it. */
    fun updateWeightKg(newWeightKg: Double) {
        profile.value = profile.value.copy(weightKg = newWeightKg)
        logCurrentWeight(newWeightKg)
    }

    fun setWeightUnit(unit: String) {
        profile.value = profile.value.copy(weightUnit = unit)
    }

    fun setHeightUnit(unit: String) {
        profile.value = profile.value.copy(heightUnit = unit)
    }

    private fun logCurrentWeight(weightKg: Double) {
        val bmi = BmiCalculator.computeBmi(weightKg, profile.value.heightCm)
        val dateLabel = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
        history.add(0, WeightEntry(dateLabel, weightKg, bmi))
    }
}
