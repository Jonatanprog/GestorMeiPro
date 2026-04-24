package com.gestormei.pro.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AiProfitCalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var chargedText by remember { mutableStateOf("") }
    var costsText by remember { mutableStateOf("") }
    var feePercentText by remember { mutableStateOf("0") }
    var hoursText by remember { mutableStateOf("") }

    var result by remember { mutableStateOf<ProfitResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    AiBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TopBarLite(title = "Lucro real", onBack = onBack)

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                elevation = CardDefaults.cardElevation(10.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        text = "Calcule lucro líquido, margem real e lucro por hora (opcional).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(text = "Dados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = chargedText,
                        onValueChange = { chargedText = it; error = null },
                        label = { Text("Valor cobrado (R$)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = costsText,
                        onValueChange = { costsText = it; error = null },
                        label = { Text("Custos (R$)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = feePercentText,
                        onValueChange = { feePercentText = it; error = null },
                        label = { Text("Taxas (%) (cartão/plataforma)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it; error = null },
                        label = { Text("Horas trabalhadas (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )

                    if (error != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(text = error!!, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = {
                            val charged = parseNumber(chargedText)
                            val costs = parseNumber(costsText)
                            val fee = parseNumber(feePercentText)
                            val hours = parseNumber(hoursText)

                            if (charged == null || costs == null || fee == null) {
                                error = "Preencha Valor cobrado, Custos e Taxas com números válidos."
                                result = null
                                return@Button
                            }

                            result = calcProfit(
                                charged = charged,
                                costs = costs,
                                feePercent = max(0.0, fee),
                                hours = max(0.0, hours ?: 0.0)
                            )
                        }) { Text("Calcular") }

                        TextButton(onClick = {
                            chargedText = ""
                            costsText = ""
                            feePercentText = "0"
                            hoursText = ""
                            result = null
                            error = null
                        }) { Text("Limpar") }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (result != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(text = "Resultado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))

                        MetricRow("Lucro líquido", formatBRL(result!!.netProfit))
                        Spacer(Modifier.height(8.dp))
                        MetricRow("Margem real", "${result!!.marginPercent}%")
                        Spacer(Modifier.height(8.dp))
                        MetricRow("Taxas (R$)", formatBRL(result!!.feesValue))

                        if (result!!.profitPerHour != null) {
                            Spacer(Modifier.height(8.dp))
                            MetricRow("Lucro por hora", formatBRL(result!!.profitPerHour!!))
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

private data class ProfitResult(
    val netProfit: Double,
    val feesValue: Double,
    val marginPercent: Int,
    val profitPerHour: Double?
)

private fun calcProfit(
    charged: Double,
    costs: Double,
    feePercent: Double,
    hours: Double
): ProfitResult {
    val feesValue = max(0.0, charged * (feePercent / 100.0))
    val net = charged - costs - feesValue
    val margin = if (charged > 0.0) ((net / charged) * 100.0) else 0.0
    val perHour = if (hours > 0.0) (net / hours) else null

    return ProfitResult(
        netProfit = round2(net),
        feesValue = round2(feesValue),
        marginPercent = margin.roundToInt().coerceIn(-999, 9999),
        profitPerHour = perHour?.let { round2(it) }
    )
}