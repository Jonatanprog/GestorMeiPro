package com.gestormei.pro.ui.services

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.gestormei.pro.ui.clients.ClientViewModel
import com.gestormei.pro.ui.components.keepMoneyChars
import com.gestormei.pro.ui.components.keepPtBrText
import com.gestormei.pro.ui.dashboard.DashboardViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CreateRevenueScreen(
    navController: NavHostController,
    preselectedClientId: String = "",
    preselectedServiceId: String = "",
    clientViewModel: ClientViewModel = viewModel(),
    serviceViewModel: ServiceViewModel = viewModel(),
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    val clientState by clientViewModel.uiState.collectAsState()
    val serviceState by serviceViewModel.uiState.collectAsState()

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364)
        )
    )

    val nf = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }

    var selectedClientId by remember { mutableStateOf(preselectedClientId) }
    var selectedServiceId by remember { mutableStateOf(preselectedServiceId) }

    val selectedClient = clientState.clients.firstOrNull { it.id == selectedClientId }
    val selectedService = serviceState.services.firstOrNull { it.id == selectedServiceId }

    var priceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    // Auto-fill quando selecionar serviço (não sobrescreve se usuário já digitou)
    LaunchedEffect(selectedServiceId) {
        val svc = serviceState.services.firstOrNull { it.id == selectedServiceId }
        if (svc != null) {
            if (priceText.isBlank()) priceText = svc.basePrice.toString()
            if (description.isBlank()) description = "Serviço: ${svc.name}"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ✅ TopBar próprio (sem Material experimental)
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
                    text = "Gerar Receita",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(64.dp)) // equilíbrio visual
            }

            Text(
                "Escolha o cliente e o serviço",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(12.dp))

            localError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(10.dp))
            }

            // ✅ Cliente
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Cliente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    if (clientState.loading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        val label = selectedClient?.name ?: "Selecione um cliente"
                        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                            Text(label)
                        }

                        Spacer(Modifier.height(10.dp))

                        LazyColumn(
                            modifier = Modifier.heightIn(max = 180.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(clientState.clients) { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedClientId = c.id
                                            localError = null
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        c.name,
                                        fontWeight = if (c.id == selectedClientId) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (c.id == selectedClientId) {
                                        Text("Selecionado", color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Divider()
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ✅ Serviço
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Serviço", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    if (serviceState.loading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        val label = selectedService?.name ?: "Selecione um serviço"
                        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                            Text(label)
                        }

                        Spacer(Modifier.height(10.dp))

                        LazyColumn(
                            modifier = Modifier.heightIn(max = 220.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(serviceState.services) { s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedServiceId = s.id
                                            localError = null
                                            if (priceText.isBlank()) priceText = s.basePrice.toString()
                                            if (description.isBlank()) description = "Serviço: ${s.name}"
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            s.name,
                                            fontWeight = if (s.id == selectedServiceId) FontWeight.Bold else FontWeight.Normal
                                        )
                                        val sub = listOf(
                                            s.category.takeIf { it.isNotBlank() },
                                            "${s.durationMinutes} min"
                                        ).filterNotNull().joinToString(" • ")
                                        if (sub.isNotBlank()) {
                                            Text(
                                                sub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(nf.format(s.basePrice), fontWeight = FontWeight.SemiBold)
                                }
                                Divider()
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ✅ Detalhes
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Detalhes da receita", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = keepMoneyChars(it); localError = null },
                        label = { Text("Valor (R$)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = keepPtBrText(it); localError = null }, // ✅ acentos garantidos
                        label = { Text("Descrição") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    val price = priceText.replace(",", ".").toDoubleOrNull()

                    if (selectedClientId.isBlank()) {
                        localError = "Selecione um cliente."
                        return@Button
                    }
                    if (selectedServiceId.isBlank()) {
                        localError = "Selecione um serviço."
                        return@Button
                    }
                    if (price == null || price <= 0.0) {
                        localError = "Informe um valor válido."
                        return@Button
                    }
                    if (description.trim().isEmpty()) {
                        localError = "Informe uma descrição."
                        return@Button
                    }

                    val selectedSvc = serviceState.services.firstOrNull { it.id == selectedServiceId }
                    val category = selectedSvc?.category ?: ""

                    dashboardViewModel.addRevenue(
                        value = price,
                        description = description.trim(),
                        clientId = selectedClientId,
                        category = category
                    )
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
            ) {
                Text("Gerar Receita", fontWeight = FontWeight.Bold)
            }
        }
    }
}