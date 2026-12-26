package com.tejaratnama.app.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tejaratnama.app.R
import com.tejaratnama.app.data.repository.MarketRepository
import com.tejaratnama.app.ui.components.HeritageBackground
import com.tejaratnama.app.ui.components.TopBar
import com.tejaratnama.app.ui.screens.AccountScreen
import com.tejaratnama.app.ui.screens.CategoriesScreen
import com.tejaratnama.app.ui.screens.HomeScreen
import com.tejaratnama.app.ui.screens.OpportunitiesScreen
import com.tejaratnama.app.ui.screens.ProductDetailScreen
import com.tejaratnama.app.ui.screens.ProductsScreen

@Composable
fun AppRoot(
    repo: MarketRepository,
    lang: String,
    onLanguageChange: (String) -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    HeritageBackground {
        Scaffold(
            topBar = {
                TopBar(title = stringResource(R.string.title), lang = lang, onLanguageChange = onLanguageChange)
            },
            bottomBar = {
                NavigationBar {
                    BottomItem(navController, R.string.nav_home, "home", currentRoute)
                    BottomItem(navController, R.string.nav_categories, "categories", currentRoute)
                    BottomItem(navController, R.string.nav_opportunities, "opportunities", currentRoute)
                    BottomItem(navController, R.string.nav_account, "account", currentRoute)
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(padding)
            ) {
                composable("home") {
                    HomeScreen(
                        repo = repo,
                        lang = lang,
                        onCategoryClick = { navController.navigate("products/$it") },
                        onProductClick = { navController.navigate("product/$it") },
                        onViewAllOpportunities = { navController.navigate("opportunities") }
                    )
                }
                composable("categories") {
                    CategoriesScreen(repo = repo, lang = lang, onCategoryClick = { navController.navigate("products/$it") })
                }
                composable(
                    route = "products/{categoryId}",
                    arguments = listOf(navArgument("categoryId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val categoryId = backStackEntry.arguments?.getInt("categoryId") ?: 0
                    ProductsScreen(repo = repo, lang = lang, categoryId = categoryId, onProductClick = { navController.navigate("product/$it") })
                }
                composable(
                    route = "product/{productId}",
                    arguments = listOf(navArgument("productId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val productId = backStackEntry.arguments?.getInt("productId") ?: 0
                    ProductDetailScreen(repo = repo, lang = lang, productId = productId)
                }
                composable("opportunities") {
                    OpportunitiesScreen(repo = repo, lang = lang)
                }
                composable("account") {
                    AccountScreen(lang = lang, onLanguageChange = onLanguageChange)
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomItem(
    navController: NavHostController,
    labelRes: Int,
    route: String,
    currentRoute: String?
) {
    NavigationBarItem(
        selected = currentRoute == route,
        onClick = { navController.navigate(route) { launchSingleTop = true } },
        label = { Text(text = stringResource(labelRes)) },
        icon = { Text(text = "•") }
    )
}
