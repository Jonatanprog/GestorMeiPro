package com.gestormei.pro.ui.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.gestormei.pro.data.model.Transaction
import com.gestormei.pro.ui.clients.components.PaymentStatusBadge
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(
    navController: NavController,
    clientId: String,
    clientViewModel: ClientViewModel = viewModel(),
    financeViewModel: ClientFinanceViewModel = viewModel()
) {
    val clientState by clientViewModel.uiState.collectAsState()
    val financeState by financeViewModel.uiState.collectAsState()

    val client = clientState.clients.firstOrNull { it.id == clientId }

    LaunchedEffect(clientId) {
        financeViewModel.listenClientTransactions(clientId)
    }

    val nf = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364)
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(client?.name ?: "Cliente") },
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) { Text("Voltar") }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                if (client == null) {
                    Text("Cliente não encontrado.", color = MaterialTheme.colorScheme.error)
                    return@Column
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    client.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(6.dp))

                                val info = listOf(client.phone, client.email)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • ")

                                if (info.isNotBlank()) {
                                    Text(
                                        info,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            PaymentStatusBadge(status = client.paymentStatus)
                        }

                        if (client.notes.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(client.notes, style = MaterialTheme.typography.bodyMedium)
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = { clientViewModel.updatePaymentStatus(client, "PAID") }, label = { Text("Pago") })
                            AssistChip(onClick = { clientViewModel.updatePaymentStatus(client, "PENDING") }, label = { Text("Pendente") })
                            AssistChip(onClick = { clientViewModel.updatePaymentStatus(client, "OVERDUE") }, label = { Text("Atrasado") })
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resumo financeiro do cliente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Receita", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(nf.format(financeState.revenue), fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Despesa", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(nf.format(financeState.expense), fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(Modifier.height(10.dp))
                        Divider()
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Lucro", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(nf.format(financeState.profit), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text("Histórico", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(Modifier.height(8.dp))

                if (financeState.loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                }

                financeState.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(10.dp))
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(financeState.transactions) { t: Transaction ->
                        TransactionItem(transaction = t, currency = nf)
                    }
                }

                Button(
                    onClick = { navController.navigate("add_revenue?clientId=$clientId") }, // ✅ rota certa
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                ) {
                    Text("Adicionar receita para este cliente", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { navController.navigate("add_expense?clientId=$clientId") }, // ✅ rota certa
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Adicionar despesa para este cliente", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TransactionItem(
    transaction: Transaction,
    currency: NumberFormat
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(transaction.description, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))

            val typeLabel = if (transaction.type == "REVENUE") "Receita" else "Despesa"
            Text(
                "$typeLabel • ${transaction.category}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            Text(currency.format(transaction.value), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}