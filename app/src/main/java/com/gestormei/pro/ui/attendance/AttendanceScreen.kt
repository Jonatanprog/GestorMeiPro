package com.gestormei.pro.ui.attendance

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
import com.gestormei.pro.ui.services.ServiceViewModel

@Composable
fun AttendanceScreen(
    navController: NavHostController,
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

    var selectedClientId by remember { mutableStateOf("") }
    var selectedServiceId by remember { mutableStateOf("") }

    val selectedClient = clientState.clients.firstOrNull { it.id == selectedClientId }
    val selectedService = serviceState.services.firstOrNull { it.id == selectedServiceId }

    var priceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedServiceId) {
        val svc = serviceState.services.firstOrNull { it.id == selectedServiceId }
        if (svc != null) {
            priceText = svc.basePrice.toString()
            description = "Serviço: ${svc.name}"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header premium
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
                    "Atendimento",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(64.dp))
            }

            localError?.let {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            // Cliente
            PremiumPickerCard(
                title = "Cliente",
                subtitle = selectedClient?.name ?: "Selecione um cliente",
            ) {
                if (clientState.loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(clientState.clients) { c ->
                            PickerRow(
                                title = c.name,
                                selected = c.id == selectedClientId,
                                onClick = {
                                    selectedClientId = c.id
                                    localError = null
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Serviço
            PremiumPickerCard(
                title = "Serviço",
                subtitle = selectedService?.name ?: "Selecione um serviço",
            ) {
                if (serviceState.loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(serviceState.services) { s ->
                            val sub = listOf(
                                s.category.takeIf { it.isNotBlank() },
                                "${s.durationMinutes} min"
                            ).filterNotNull().joinToString(" • ")

                            PickerRow(
                                title = s.name,
                                subtitle = sub,
                                trailing = "R$ %.2f".format(s.basePrice),
                                selected = s.id == selectedServiceId,
                                onClick = {
                                    selectedServiceId = s.id
                                    localError = null
                                    priceText = s.basePrice.toString()
                                    description = "Serviço: ${s.name}"
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Detalhes
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Detalhes", fontWeight = FontWeight.Bold)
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

                    val category = selectedService?.category ?: ""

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
                Text("Finalizar atendimento (gerar receita)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PremiumPickerCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun PickerRow(
    title: String,
    subtitle: String = "",
    trailing: String = "",
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing.isNotBlank()) {
            Text(trailing, fontWeight = FontWeight.SemiBold)
        } else if (selected) {
            Text("Selecionado", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
    }
    Divider()
}