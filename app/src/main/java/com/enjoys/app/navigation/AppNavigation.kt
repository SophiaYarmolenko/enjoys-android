package com.enjoys.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.enjoys.app.R
import com.enjoys.app.ui.screens.*
import com.enjoys.app.ui.theme.Coral
import com.enjoys.app.ui.theme.Dark
import com.enjoys.app.ui.theme.TextMuted

sealed class Screen(val route: String, val label: String) {
    data object Home : Screen("home", "Home")
    data object Search : Screen("search", "Search")
    data object Favorites : Screen("favorites", "Favorites")
    data object Account : Screen("account", "Account")
    data object Restaurant : Screen("restaurant/{id}", "Restaurant") {
        fun createRoute(id: String) = "restaurant/$id"
    }
    data object Menu : Screen("menu/{id}", "Menu") {
        fun createRoute(id: String) = "menu/$id"
    }
    data object QrCode : Screen("qrcode/{cardType}", "QR Code") {
        fun createRoute(cardType: String) = "qrcode/$cardType"
    }
}

val bottomNavItems = listOf(Screen.Home, Screen.Search, Screen.Favorites, Screen.Account)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavItems.any { currentDestination?.route == it.route }

    Scaffold(
        containerColor = Color(0xFFFAF1E8),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        val labelText = when (screen) {
                            Screen.Home -> stringResource(R.string.tab_home)
                            Screen.Search -> stringResource(R.string.tab_search)
                            Screen.Favorites -> stringResource(R.string.tab_favorites)
                            Screen.Account -> stringResource(R.string.tab_account)
                            else -> screen.label
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                val icon: ImageVector = when (screen) {
                                    Screen.Home -> Icons.Outlined.Home
                                    Screen.Search -> Icons.Outlined.Search
                                    Screen.Favorites -> Icons.Outlined.FavoriteBorder
                                    else -> Icons.Outlined.Person
                                }
                                Icon(icon, contentDescription = labelText)
                            },
                            label = { Text(labelText, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Coral,
                                selectedTextColor = Coral,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = Color(0x1AF4574D),
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Search.route) { SearchScreen(navController) }
            composable(Screen.Favorites.route) { FavoritesScreen(navController) }
            composable(Screen.Account.route) { AccountScreen() }
            composable(
                Screen.Restaurant.route,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                RestaurantScreen(entry.arguments?.getString("id") ?: "", navController)
            }
            composable(
                Screen.Menu.route,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                MenuScreen(entry.arguments?.getString("id") ?: "", navController)
            }
            composable(
                Screen.QrCode.route,
                arguments = listOf(navArgument("cardType") { type = NavType.StringType })
            ) { entry ->
                QrCodeScreen(entry.arguments?.getString("cardType") ?: "MEMBER", navController)
            }
        }
    }
}
