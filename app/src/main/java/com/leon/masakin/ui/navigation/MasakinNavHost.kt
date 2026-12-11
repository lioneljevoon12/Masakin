package com.leon.masakin.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.leon.masakin.R
import com.leon.masakin.ui.screens.cook.CookScreen
import com.leon.masakin.ui.screens.detail.DetailScreen
import com.leon.masakin.ui.screens.pantry.PantryScreen
import com.leon.masakin.ui.screens.recipes.RecipesScreen
import com.leon.masakin.ui.screens.planner.PlannerScreen
import com.leon.masakin.ui.screens.scan.ScanScreen
import com.leon.masakin.ui.screens.shopping.ShoppingScreen
import com.leon.masakin.util.appContainer

/** Akar UI: menunggu seed selesai, lalu menampilkan navigasi. */
@Composable
fun MasakinRoot() {
    val isReady by LocalContext.current.appContainer.isReady.collectAsState()
    if (isReady) {
        MasakinNavHost()
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Text(stringResource(R.string.loading_recipes), Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
fun MasakinNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val showBottomBar = TopLevelDestination.entries.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        // Setiap layar mengurus inset-nya sendiri (edge-to-edge).
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) NavigationBar {
                TopLevelDestination.entries.forEach { tab ->
                    val label = stringResource(tab.labelRes)
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                        onClick = { navController.navigateToTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.RECIPES,
            modifier = Modifier.padding(innerPadding),
            // Transisi halus: layar baru memudar masuk sambil bergeser sedikit.
            enterTransition = { fadeIn(tween(250)) + slideInHorizontally(tween(250)) { it / 12 } },
            exitTransition = { fadeOut(tween(150)) },
            popEnterTransition = { fadeIn(tween(250)) },
            popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(250)) { it / 12 } },
        ) {
            composable(Routes.RECIPES) {
                RecipesScreen(onRecipeClick = { navController.navigate(Routes.detail(it)) })
            }
            composable(Routes.PANTRY) {
                PantryScreen(
                    onRecipeClick = { navController.navigate(Routes.detail(it)) },
                    onScan = { navController.navigate(Routes.SCAN) },
                )
            }
            composable(Routes.SCAN) { ScanScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.SHOPPING) {
                ShoppingScreen(onOpenPlanner = { navController.navigate(Routes.PLANNER) })
            }
            composable(Routes.PLANNER) { PlannerScreen(onBack = { navController.popBackStack() }) }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument(Routes.DETAIL_ARG) { type = NavType.LongType }),
            ) { entry ->
                DetailScreen(
                    recipeId = entry.arguments?.getLong(Routes.DETAIL_ARG) ?: 0L,
                    onBack = { navController.popBackStack() },
                    onStartCooking = { navController.navigate(Routes.cook(it)) },
                    onOpenShopping = { navController.navigateToTab(Routes.SHOPPING) },
                )
            }
            composable(
                route = Routes.COOK,
                arguments = listOf(navArgument(Routes.DETAIL_ARG) { type = NavType.LongType }),
            ) { entry ->
                CookScreen(
                    recipeId = entry.arguments?.getLong(Routes.DETAIL_ARG) ?: 0L,
                    onExit = { navController.popBackStack() },
                )
            }
        }
    }
}

/** Pindah ke tab level atas dengan menyimpan dan memulihkan state tab, seperti bottom bar. */
private fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
