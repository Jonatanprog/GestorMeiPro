package com.gestormei.pro.ui.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AiServiceDescriptionScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var serviceName by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<Descriptions?>(null) }

    AiBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TopBarLite(title = "Descrição de serviço", onBack = onBack)

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                elevation = CardDefaults.cardElevation(10.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        text = "Gere descrições prontas para catálogo, WhatsApp ou anúncios.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))

                    Text("Dados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = serviceName,
                        onValueChange = { serviceName = it },
                        label = { Text("Nome do serviço") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Detalhes (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        keyboardOptions = KeyboardOptions.Default
                    )

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { result = generateDescriptions(serviceName.trim(), details.trim()) },
                        enabled = serviceName.trim().isNotEmpty()
                    ) { Text("Gerar") }
                }
            }

            if (result != null) {
                Spacer(Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Versões", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))

                        Text("Curta", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        BoxText(result!!.short)

                        Spacer(Modifier.height(12.dp))
                        Text("Profissional", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        BoxText(result!!.professional)

                        Spacer(Modifier.height(12.dp))
                        Text("Premium", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        BoxText(result!!.premium)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

private data class Descriptions(
    val short: String,
    val professional: String,
    val premium: String
)

private fun generateDescriptions(serviceName: String, details: String): Descriptions {
    val extra = if (details.isNotBlank()) " • $details" else ""
    val short = "$serviceName$extra"

    val professional = buildString {
        append(serviceName)
        if (details.isNotBlank()) {
            append("\n")
            append(details)
        }
        append("\n\nAtendimento com qualidade, organização e entrega no prazo.")
    }

    val premium = buildString {
        append("✨ $serviceName\n\n")
        if (details.isNotBlank()) {
            append(details)
            append("\n\n")
        }
        append("Você recebe um atendimento premium, com transparência no processo, capricho nos detalhes e garantia de qualidade.\n")
        append("Me chama e eu te passo as opções e disponibilidade. 😊")
    }

    return Descriptions(short = short, professional = professional, premium = premium)
}