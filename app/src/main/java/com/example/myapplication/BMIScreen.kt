package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

enum class SheetType {
    NONE, DATE, WEIGHT_UNIT, HEIGHT_UNIT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BMIScreen(
    appState: BmiAppState = BmiAppState(),
    onSaved: () -> Unit = {}
) {
    val existing = appState.profile.value
    var fullName by remember { mutableStateOf(existing.fullName) }
    var dob by remember { mutableStateOf(existing.dob) }
    var gender by remember { mutableStateOf(existing.gender) }
    var weight by remember { mutableStateOf(if (existing.weightKg > 0.0) formatBmiNumber(existing.weightKg) else "") }
    var height by remember { mutableStateOf("") }
    var weightUnit by remember { mutableStateOf(existing.weightUnit) }
    var heightUnit by remember { mutableStateOf(existing.heightUnit) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var activeSheet by remember { mutableStateOf(SheetType.NONE) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    val fieldColor = Color(0xFFF1F4F9)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.calculate_bmi),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Full Name
            InputFieldLabel(stringResource(R.string.full_name))
            CustomTextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = stringResource(R.string.full_name),
                backgroundColor = fieldColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Date of Birth
            InputFieldLabel(stringResource(R.string.dob))
            CustomTextField(
                value = dob,
                onValueChange = { dob = it },
                placeholder = stringResource(R.string.select_dob),
                backgroundColor = fieldColor,
                readOnly = true,
                onClick = { activeSheet = SheetType.DATE },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = Color(0xFF5D5D5D),
                        modifier = Modifier.clickable { activeSheet = SheetType.DATE }
                    )
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Gender
            InputFieldLabel(stringResource(R.string.gender))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GenderOption(
                    label = stringResource(R.string.male),
                    isSelected = gender == "Male",
                    onClick = { gender = "Male" },
                    modifier = Modifier.weight(1f),
                    backgroundColor = fieldColor
                )
                GenderOption(
                    label = stringResource(R.string.female),
                    isSelected = gender == "Female",
                    onClick = { gender = "Female" },
                    modifier = Modifier.weight(1f),
                    backgroundColor = fieldColor
                )
                GenderOption(
                    label = stringResource(R.string.others),
                    isSelected = gender == "Others",
                    onClick = { gender = "Others" },
                    modifier = Modifier.weight(1f),
                    backgroundColor = fieldColor
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Weight
            InputFieldLabel(stringResource(R.string.weight))
            CustomTextField(
                value = weight,
                onValueChange = { input ->
                    if (input.all { it.isDigit() || it == '.' } && input.count { it == '.' } <= 1) {
                        val value = input.toDoubleOrNull()
                        val maxWeight = if (weightUnit == "Lbs") 1102.0 else 500.0
                        if (value == null || value <= maxWeight) {
                            weight = input
                        }
                    }
                },
                placeholder = stringResource(R.string.select_weight),
                backgroundColor = fieldColor,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                trailingText = weightUnit,
                onTrailingClick = { activeSheet = SheetType.WEIGHT_UNIT }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Height
            InputFieldLabel(stringResource(R.string.height))
            CustomTextField(
                value = height,
                onValueChange = { input ->
                    if (input.all { it.isDigit() || it == '.' } && input.count { it == '.' } <= 1) {
                        val value = input.toDoubleOrNull()
                        val maxHeight = when (heightUnit) {
                            "Centimeter" -> 250.0
                            "Inches" -> 96.0
                            else -> 8.0 // Feet/inches
                        }
                        if (value == null || value <= maxHeight) {
                            height = input
                        }
                    }
                },
                placeholder = stringResource(R.string.select_height),
                backgroundColor = fieldColor,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                trailingText = heightUnit,
                onTrailingClick = { activeSheet = SheetType.HEIGHT_UNIT }
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage ?: "",
                    color = Color(0xFFE53935),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Save Button
            Button(
                onClick = {
                    val weightValue = weight.toDoubleOrNull()
                    val heightValue = height.toDoubleOrNull()
                    when {
                        fullName.isBlank() -> errorMessage = "Please enter your full name"
                        dob.isBlank() -> errorMessage = "Please select your date of birth"
                        weightValue == null || weightValue <= 0.0 -> errorMessage = "Please enter a valid weight"
                        heightValue == null || heightValue <= 0.0 -> errorMessage = "Please enter a valid height"
                        else -> {
                            errorMessage = null
                            appState.saveProfile(
                                UserProfile(
                                    fullName = fullName,
                                    dob = dob,
                                    age = ageFromDob(dob),
                                    gender = gender,
                                    weightKg = weightToKg(weightValue, weightUnit),
                                    heightCm = heightToCm(heightValue, heightUnit),
                                    weightUnit = weightUnit,
                                    heightUnit = heightUnit
                                )
                            )
                            onSaved()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF8E54E9), Color(0xFF4776E6))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            }
        }

        // Modal Bottom Sheets
        if (activeSheet != SheetType.NONE) {
            ModalBottomSheet(
                onDismissRequest = { activeSheet = SheetType.NONE },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = { BottomSheetDefaults.DragHandle(color = Color.LightGray) }
            ) {
                when (activeSheet) {
                    SheetType.DATE -> DatePickerSheet(
                        onDone = { selectedDate ->
                            dob = selectedDate
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                activeSheet = SheetType.NONE
                            }
                        }
                    )
                    SheetType.WEIGHT_UNIT -> WeightUnitPickerSheet(
                        onNext = { unit ->
                            weightUnit = unit
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                activeSheet = SheetType.NONE
                            }
                        }
                    )
                    SheetType.HEIGHT_UNIT -> HeightUnitPickerSheet(
                        onNext = { unit ->
                            heightUnit = unit
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                activeSheet = SheetType.NONE
                            }
                        }
                    )
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun DatePickerSheet(onDone: (String) -> Unit) {
    var selectedDay by remember { mutableStateOf("28") }
    var selectedMonth by remember { mutableStateOf("Jun") }
    var selectedYear by remember { mutableStateOf("2017") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Select your Date of Birth",
            style = MaterialTheme.typography.titleLarge.copy(color = Color.Gray),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val days = (1..31).map { it.toString() }
            val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val years = (1950..2024).map { it.toString() }

            WheelPicker(items = days, initialValue = selectedDay, modifier = Modifier.weight(1f)) { selectedDay = it }
            WheelPicker(items = months, initialValue = selectedMonth, modifier = Modifier.weight(1f)) { selectedMonth = it }
            WheelPicker(items = years, initialValue = selectedYear, modifier = Modifier.weight(1f)) { selectedYear = it }
        }

        Spacer(modifier = Modifier.height(32.dp))
        GradientButton(text = stringResource(R.string.done)) {
            onDone("$selectedDay $selectedMonth $selectedYear")
        }
    }
}

@Composable
fun WeightUnitPickerSheet(onNext: (String) -> Unit) {
    var selectedUnit by remember { mutableStateOf("Kgs") }
    val units = listOf("Lbs", "Kgs")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.select_weight_unit),
            style = MaterialTheme.typography.titleLarge.copy(color = Color.Gray),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.height(200.dp)) {
            WheelPicker(items = units, initialValue = selectedUnit) { selectedUnit = it }
        }

        Spacer(modifier = Modifier.height(32.dp))
        GradientButton(text = stringResource(R.string.next)) {
            onNext(selectedUnit)
        }
    }
}

@Composable
fun HeightUnitPickerSheet(onNext: (String) -> Unit) {
    var selectedUnit by remember { mutableStateOf("Inches") }
    val units = listOf("Feet/inches", "Inches", "Centimeter")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.select_height_unit),
            style = MaterialTheme.typography.titleLarge.copy(color = Color.Gray),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.height(200.dp)) {
            WheelPicker(items = units, initialValue = selectedUnit) { selectedUnit = it }
        }

        Spacer(modifier = Modifier.height(32.dp))
        GradientButton(text = stringResource(R.string.next)) {
            onNext(selectedUnit)
        }
    }
}

@Composable
fun WheelPicker(
    modifier: Modifier = Modifier,
    items: List<String>,
    initialValue: String,
    onValueChange: (String) -> Unit
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (items.indexOf(initialValue)).coerceAtLeast(0)
    )
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val itemHeight = 40.dp

    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            val centerIndex = listState.firstVisibleItemIndex
            if (centerIndex < items.size) {
                onValueChange(items[centerIndex])
            }
        }
    }

    Box(modifier = modifier.height(itemHeight * 5), contentAlignment = Alignment.Center) {
        // Selection highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .background(Color(0xFFF1F4F9), RoundedCornerShape(8.dp))
        )

        LazyColumn(
            state = listState,
            flingBehavior = snapFlingBehavior,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = itemHeight * 2)
        ) {
            items(items.size) { index ->
                val isSelected = remember { derivedStateOf { listState.firstVisibleItemIndex == index } }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = items[index],
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = if (isSelected.value) 20.sp else 16.sp,
                            fontWeight = if (isSelected.value) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected.value) Color(0xFF8E54E9) else Color.LightGray
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun GradientButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF8E54E9), Color(0xFF4776E6))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun InputFieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            color = Color.Gray,
            fontSize = 14.sp
        ),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    backgroundColor: Color,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: @Composable (() -> Unit)? = null,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    val modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
    
    val finalModifier = if (onClick != null && readOnly) {
        modifier.clickable { onClick() }
    } else {
        modifier
    }

    TextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        placeholder = {
            Text(
                text = placeholder,
                color = Color.LightGray,
                fontSize = 16.sp
            )
        },
        modifier = finalModifier,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = keyboardOptions,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = backgroundColor,
            unfocusedContainerColor = backgroundColor,
            disabledContainerColor = backgroundColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        trailingIcon = {
            if (trailingIcon != null) {
                trailingIcon()
            } else if (trailingText != null) {
                Text(
                    text = trailingText,
                    color = Color.Black,
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .clickable(enabled = onTrailingClick != null) { onTrailingClick?.invoke() }
                )
            }
        }
    )
}

@Composable
fun GenderOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            RadioButton(
                selected = isSelected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF8E54E9)
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BMIScreenPreview() {
    BMIScreen()
}
