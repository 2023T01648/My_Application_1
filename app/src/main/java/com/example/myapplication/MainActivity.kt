package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.myapplication.ui.theme.MyApplicationTheme

/** Top level navigation destinations for the whole app. */
private sealed class Screen {
    object Welcome : Screen()
    object Form : Screen()
    data class Main(val tab: MainTab) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                val appState = remember { BmiAppState() }
                var screen by remember { mutableStateOf<Screen>(Screen.Welcome) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    when (val current = screen) {
                        is Screen.Welcome -> WelcomeScreen(
                            onGetStartedClick = { screen = Screen.Form }
                        )

                        is Screen.Form -> BMIScreen(
                            appState = appState,
                            onSaved = { screen = Screen.Main(MainTab.HOME) }
                        )

                        is Screen.Main -> MainContainer(
                            appState = appState,
                            initialTab = current.tab,
                            onAddNewProfile = { screen = Screen.Form }
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun MainContainer(
    appState: BmiAppState,
    initialTab: MainTab,
    onAddNewProfile: () -> Unit
) {
    var tab by remember { mutableStateOf(initialTab) }

    Scaffold(
        bottomBar = { BottomNavBar(current = tab, onSelect = { tab = it }) }
    ) { padding ->
        Surface(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            when (tab) {
                MainTab.HOME -> HomeScreen(appState = appState, onAddNewProfile = onAddNewProfile)
                MainTab.STATS -> StatsScreen(appState = appState)
                MainTab.ADD -> AddWeightScreen(appState = appState, onDone = { tab = MainTab.HOME })
                MainTab.PROFILE -> ProfileScreen(appState = appState, onAddNew = onAddNewProfile)
                MainTab.SETTINGS -> SettingsScreen(appState = appState)
            }
        }
    }
}
