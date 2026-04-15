package com.example.waterdrop.ui.navigation

/**
 * Sealed class representing all screens in the application for navigation.
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Welcome : Screen("welcome")
    object Home : Screen("home")
    object Settings : Screen("settings")
    object Community : Screen("community")
    object Map : Screen("map")
    object LogoutSuccess : Screen("logout_success")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
}
