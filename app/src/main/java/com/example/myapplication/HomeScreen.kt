package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(appState: BmiAppState, onAddNewProfile: () -> Unit) {
    val profile by appState.profile

    if (!profile.hasData) {
        EmptyHomeState(onAddNewProfile)
        return
    }

    val bmi = BmiCalculator.computeBmi(profile.weightKg, profile.heightCm)
    val category = categoryForBmi(bmi)
    val fatPercent = BmiCalculator.bodyFatPercent(bmi, profile.age, profile.gender)
    val (idealMin, idealMax) = BmiCalculator.idealWeightRangeKg(profile.heightCm)
    val difference = BmiCalculator.differenceFromIdeal(profile.weightKg, idealMin)
    val todayLabel = SimpleDateFormat("dd MMM hh:mm a", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = todayLabel,
                    color = Color(0xFF8E54E9),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Hi , ${profile.fullName.ifBlank { "there" }}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F0F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Menu, contentDescription = null, tint = Color(0xFF2C2C2C))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Age / Weight / Height row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatLabel("Age", "${profile.age}")
            StatLabel("Weight", "${String.format("%.1f", profile.weightKg)}Kgs")
            StatLabel("Height", formatHeightFeetInches(profile.heightCm))
        }

        Spacer(modifier = Modifier.height(16.dp))

        BmiGauge(bmi = bmi, modifier = Modifier.padding(horizontal = 8.dp))

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your  Body Mass Index",
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = Color.Gray,
            fontSize = 14.sp
        )
        Text(
            text = String.format("%.2f", bmi),
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = category.shortStatus(),
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = category.color,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatLabel("Fat percentage", String.format("%.2f", fatPercent))
            StatLabel("Ideal Weight", "${String.format("%.1f", idealMin)} - ${String.format("%.1f", idealMax)} Kgs")
            StatLabel(
                "Difference",
                (if (difference >= 0) "+" else "") + String.format("%.1f", difference)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(color = Color(0xFFF0F0F0))
        Spacer(modifier = Modifier.height(16.dp))

        // Full breakdown list
        bmiCategories.forEach { cat ->
            CategoryRow(cat, isActive = cat.label == category.label)
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun EmptyHomeState(onAddNewProfile: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No profile yet",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add your details to see your BMI results here.",
            color = Color.Gray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        GradientButton(text = "Add New") { onAddNewProfile() }
    }
}

@Composable
private fun StatLabel(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = label, color = Color.Gray, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun CategoryRow(category: BmiCategory, isActive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(category.color),
                contentAlignment = Alignment.Center
            ) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = category.label.replaceFirstChar { it.uppercase() },
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                fontSize = 14.sp
            )
        }
        Text(
            text = category.rangeText,
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    val state = BmiAppState()
    state.saveProfile(
        UserProfile(
            fullName = "Nikila",
            dob = "28 Jun 2007",
            age = 19,
            gender = "Male",
            weightKg = 50.5,
            heightCm = heightToCm(5.6, "Feet/Inches"),
            weightUnit = "Kgs",
            heightUnit = "Feet/Inches"
        )
    )
    HomeScreen(appState = state, onAddNewProfile = {})
}
