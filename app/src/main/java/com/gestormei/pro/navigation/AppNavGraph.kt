package com.gestormei.pro.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth

import com.gestormei.pro.ui.screens.LoginScreen
import com.gestormei.pro.ui.auth.RegisterScreen
import com.gestormei.pro.ui.charts.ChartsScreen
import com.gestormei.pro.ui.clients.AddClientScreen
import com.gestormei.pro.ui.clients.ClientDetailScreen
import com.gestormei.pro.ui.clients.ClientListScreen
import com.gestormei.pro.ui.dashboard.DashboardScreen
import com.gestormei.pro.ui.financial.AddExpenseScreen
import com.gestormei.pro.ui.financial.AddRevenueScreen
import com.gestormei.pro.ui.transactions.AddTransactionScreen

import com.gestormei.pro.ui.dashboard.DashboardViewModel

import com.gestormei.pro.ui.services.ServiceListScreen
import com.gestormei.pro.ui.services.AddServiceScreen
import com.gestormei.pro.ui.services.ServiceDetailScreen

import androidx.navigation.navArgument
import com.gestormei.pro.ui.services.CreateRevenueScreen
import com.gestormei.pro.ui.attendance.AttendanceScreen

import com.gestormei.pro.ui.reports.ReportsScreen

import com.gestormei.pro.navigation.AiRoutes
import com.gestormei.pro.ui.ai.AiHubScreen

import com.gestormei.pro.ui.ai.AiProfitCalculatorScreen
import com.gestormei.pro.ui.ai.AiServiceDescriptionScreen
import com.gestormei.pro.ui.ai.AiClientMessageScreen
import com.gestormei.pro.ui.ai.AiPriceSuggestionSmartScreen
import com.gestormei.pro.ui.pro.ProPaywallScreen

@Composable
fun AppNavGraph() {

    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    val startDestination =
        if (auth.currentUser != null) "dashboard" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable("login") {
            LoginScreen(navController)
        }

        composable("register") {
            RegisterScreen(navController)
        }

        composable("dashboard") {
            val dashboardViewModel: DashboardViewModel = viewModel()
            DashboardScreen(
                navController = navController,
                viewModel = dashboardViewModel
            )
        }

        // ✅ Agora aceita clientId opcional
        composable(
            route = "add_revenue?clientId={clientId}",
            arguments = listOf(navArgument("clientId") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId") ?: ""
            AddRevenueScreen(navController = navController, clientId = clientId)
        }

        composable(
            route = "add_expense?clientId={clientId}",
            arguments = listOf(navArgument("clientId") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId") ?: ""
            AddExpenseScreen(navController = navController, clientId = clientId)
        }

        composable("addTransaction") {
            AddTransactionScreen(navController)
        }

        composable("charts") {
            ChartsScreen(navController)
        }

        composable("clients") {
            ClientListScreen(navController)
        }

        composable("add_client") {
            AddClientScreen(navController)
        }

        // ✅ NOVO: detalhe do cliente + histórico
        composable(
            route = "client_detail/{clientId}",
            arguments = listOf(navArgument("clientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId") ?: ""
            ClientDetailScreen(navController = navController, clientId = clientId)
        }

        composable("services") {
            ServiceListScreen(navController)
        }

        composable("add_service") {
            AddServiceScreen(navController)
        }

        composable(
            route = "service_detail/{serviceId}",
            arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getString("serviceId") ?: ""
            ServiceDetailScreen(navController, serviceId)
        }

        composable(
            route = "create_revenue?clientId={clientId}&serviceId={serviceId}",
            arguments = listOf(
                navArgument("clientId") { type = NavType.StringType; defaultValue = "" },
                navArgument("serviceId") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId") ?: ""
            val serviceId = backStackEntry.arguments?.getString("serviceId") ?: ""
            CreateRevenueScreen(
                navController = navController,
                preselectedClientId = clientId,
                preselectedServiceId = serviceId
            )
        }

        composable("attendance") {
            AttendanceScreen(navController)
        }

        composable("reports") { ReportsScreen(navController) }

        // IA
        composable(route = AiRoutes.AiHub) {
            AiHubScreen(
                onBack = { navController.popBackStack() },
                onOpen = { route: String -> navController.navigate(route) }
            )
        }

        composable(route = AiRoutes.PriceSuggestion) {
            AiPriceSuggestionSmartScreen(onBack = { navController.popBackStack() })
        }

        composable(route = AiRoutes.ProfitCalculator) {
            AiProfitCalculatorScreen(onBack = { navController.popBackStack() })
        }

        composable(route = AiRoutes.ServiceDescription) {
            AiServiceDescriptionScreen(onBack = { navController.popBackStack() })
        }

        composable(route = AiRoutes.ClientMessage) {
            AiClientMessageScreen(onBack = { navController.popBackStack() })
        }

        composable(AiRoutes.PriceSuggestionSmart) {
            AiPriceSuggestionSmartScreen(onBack = { navController.popBackStack() })
        }

        composable("pro_paywall") {
            ProPaywallScreen(navController)
        }

    }

}