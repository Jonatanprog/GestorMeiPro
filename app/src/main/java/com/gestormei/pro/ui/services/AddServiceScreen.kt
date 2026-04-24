package com.gestormei.pro.ui.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.gestormei.pro.data.model.Service
import com.gestormei.pro.ui.components.keepDigits
import com.gestormei.pro.ui.components.keepMoneyChars
import com.gestormei.pro.ui.components.keepPtBrText

@Composable
fun AddServiceScreen(
    navController: NavHostController,
    viewModel: ServiceViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var basePrice by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("60") }
    var category by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var localError by remember { mutableStateOf<String?>(null) }

    val state by viewModel.uiState.collectAsState()

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Adicionar Serviço",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    (localError ?: state.error)?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = keepPtBrText(it); localError = null }, // ✅ acentos garantidos
                        label = { Text("Nome do serviço *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    OutlinedTextField(
                        value = basePrice,
                        onValueChange = { basePrice = keepMoneyChars(it); localError = null },
                        label = { Text("Preço base (R$) *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = keepDigits(it); localError = null },
                        label = { Text("Duração (min)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = keepPtBrText(it); localError = null }, // ✅ acentos garantidos
                        label = { Text("Categoria") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = keepPtBrText(it); localError = null }, // ✅ acentos garantidos
                        label = { Text("Descrição") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            val price = basePrice.replace(",", ".").toDoubleOrNull()
                            val dur = duration.toIntOrNull() ?: 60

                            if (name.trim().isEmpty()) {
                                localError = "Informe o nome do serviço."
                                return@Button
                            }
                            if (price == null || price <= 0.0) {
                                localError = "Informe um preço base válido."
                                return@Button
                            }

                            val service = Service(
                                name = name.trim(),
                                basePrice = price,
                                durationMinutes = dur,
                                category = category.trim(),
                                description = description.trim()
                            )

                            viewModel.addService(service) {
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                    ) {
                        Text("Salvar Serviço", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Voltar", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (state.loading) {
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}