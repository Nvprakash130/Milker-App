package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.presentation.screens.calendar.CalendarScreen
import com.example.presentation.screens.calendar.CalendarViewModel
import com.example.presentation.screens.home.HomeScreen
import com.example.presentation.screens.home.HomeViewModel
import com.example.presentation.screens.invoice.InvoiceScreen
import com.example.presentation.screens.onboarding.OnboardingScreen
import com.example.presentation.screens.report.ReportScreen
import com.example.presentation.screens.report.ReportViewModel
import com.example.presentation.screens.settings.SettingsScreen
import com.example.presentation.screens.settings.SettingsViewModel
import com.example.presentation.screens.splash.SplashScreen
import com.example.presentation.screens.voice.VoiceScreen
import com.example.presentation.screens.voice.VoiceViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (applicationContext as MilkerApplication).container

        setContent {
            // Instantiate ViewModels using container factories
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(appContainer.repository)
            )
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModel.Factory(appContainer.repository)
            )
            val voiceViewModel: VoiceViewModel = viewModel(
                factory = VoiceViewModel.Factory(appContainer.repository, appContainer.parseVoiceCommandUseCase)
            )
            val reportViewModel: ReportViewModel = viewModel(
                factory = ReportViewModel.Factory(appContainer.repository)
            )
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory(appContainer.repository)
            )

            // Dynamic User Preference Dark Theme Observation
            val settings by settingsViewModel.settings.collectAsState()

            MyApplicationTheme(darkTheme = settings.darkModeEnabled) {
                val navController = rememberNavController()
                
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            SplashScreen(navController = navController)
                        }
                        composable("onboarding") {
                            OnboardingScreen(navController = navController)
                        }
                        composable("home") {
                            HomeScreen(navController = navController, viewModel = homeViewModel)
                        }
                        composable("calendar") {
                            CalendarScreen(navController = navController, viewModel = calendarViewModel)
                        }
                        composable("report") {
                            ReportScreen(navController = navController, viewModel = reportViewModel)
                        }
                        composable(
                            route = "invoice/{month}",
                            arguments = listOf(navArgument("month") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val month = backStackEntry.arguments?.getString("month") ?: ""
                            InvoiceScreen(navController = navController, month = month)
                        }
                        composable("voice") {
                            VoiceScreen(navController = navController, viewModel = voiceViewModel)
                        }
                        composable("settings") {
                            SettingsScreen(navController = navController, viewModel = settingsViewModel)
                        }
                    }
                }
            }
        }
    }
}
