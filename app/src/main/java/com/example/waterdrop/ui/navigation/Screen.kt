package com.example.waterdrop.ui.navigation

/**
 * Sealed class representing all screens in the application for navigation.
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Settings : Screen("settings")
    object Friends : Screen("friends")
    object Map : Screen("map")
}
