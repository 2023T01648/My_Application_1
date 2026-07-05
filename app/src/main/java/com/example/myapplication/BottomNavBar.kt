package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class MainTab { HOME, STATS, ADD, PROFILE, SETTINGS }

@Composable
fun BottomNavBar(current: MainTab, onSelect: (MainTab) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        color = Color.White,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIcon(Icons.Filled.Home, MainTab.HOME, current, onSelect)
            NavIcon(Icons.Filled.BarChart, MainTab.STATS, current, onSelect)
            NavIcon(Icons.Filled.Add, MainTab.ADD, current, onSelect, highlighted = true)
            NavIcon(Icons.Filled.Person, MainTab.PROFILE, current, onSelect)
            NavIcon(Icons.Filled.Settings, MainTab.SETTINGS, current, onSelect)
        }
    }
}

@Composable
private fun NavIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tab: MainTab,
    current: MainTab,
    onSelect: (MainTab) -> Unit,
    highlighted: Boolean = false
) {
    val isSelected = current == tab
    val showBox = highlighted || isSelected

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (showBox) Modifier.background(Color(0xFFEDE7F6)) else Modifier
            )
            .clickable { onSelect(tab) },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tab.name,
            tint = if (isSelected || highlighted) Color(0xFF8E54E9) else Color(0xFF9E9E9E)
        )
    }
}
