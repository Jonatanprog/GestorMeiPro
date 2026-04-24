package com.gestormei.pro.ui.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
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
import com.gestormei.pro.domain.model.Client
import com.gestormei.pro.domain.model.PaymentStatus

@Composable
fun AddClientScreen(
    navController: NavHostController,
    viewModel: ClientViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var paymentStatus by remember { mutableStateOf(PaymentStatus.PENDING) }

    var statusMenuOpen by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsState()

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364)
        )
    )

    fun statusLabel(status: String): String = when (status) {
        PaymentStatus.PAID -> "Pago"
        PaymentStatus.OVERDUE -> "Atrasado"
        else -> "Pendente"
    }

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
                text = "Adicionar Cliente",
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

                    (localError ?: uiState.error)?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; localError = null }, // ✅ NÃO filtra: acentos OK
                        label = { Text("Nome *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; localError = null }, // ✅ NÃO filtra
                        label = { Text("Telefone") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; localError = null }, // ✅ NÃO filtra
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                    )

                    // ✅ Dropdown 100% estável (sem ExposedDropdownMenuBox)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = statusLabel(paymentStatus),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status de pagamento") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Abrir"
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { statusMenuOpen = true }
                        )

                        DropdownMenu(
                            expanded = statusMenuOpen,
                            onDismissRequest = { statusMenuOpen = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DropdownMenuItem(
                                text = { Text("Pendente") },
                                onClick = {
                                    paymentStatus = PaymentStatus.PENDING
                                    statusMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Pago") },
                                onClick = {
                                    paymentStatus = PaymentStatus.PAID
                                    statusMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Atrasado") },
                                onClick = {
                                    paymentStatus = PaymentStatus.OVERDUE
                                    statusMenuOpen = false
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it; localError = null }, // ✅ NÃO filtra
                        label = { Text("Observações") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            if (name.trim().isEmpty()) {
                                localError = "Informe o nome do cliente."
                                return@Button
                            }

                            val client = Client(
                                name = name.trim(),   // ✅ mantém acentos
                                phone = phone.trim(),
                                email = email.trim(),
                                notes = notes.trim(),
                                paymentStatus = paymentStatus
                            )

                            viewModel.addClient(client) {
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                    ) {
                        Text("Salvar Cliente", fontWeight = FontWeight.Bold)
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

            if (uiState.loading) {
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}