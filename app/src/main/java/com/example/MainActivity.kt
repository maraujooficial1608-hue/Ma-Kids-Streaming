package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MAStreamingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MAStreamingTheme {
                val viewModel: MainViewModel = viewModel()
                
                AppNavigationWrapper(viewModel = viewModel) { innerPadding ->
                    when (viewModel.currentScreen) {
                        Screen.Splash -> SplashScreen(viewModel = viewModel)
                        Screen.Login -> LoginScreen(viewModel = viewModel)
                        Screen.Register -> RegisterScreen(viewModel = viewModel)
                        Screen.ForgotPassword -> ForgotPasswordScreen(viewModel = viewModel)
                        Screen.Home -> HomeScreen(viewModel = viewModel, innerPadding = innerPadding)
                        Screen.Categories -> CategoriesScreen(viewModel = viewModel, innerPadding = innerPadding)
                        Screen.Search -> SearchScreen(viewModel = viewModel, innerPadding = innerPadding)
                        Screen.Favorites -> FavoritesScreen(viewModel = viewModel, innerPadding = innerPadding)
                        Screen.Profile -> ProfileScreen(viewModel = viewModel, innerPadding = innerPadding)
                        Screen.Settings -> SettingsScreen(viewModel = viewModel, innerPadding = innerPadding)
                        Screen.VideoDetails -> VideoDetailsScreen(viewModel = viewModel, innerPadding = innerPadding)
                        Screen.VideoPlayer -> PlayerScreen(viewModel = viewModel)
                        Screen.AdminDashboard -> AdminDashboardScreen(viewModel = viewModel, innerPadding = innerPadding)
                    }
                }
            }
        }
    }
}
