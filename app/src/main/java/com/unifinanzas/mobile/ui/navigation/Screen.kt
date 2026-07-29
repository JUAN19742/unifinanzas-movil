package com.unifinanzas.mobile.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object NameOnboarding : Screen("name_onboarding")
    data object Dashboard : Screen("dashboard")
    data object Transactions : Screen("transactions")
    data object Goals : Screen("goals")
    data object GoalDetail : Screen("goals/{goalId}") {
        fun createRoute(goalId: Long) = "goals/$goalId"
    }
}
