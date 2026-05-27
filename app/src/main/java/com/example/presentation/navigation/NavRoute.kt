package com.example.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavRoute(val route: String, val label: String, val icon: ImageVector) {
    object Home : NavRoute("home", "Home", Icons.Rounded.Home)
    object Calendar : NavRoute("calendar", "Calendar", Icons.Rounded.CalendarMonth)
    object Reports : NavRoute("report", "Reports", Icons.Rounded.BarChart)
    object Settings : NavRoute("settings", "Settings", Icons.Rounded.Settings)
}
