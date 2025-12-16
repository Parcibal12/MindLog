package com.example.mindlog.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.mindlog.ui.theme.TealPrimary
import com.example.mindlog.ui.theme.White
import com.example.mindlog.viewmodel.MainViewModel

@Composable
fun MindLogApp(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf("login") }

    if (currentScreen == "login") {
        LoginScreen(onLoginSuccess = { currentScreen = "dashboard" })
    } else {
        Scaffold(
            bottomBar = {
                if (currentScreen == "dashboard" || currentScreen == "reports" || currentScreen == "profile") {
                    BottomNavigationBar(
                        currentScreen = currentScreen,
                        onNavigate = { screen -> currentScreen = screen }
                    )
                }
            },
            floatingActionButton = {
                if (currentScreen == "dashboard") {
                    FloatingActionButton(
                        onClick = { currentScreen = "editor" },
                        containerColor = TealPrimary,
                        contentColor = White,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Nueva Nota")
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (currentScreen) {
                    "dashboard" -> DashboardScreen(viewModel)
                    "editor" -> EditorScreen(
                        viewModel = viewModel,
                        onNext = { currentScreen = "tagging" },
                        onBack = { currentScreen = "dashboard" }
                    )
                    "tagging" -> TaggingScreen(
                        viewModel = viewModel,
                        onFinish = { currentScreen = "dashboard" },
                        onBack = { currentScreen = "editor" }
                    )
                    "reports" -> ReportsScreen(viewModel)
                    "profile" -> ProfileScreen(viewModel)
                }
            }
        }
    }
}