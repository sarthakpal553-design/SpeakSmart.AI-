package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CoachAdminConsoleScreen
import com.example.ui.screens.CoachDashboardScreen
import com.example.ui.screens.CoachLoginScreen
import com.example.ui.screens.CoachSessionDetailScreen
import com.example.ui.screens.CoachSessionScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CoachViewModel
import com.example.ui.viewmodel.CoachViewModel.AppScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CoachViewModel = viewModel()
            val darkModeState by viewModel.darkModeOverride.collectAsState()
            val isDark = darkModeState ?: isSystemInDarkTheme()

            MyApplicationTheme(darkTheme = isDark) {
                MainAppContent(viewModel = viewModel, isDark = isDark)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: CoachViewModel, isDark: Boolean) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        if (!isLoggedIn) {
            CoachLoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { /* success */ },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            when (val screen = currentScreen) {
                is AppScreen.Dashboard -> {
                    CoachDashboardScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                is AppScreen.AdminConsole -> {
                    CoachAdminConsoleScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(AppScreen.Dashboard) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                is AppScreen.Session -> {
                    CoachSessionScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(AppScreen.Dashboard) }
                    )
                }
                is AppScreen.SessionDetail -> {
                    CoachSessionDetailScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(AppScreen.Dashboard) }
                    )
                }
            }
        }
    }
}
