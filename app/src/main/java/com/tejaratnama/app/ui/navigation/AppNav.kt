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
import com.tejaratnama.app.data.repository.TransactionRepository
import com.tejaratnama.app.ui.components.HeritageBackground
import com.tejaratnama.app.ui.components.TopBar
import com.tejaratnama.app.ui.screens.AccountScreen
import com.tejaratnama.app.ui.screens.CategoriesScreen
import com.tejaratnama.app.ui.screens.DealHubScreen
import com.tejaratnama.app.ui.screens.DealRegisterScreen
import com.tejaratnama.app.ui.screens.DealTrackScreen
import com.tejaratnama.app.ui.screens.HelpScreen
import com.tejaratnama.app.ui.screens.AlertsScreen
import com.tejaratnama.app.ui.screens.FavoritesScreen
import com.tejaratnama.app.ui.screens.HomeScreen
import com.tejaratnama.app.ui.screens.LoginScreen
import com.tejaratnama.app.ui.screens.MenuScreen
import com.tejaratnama.app.ui.screens.MerchantsScreen
import com.tejaratnama.app.ui.screens.RegisterScreen
import com.tejaratnama.app.ui.screens.TransitScreen
import com.tejaratnama.app.ui.screens.TrustScreen
import com.tejaratnama.app.ui.screens.OrgFacilitationScreen
import com.tejaratnama.app.ui.screens.OpportunitiesScreen
import com.tejaratnama.app.ui.screens.PriceDashboardScreen
import com.tejaratnama.app.ui.screens.ProductDetailScreen
import com.tejaratnama.app.ui.screens.ProductsScreen
import com.tejaratnama.app.ui.screens.SafeDealScreen
import com.tejaratnama.app.ui.screens.SearchWizardScreen

@Composable
fun AppRoot(
    repo: MarketRepository,
    txRepo: TransactionRepository,
    lang: String,
    onLanguageChange: (String) -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    HeritageBackground {
        Scaffold(
            topBar = {
                TopBar(
                    title = stringResource(R.string.title),
                    lang = lang,
                    onLanguageChange = onLanguageChange,
                    onHelpClick = { navController.navigate("help") },
                    onMenuClick = { navController.navigate("menu") }
                )
            },
            bottomBar = {
                NavigationBar {
                    BottomItem(navController, R.string.nav_home, "home", currentRoute)
                    BottomItem(navController, R.string.nav_categories, "categories", currentRoute)
                    BottomItem(navController, R.string.nav_opportunities, "opportunities", currentRoute)
                    BottomItem(navController, R.string.nav_deal, "deal", currentRoute)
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
                composable("deal") {
                    DealHubScreen(
                        txRepo = txRepo,
                        lang = lang,
                        onRegister = { navController.navigate("deal_register") },
                        onTrack = { navController.navigate("deal_track") },
                        onSafeDeal = { navController.navigate("safe_deal") },
                        onOrg = { navController.navigate("org_facilitation") },
                        onWizard = { navController.navigate("search_wizard") },
                        onDashboard = { navController.navigate("price_dashboard") }
                    )
                }
                composable("deal_register") {
                    DealRegisterScreen(txRepo = txRepo, lang = lang, onDone = { navController.popBackStack() })
                }
                composable("deal_track") {
                    DealTrackScreen(txRepo = txRepo, lang = lang)
                }
                composable("safe_deal") {
                    SafeDealScreen(lang = lang)
                }
                if (com.tejaratnama.app.config.OrgConfig.ORG_ENABLED) {
                    composable("org_facilitation") {
                        OrgFacilitationScreen(lang = lang)
                    }
                }
                composable("search_wizard") {
                    SearchWizardScreen(repo = repo, lang = lang)
                }
                composable("price_dashboard") {
                    PriceDashboardScreen(repo = repo, lang = lang)
                }
                composable("help") {
                    HelpScreen(lang = lang)
                }
                composable("menu") {
                    MenuScreen(lang = lang, onNavigate = { route -> navController.navigate(route) { launchSingleTop = true } })
                }
                composable("merchants") { MerchantsScreen(lang = lang) }
                composable("transit") { TransitScreen(lang = lang) }
                composable("trust") { TrustScreen(lang = lang) }
                composable("alerts") { AlertsScreen(lang = lang) }
                composable("favorites") { FavoritesScreen(lang = lang) }
                composable("login") { LoginScreen(lang = lang, onLogin = {}) }
                composable("register") { RegisterScreen(lang = lang) }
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
        icon = { Text(text = "\u2022") }
    )
}