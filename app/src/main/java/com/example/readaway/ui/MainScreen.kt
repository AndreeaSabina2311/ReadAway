package com.example.readaway.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.readaway.navigation.ReadAwayNavGraph
import com.example.readaway.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material.icons.rounded.Person

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    val navItems = listOf(
        BottomNavItem("Acasă", Screen.Home.route, Icons.Rounded.Home),
        BottomNavItem("Bibliotecă", Screen.Library.route, Icons.AutoMirrored.Rounded.LibraryBooks),
        BottomNavItem("Recomandări", Screen.Recommendations.route, Icons.Rounded.AutoAwesome),
        BottomNavItem("Obiective", Screen.StatsAndGoals.route, Icons.Rounded.BarChart),
        BottomNavItem("Profil", Screen.Profile.route, Icons.Rounded.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) Screen.Home.route else Screen.Login.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            val isLibraryWithFilter = currentRoute?.startsWith("library?filter=") == true
            val isRatingHistory = currentRoute == Screen.RatingHistory.route
            val showBottomBar = navItems.any { it.route == currentRoute } || currentRoute == Screen.CameraScanner.route || isLibraryWithFilter || isRatingHistory
            if (showBottomBar) {
                NavigationBar {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route || (item.route == Screen.Library.route && isLibraryWithFilter)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    if (item.route == Screen.Home.route) {
                                        navController.popBackStack(Screen.Home.route, inclusive = false)
                                    } else {
                                        navController.navigate(item.route) {
                                            popUpTo(Screen.Home.route) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            },
                            icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                            label = { Text(text = item.title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        ReadAwayNavGraph(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
