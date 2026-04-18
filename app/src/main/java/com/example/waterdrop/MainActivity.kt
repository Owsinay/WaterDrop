package com.example.waterdrop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.waterdrop.data.local.WaterDatabase
import com.example.waterdrop.data.repository.AuthRepository
import com.example.waterdrop.data.repository.UserRepository
import com.example.waterdrop.data.repository.WaterRepository
import com.example.waterdrop.ui.auth.AuthState
import com.example.waterdrop.ui.auth.AuthViewModel
import com.example.waterdrop.ui.auth.EditProfileScreen
import com.example.waterdrop.ui.auth.LoginScreen
import com.example.waterdrop.ui.auth.LogoutSuccessScreen
import com.example.waterdrop.ui.auth.ProfileScreen
import com.example.waterdrop.ui.auth.RegisterScreen
import com.example.waterdrop.ui.auth.WelcomeScreen
import com.example.waterdrop.ui.friends.FriendsScreen
import com.example.waterdrop.ui.friends.FriendsViewModel
import com.example.waterdrop.ui.home.HomeScreen
import com.example.waterdrop.ui.home.HomeViewModel
import com.example.waterdrop.ui.map.MapScreen
import com.example.waterdrop.ui.navigation.Screen
import com.example.waterdrop.ui.settings.SettingsScreen
import com.example.waterdrop.ui.theme.WaterdropTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        val db = Room.databaseBuilder(
            applicationContext,
            WaterDatabase::class.java, "water-db"
        ).fallbackToDestructiveMigration().build()
        
        val waterRepo = WaterRepository(db.waterIntakeDao())
        val authRepo = AuthRepository(FirebaseAuth.getInstance())
        val databaseUrl = "https://waterdrop-2cbe8-default-rtdb.europe-west1.firebasedatabase.app"
        val firebaseDatabase = FirebaseDatabase.getInstance(databaseUrl)
        val userRepo = UserRepository(firebaseDatabase)
        
        val authViewModel = AuthViewModel(authRepo, userRepo)

        enableEdgeToEdge()
        setContent {
            WaterdropTheme {
                MainApp(authViewModel, waterRepo, userRepo)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    authViewModel: AuthViewModel,
    waterRepo: WaterRepository,
    userRepo: UserRepository
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Stable start destination to prevent NavHost reset on auth state change
    val startDestination = remember {
        if (authViewModel.currentUser != null) Screen.Home.route else Screen.Welcome.route
    }

    val isAuthScreen = currentRoute == Screen.Login.route || 
                       currentRoute == Screen.Register.route || 
                       currentRoute == Screen.Welcome.route ||
                       currentRoute == Screen.LogoutSuccess.route
    val showBars = !isAuthScreen && currentRoute != null

    Scaffold(
        topBar = {
            if (showBars) {
                CenterAlignedTopAppBar(
                    title = { Text("WaterDrop") },
                    actions = {
                        IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBars) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Home") },
                        selected = currentRoute == Screen.Home.route,
                        onClick = { 
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        label = { Text("Map") },
                        selected = currentRoute == Screen.Map.route,
                        onClick = { navController.navigate(Screen.Map.route) }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        label = { Text("Community") },
                        selected = currentRoute == Screen.Community.route,
                        onClick = { navController.navigate(Screen.Community.route) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Login.route) {
                // Ensure auth state is reset when coming back to login
                LaunchedEffect(Unit) {
                    if (authViewModel.authState.value !is AuthState.Idle) {
                        authViewModel.clearError()
                    }
                }
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onLoginSuccess = { 
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                val userId = authViewModel.currentUser?.uid ?: ""
                val homeViewModel = remember(userId) { HomeViewModel(userRepo, waterRepo, userId) }
                HomeScreen(viewModel = homeViewModel)
            }
            composable(Screen.Community.route) {
                val userId = authViewModel.currentUser?.uid ?: ""
                val friendsViewModel = remember(userId) { FriendsViewModel(userRepo, userId) }
                FriendsScreen(
                    viewModel = friendsViewModel,
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
                )
            }
            composable(Screen.Profile.route) {
                val userId = authViewModel.currentUser?.uid ?: ""
                val homeViewModel = remember(userId) { HomeViewModel(userRepo, waterRepo, userId) }
                ProfileScreen(
                    viewModel = homeViewModel,
                    onBack = { navController.popBackStack() },
                    onEditClick = { navController.navigate(Screen.EditProfile.route) }
                )
            }
            composable(Screen.EditProfile.route) {
                val userId = authViewModel.currentUser?.uid ?: ""
                val homeViewModel = remember(userId) { HomeViewModel(userRepo, waterRepo, userId) }
                EditProfileScreen(
                    viewModel = homeViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        navController.navigate(Screen.LogoutSuccess.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable(Screen.LogoutSuccess.route) {
                LogoutSuccessScreen(
                    onConfirm = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable(Screen.Map.route) {
                MapScreen()
            }
        }
    }
}
