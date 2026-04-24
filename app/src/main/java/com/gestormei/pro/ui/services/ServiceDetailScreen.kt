package com.gestormei.pro.ui.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceDetailScreen(
    navController: NavController,
    serviceId: String,
    viewModel: ServiceViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val service = state.services.firstOrNull { it.id == serviceId }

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
                title = { Text(service?.name ?: "Serviço") },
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

                if (service == null) {
                    Text("Serviço não encontrado.", color = MaterialTheme.colorScheme.error)
                    return@Column
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(service.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Preço base", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(nf.format(service.basePrice), fontWeight = FontWeight.Bold)
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Duração", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${service.durationMinutes} min", fontWeight = FontWeight.Bold)
                        }

                        if (service.category.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Categoria", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(service.category, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (service.description.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Text("Descrição", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text(service.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { navController.navigate("create_revenue?serviceId=$serviceId") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                ) {
                    Text("Gerar receita com este serviço", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.deleteService(serviceId)
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Excluir serviço", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}