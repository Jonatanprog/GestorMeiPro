package com.gestormei.pro.ui.charts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.gestormei.pro.ui.dashboard.DashboardViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ChartsScreen(
    navController: NavHostController,
    viewModel: DashboardViewModel = viewModel()
) {

    val revenue by viewModel.revenue.collectAsState()
    val expense by viewModel.expense.collectAsState()
    val profit by viewModel.profit.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Gráficos Financeiros", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Receita: R$ %.2f".format(revenue))
                Text("Despesa: R$ %.2f".format(expense))
                Text("Lucro: R$ %.2f".format(profit))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voltar")
        }
    }
}