package com.gestormei.pro.ui.reports

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ReportsScreen(
    navController: NavHostController,
    viewModel: ReportsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val nf = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }

    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
    )

    val periodLabel = when (state.period) {
        ReportPeriod.TODAY -> "Hoje"
        ReportPeriod.LAST_7_DAYS -> "7 Dias"
        ReportPeriod.MONTH -> "Mês"
        ReportPeriod.YEAR -> "Ano"
    }

    fun shareFile(uriType: String, uri: android.net.Uri, chooserTitle: String) {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = uriType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ContextCompat.startActivity(context, Intent.createChooser(share, chooserTitle), null)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header premium + voltar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Voltar", color = Color.White)
                }

                Text(
                    text = "Relatórios",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.width(8.dp))
            }

            if (state.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
            }

            state.error?.let {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Erro", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(4.dp))
                        Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Filtros período
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.Center
            ) {
                listOf(
                    ReportPeriod.TODAY to "Hoje",
                    ReportPeriod.LAST_7_DAYS to "7 Dias",
                    ReportPeriod.MONTH to "Mês",
                    ReportPeriod.YEAR to "Ano"
                ).forEach { (p, label) ->
                    FilterChip(
                        selected = state.period == p,
                        onClick = { viewModel.setPeriod(p) },
                        label = { Text(label) },
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ✅ ações: PDF + CSV
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val title = "Relatório • $periodLabel"
                        ReportFileExporter.exportPdfPaged(context, title, state)
                            .onSuccess { uri -> shareFile("application/pdf", uri, "Compartilhar PDF") }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF203A43))
                ) {
                    Text("Exportar PDF", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val title = "Relatório • $periodLabel"
                        ReportFileExporter.exportCsv(context, title, state)
                            .onSuccess { uri -> shareFile("text/csv", uri, "Compartilhar CSV") }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Exportar CSV", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Cards resumo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryMiniCard("Receita", state.revenue, Color(0xFF2ECC71), nf, Modifier.weight(1f))
                SummaryMiniCard("Despesa", state.expense, Color(0xFFE74C3C), nf, Modifier.weight(1f))
                SummaryMiniCard("Saldo", state.profit, if (state.profit >= 0) Color(0xFF2ECC71) else Color(0xFFE74C3C), nf, Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))

            // Top categorias
            CategoryListCard(
                title = "Top despesas por categoria • $periodLabel",
                items = state.topExpenseCategories,
                nf = nf,
                dot = Color(0xFFE74C3C)
            )

            Spacer(Modifier.height(12.dp))

            CategoryListCard(
                title = "Top receitas por categoria • $periodLabel",
                items = state.topRevenueCategories,
                nf = nf,
                dot = Color(0xFF2ECC71)
            )

            Spacer(Modifier.height(12.dp))

            // ✅ Top clientes do período (por receita)
            TopClientsCard(
                title = "Top clientes do período • $periodLabel",
                items = state.topClients,
                nf = nf
            )

            Spacer(Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
                elevation = CardDefaults.cardElevation(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Resumo do período", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${state.filteredTransactions.size} transações • $periodLabel • ${state.clientsCount} clientes",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMiniCard(
    title: String,
    value: Double,
    accent: Color,
    nf: NumberFormat,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = nf.format(value),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(accent.copy(alpha = 0.18f), shape = RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun CategoryListCard(
    title: String,
    items: List<Pair<String, Double>>,
    nf: NumberFormat,
    dot: Color
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
        elevation = CardDefaults.cardElevation(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            if (items.isEmpty()) {
                Text("Sem dados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                return@Column
            }

            items.forEach { (name, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(dot, shape = CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(name, fontWeight = FontWeight.SemiBold)
                    }
                    Text(nf.format(value), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun TopClientsCard(
    title: String,
    items: List<Pair<String, Double>>,
    nf: NumberFormat
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
        elevation = CardDefaults.cardElevation(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            if (items.isEmpty()) {
                Text("Sem dados (vincule receitas a clientes).", color = MaterialTheme.colorScheme.onSurfaceVariant)
                return@Column
            }

            items.forEachIndexed { index, (name, total) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${index + 1}. $name", fontWeight = FontWeight.SemiBold)
                    Text(nf.format(total), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}