package com.unifinanzas.mobile.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.unifinanzas.mobile.di.AppContainer
import com.unifinanzas.mobile.di.GenericViewModelFactory
import com.unifinanzas.mobile.ui.screens.dashboard.DashboardScreen
import com.unifinanzas.mobile.ui.screens.dashboard.DashboardViewModel
import com.unifinanzas.mobile.ui.screens.goals.GoalDetailScreen
import com.unifinanzas.mobile.ui.screens.goals.GoalDetailViewModel
import com.unifinanzas.mobile.ui.screens.goals.GoalsScreen
import com.unifinanzas.mobile.ui.screens.goals.GoalsViewModel
import com.unifinanzas.mobile.ui.screens.login.LoginScreen
import com.unifinanzas.mobile.ui.screens.login.LoginViewModel
import com.unifinanzas.mobile.ui.screens.onboarding.NameOnboardingScreen
import com.unifinanzas.mobile.ui.screens.onboarding.NameOnboardingViewModel
import com.unifinanzas.mobile.ui.screens.transactions.TransactionsScreen
import com.unifinanzas.mobile.ui.screens.transactions.TransactionsViewModel
import com.unifinanzas.mobile.ui.theme.AccentMint
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(Screen.Dashboard.route, "Inicio", Icons.Default.Home),
    BottomTab(Screen.Transactions.route, "Movimientos", Icons.Default.AccountBalanceWallet),
    BottomTab(Screen.Goals.route, "Metas", Icons.Default.Flag)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniFinanzasNavGraph(
    container: AppContainer,
    pendingAuthCode: String?,
    onAuthCodeConsumed: () -> Unit
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    // Tiny, fast local read (DataStore) — simplified on purpose for this app's size;
    // a larger app would show a splash state instead of blocking briefly here.
    val startDestination = remember {
        runBlocking {
            when {
                !container.authRepository.isLoggedIn() -> Screen.Login.route
                container.tokenStore.getDisplayNameOnce().isNullOrBlank() -> Screen.NameOnboarding.route
                else -> Screen.Dashboard.route
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentMint,
                                selectedTextColor = AccentMint,
                                indicatorColor = AccentMint.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModelFactory = GenericViewModelFactory { LoginViewModel(container.authRepository) },
                    pendingAuthCode = pendingAuthCode,
                    onAuthCodeConsumed = onAuthCodeConsumed,
                    onLoginSuccess = {
                        scope.launch {
                            val hasName = !container.tokenStore.getDisplayNameOnce().isNullOrBlank()
                            val destination = if (hasName) Screen.Dashboard.route else Screen.NameOnboarding.route
                            navController.navigate(destination) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Screen.NameOnboarding.route) {
                NameOnboardingScreen(
                    viewModelFactory = GenericViewModelFactory { NameOnboardingViewModel(container.tokenStore) },
                    onDone = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.NameOnboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModelFactory = GenericViewModelFactory {
                        DashboardViewModel(container.tokenStore, container.userRepository, container.transactionRepository, container.goalRepository)
                    },
                    onGoalClick = { goalId -> navController.navigate(Screen.GoalDetail.createRoute(goalId)) },
                    onLogout = {
                        scope.launch {
                            container.authRepository.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Screen.Transactions.route) {
                TransactionsScreen(
                    viewModelFactory = GenericViewModelFactory { TransactionsViewModel(container.transactionRepository) }
                )
            }

            composable(Screen.Goals.route) {
                GoalsScreen(
                    viewModelFactory = GenericViewModelFactory { GoalsViewModel(container.goalRepository) },
                    onGoalClick = { goalId -> navController.navigate(Screen.GoalDetail.createRoute(goalId)) }
                )
            }

            composable(
                route = Screen.GoalDetail.route,
                arguments = listOf(navArgument("goalId") { type = NavType.LongType })
            ) { entry ->
                val goalId = entry.arguments?.getLong("goalId") ?: 0L
                GoalDetailScreen(
                    viewModelFactory = GenericViewModelFactory {
                        GoalDetailViewModel(goalId, container.goalRepository, container.transactionRepository)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
