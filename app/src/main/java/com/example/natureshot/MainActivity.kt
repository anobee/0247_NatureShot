package com.example.natureshot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.natureshot.data.model.UserRole
import com.example.natureshot.data.repository.NatureShotRepository
import com.example.natureshot.ui.navigation.Screen
import com.example.natureshot.ui.screens.admin.AdminScreen
import com.example.natureshot.ui.screens.auth.LoginScreen
import com.example.natureshot.ui.screens.auth.RegisterScreen
import com.example.natureshot.ui.screens.detail.PhotoDetailScreen
import com.example.natureshot.ui.screens.favorites.FavoritesScreen
import com.example.natureshot.ui.screens.home.HomeScreen
import com.example.natureshot.ui.screens.profile.EditProfileScreen
import com.example.natureshot.ui.screens.profile.ProfileScreen
import com.example.natureshot.ui.screens.upload.EditPhotoScreen
import com.example.natureshot.ui.screens.upload.UploadPhotoScreen
import com.example.natureshot.ui.theme.NatureShotTheme
import com.example.natureshot.ui.viewmodel.AdminViewModel
import com.example.natureshot.ui.viewmodel.AuthViewModel
import com.example.natureshot.ui.viewmodel.PhotoViewModel

class MainActivity : ComponentActivity() {

    private val repository by lazy { NatureShotRepository(applicationContext) }

    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModel.Factory(repository)
    }

    private val photoViewModel: PhotoViewModel by viewModels {
        PhotoViewModel.Factory(repository)
    }

    private val adminViewModel: AdminViewModel by viewModels {
        AdminViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NatureShotTheme {
                NatureShotApp(
                    authViewModel = authViewModel,
                    photoViewModel = photoViewModel,
                    adminViewModel = adminViewModel
                )
            }
        }
    }
}

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun NatureShotApp(
    authViewModel: AuthViewModel,
    photoViewModel: PhotoViewModel,
    adminViewModel: AdminViewModel
) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val profileRoute = currentUser?.id?.let { Screen.Profile.createRoute(it) } ?: "profile/guest"

    val bottomNavItems = mutableListOf(
        BottomNavItem("Beranda", Screen.Home.route, Icons.Default.Home),
        BottomNavItem("Favorit", Screen.Favorites.route, Icons.Default.Favorite),
        BottomNavItem("Unggah", Screen.UploadPhoto.route, Icons.Default.AddCircle),
        BottomNavItem("Profil", profileRoute, Icons.Default.Person)
    )

    if (currentUser?.role == UserRole.ADMIN) {
        bottomNavItems.add(BottomNavItem("Admin", Screen.Admin.route, Icons.Default.Shield))
    }

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Favorites.route,
        Screen.UploadPhoto.route,
        Screen.Admin.route
    ) || (currentRoute?.startsWith("profile/") == true)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute == item.route ||
                                (item.route.startsWith("profile/") && currentRoute?.startsWith("profile/") == true)

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (item.route.startsWith("upload") && currentUser == null) {
                                    navController.navigate(Screen.Login.route)
                                } else {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Home Feed
            composable(Screen.Home.route) {
                HomeScreen(
                    photoViewModel = photoViewModel,
                    currentUser = currentUser,
                    onNavigateToPhotoDetail = { photoId ->
                        navController.navigate(Screen.PhotoDetail.createRoute(photoId))
                    },
                    onNavigateToUpload = {
                        if (currentUser != null) {
                            navController.navigate(Screen.UploadPhoto.route)
                        } else {
                            navController.navigate(Screen.Login.route)
                        }
                    }
                )
            }

            // Login
            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.popBackStack()
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            // Register
            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // Photo Detail
            composable(
                route = Screen.PhotoDetail.route,
                arguments = listOf(navArgument("photoId") { type = NavType.LongType })
            ) { backStackEntry ->
                val photoId = backStackEntry.arguments?.getLong("photoId") ?: 0L
                PhotoDetailScreen(
                    photoId = photoId,
                    photoViewModel = photoViewModel,
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditPhoto = { id ->
                        navController.navigate(Screen.EditPhoto.createRoute(id))
                    },
                    onNavigateToProfile = { userId ->
                        navController.navigate(Screen.Profile.createRoute(userId))
                    }
                )
            }

            // Upload Photo
            composable(Screen.UploadPhoto.route) {
                UploadPhotoScreen(
                    photoViewModel = photoViewModel,
                    currentUser = currentUser,
                    onNavigateBack = { navController.popBackStack() },
                    onUploadSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            // Edit Photo
            composable(
                route = Screen.EditPhoto.route,
                arguments = listOf(navArgument("photoId") { type = NavType.LongType })
            ) { backStackEntry ->
                val photoId = backStackEntry.arguments?.getLong("photoId") ?: 0L
                EditPhotoScreen(
                    photoId = photoId,
                    photoViewModel = photoViewModel,
                    currentUser = currentUser,
                    onNavigateBack = { navController.popBackStack() },
                    onEditSuccess = { navController.popBackStack() }
                )
            }

            // Favorites
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    photoViewModel = photoViewModel,
                    currentUser = currentUser,
                    onNavigateToPhotoDetail = { photoId ->
                        navController.navigate(Screen.PhotoDetail.createRoute(photoId))
                    }
                )
            }

            // Profile
            composable(
                route = Screen.Profile.route,
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userIdStr = backStackEntry.arguments?.getString("userId")
                val userId = userIdStr?.toLongOrNull()
                ProfileScreen(
                    userId = userId,
                    authViewModel = authViewModel,
                    photoViewModel = photoViewModel,
                    onNavigateToEditProfile = {
                        navController.navigate(Screen.EditProfile.route)
                    },
                    onNavigateToPhotoDetail = { photoId ->
                        navController.navigate(Screen.PhotoDetail.createRoute(photoId))
                    },
                    onLogout = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            // Edit Profile
            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onUpdateSuccess = { navController.popBackStack() }
                )
            }

            // Admin Dashboard
            composable(Screen.Admin.route) {
                AdminScreen(
                    adminViewModel = adminViewModel,
                    currentUser = currentUser
                )
            }
        }
    }
}
