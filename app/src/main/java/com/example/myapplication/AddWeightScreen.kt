package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Full-page quick weight entry, matching the "Add Your Weight" wheel-picker
 * mockup. Landing screen for the "+" tab in the bottom navigation.
 */
@Composable
fun AddWeightScreen(appState: BmiAppState, onDone: () -> Unit) {
    val profile by appState.profile
    val startWeight = if (profile.weightKg > 0.0) profile.weightKg else 50.0

    var wholePart by remember { mutableStateOf(startWeight.toInt().toString()) }
    var decimalPart by remember {
        mutableStateOf(String.format("%.1f", startWeight - startWeight.toInt()))
    }

    val wholeNumbers = (30..200).map { it.toString() }
    val decimals = (0..9).map { "0.$it" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Add Your Weight",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9E9E9E)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WheelPicker(
                items = wholeNumbers,
                initialValue = wholePart,
                modifier = Modifier.weight(1f)
            ) { wholePart = it }

            WheelPicker(
                items = decimals,
                initialValue = decimalPart,
                modifier = Modifier.weight(1f)
            ) { decimalPart = it }

            Text(
                text = profile.weightUnit.ifBlank { "Kgs" },
                modifier = Modifier.padding(start = 12.dp),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8E54E9),
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        GradientButton(text = "Done") {
            val decimalValue = decimalPart.toDoubleOrNull() ?: 0.0
            val newWeight = (wholePart.toDoubleOrNull() ?: startWeight) + decimalValue
            appState.updateWeightKg(newWeight)
            onDone()
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddWeightScreenPreview() {
    MaterialTheme {
        AddWeightScreen(appState = BmiAppState(), onDone = {})
    }
}
