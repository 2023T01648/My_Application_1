package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private enum class SettingsSheet { NONE, WEIGHT_UNIT, HEIGHT_UNIT, INFO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(appState: BmiAppState) {
    var activeSheet by remember { mutableStateOf(SettingsSheet.NONE) }
    var infoTitle by remember { mutableStateOf("") }
    var infoBody by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun showInfo(title: String, body: String) {
        infoTitle = title
        infoBody = body
        activeSheet = SettingsSheet.INFO
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            SettingsRow(Icons.Filled.MonitorWeight, "Weight Unit") { activeSheet = SettingsSheet.WEIGHT_UNIT }
            SettingsRow(Icons.Filled.Height, "Height Unit") { activeSheet = SettingsSheet.HEIGHT_UNIT }
            SettingsRow(Icons.Filled.Share, "Share Measurements") {
                showInfo("Share Measurements", "Sharing your measurements will be available in a future update.")
            }
            SettingsRow(Icons.Outlined.Info, "Privacy Policy") {
                showInfo("Privacy Policy", "Your data is stored only on this device and is never shared with third parties.")
            }
            SettingsRow(Icons.Outlined.Shield, "Terms of Use") {
                showInfo("Terms of Use", "This app is provided for educational purposes as part of a student project.")
            }
            SettingsRow(Icons.Filled.MailOutline, "Contact Us") {
                showInfo("Contact Us", "Reach out to us at support@bmicalculator.app")
            }
        }

        if (activeSheet != SettingsSheet.NONE) {
            ModalBottomSheet(
                onDismissRequest = { activeSheet = SettingsSheet.NONE },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = { BottomSheetDefaults.DragHandle(color = Color.LightGray) }
            ) {
                when (activeSheet) {
                    SettingsSheet.WEIGHT_UNIT -> WeightUnitPickerSheet(
                        onNext = { unit ->
                            appState.setWeightUnit(unit)
                            scope.launch { sheetState.hide() }.invokeOnCompletion { activeSheet = SettingsSheet.NONE }
                        }
                    )
                    SettingsSheet.HEIGHT_UNIT -> HeightUnitPickerSheet(
                        onNext = { unit ->
                            appState.setHeightUnit(unit)
                            scope.launch { sheetState.hide() }.invokeOnCompletion { activeSheet = SettingsSheet.NONE }
                        }
                    )
                    SettingsSheet.INFO -> Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    ) {
                        Text(text = infoTitle, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = infoBody, color = Color.Gray)
                        Spacer(modifier = Modifier.height(24.dp))
                        GradientButton(text = "Close") {
                            scope.launch { sheetState.hide() }.invokeOnCompletion { activeSheet = SettingsSheet.NONE }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF8A8A8A))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, fontSize = 16.sp)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFFBDBDBD)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen(appState = BmiAppState())
    }
}
