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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gestormei.pro.data.repository.RevenueStats
import java.util.Calendar
import kotlin.math.max

private enum class AiPeriodOption { TODAY, DAYS_7, MONTH, YEAR }

@Composable
fun AiPriceSuggestionSmartScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: AiPriceInsightsViewModel = viewModel()
) {
    var period by remember { mutableStateOf(AiPeriodOption.MONTH) }
    var category by remember { mutableStateOf("") }
    var clientId by remember { mutableStateOf("") }
    var marginText by remember { mutableStateOf("30") }

    val state by vm.state.collectAsState()

    AiBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ✅ Já tem botão voltar dentro do seu TopBarLite
            TopBarLite(title = "Sugestão de preço (IA)", onBack = onBack)

            Spacer(Modifier.height(12.dp))

            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                elevation = CardDefaults.cardElevation(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        text = "Essa sugestão usa suas RECEITAS reais no período escolhido.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(14.dp))

                    Text("Filtros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))

                    PeriodChips(selected = period, onSelect = { period = it })

                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Categoria (opcional) — ex: Corte, Design, Manutenção") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = clientId,
                        onValueChange = { clientId = it },
                        label = { Text("clientId (opcional) — se quiser filtrar por cliente") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = marginText,
                        onValueChange = { marginText = it },
                        label = { Text("Margem desejada (%) — usado no premium") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val (start, end) = periodRange(period)
                                vm.loadStats(
                                    startMillis = start,
                                    endMillis = end,
                                    category = category.takeIf { it.isNotBlank() },
                                    clientId = clientId.takeIf { it.isNotBlank() }
                                )
                            }
                        ) { Text(if (state.loading) "Carregando..." else "Analisar") }

                        TextButton(onClick = {
                            period = AiPeriodOption.MONTH
                            category = ""
                            clientId = ""
                            marginText = "30"
                            vm.clear()
                        }) { Text("Limpar") }
                    }

                    if (state.error != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(text = state.error!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (state.stats != null) {
                StatsAndSuggestionCard(
                    stats = state.stats!!,
                    marginPercent = max(0.0, parseNumber(marginText) ?: 30.0)
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PeriodChips(
    selected: AiPeriodOption,
    onSelect: (AiPeriodOption) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Chip("Hoje", selected == AiPeriodOption.TODAY) { onSelect(AiPeriodOption.TODAY) }
        Chip("7 dias", selected == AiPeriodOption.DAYS_7) { onSelect(AiPeriodOption.DAYS_7) }
        Chip("Mês", selected == AiPeriodOption.MONTH) { onSelect(AiPeriodOption.MONTH) }
        Chip("Ano", selected == AiPeriodOption.YEAR) { onSelect(AiPeriodOption.YEAR) }
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        colors = FilterChipDefaults.filterChipColors()
    )
}

@Composable
private fun StatsAndSuggestionCard(stats: RevenueStats, marginPercent: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        elevation = CardDefaults.cardElevation(10.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("Base histórica", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))

            if (stats.count == 0) {
                Text(
                    text = "Não encontrei receitas nesse filtro/período. Tente aumentar o período ou remover filtros.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            MetricRow("Qtd receitas", stats.count.toString())
            Spacer(Modifier.height(8.dp))
            MetricRow("Média", formatBRL(round2(stats.avg)))
            Spacer(Modifier.height(8.dp))
            MetricRow("Mediana", formatBRL(round2(stats.median)))
            Spacer(Modifier.height(8.dp))
            MetricRow("Faixa (p25–p75)", "${formatBRL(round2(stats.p25))} — ${formatBRL(round2(stats.p75))}")
            Spacer(Modifier.height(8.dp))
            MetricRow("Mín–Máx", "${formatBRL(round2(stats.min))} — ${formatBRL(round2(stats.max))}")

            Spacer(Modifier.height(14.dp))

            val conservative = stats.p25
            val standard = stats.median
            val premium = stats.p75 * (1.0 + marginPercent / 100.0)

            Text("Sugestões", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            MetricRow("Conservadora", formatBRL(round2(conservative)))
            Spacer(Modifier.height(6.dp))
            MetricRow("Padrão", formatBRL(round2(standard)))
            Spacer(Modifier.height(6.dp))
            MetricRow("Premium", formatBRL(round2(premium)))

            Spacer(Modifier.height(14.dp))
            Text("Mensagem pronta", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))

            val msg = buildString {
                append("Olá! 😊\n\n")
                append("Pelo meu histórico de serviços nesse perfil, o valor padrão costuma ficar em ")
                append(formatBRL(round2(standard)))
                append(".\n")
                append("Tenho também uma opção mais econômica a partir de ")
                append(formatBRL(round2(conservative)))
                append(", e uma opção premium por ")
                append(formatBRL(round2(premium)))
                append(" (com mais cuidado/detalhes).\n\n")
                append("Quer que eu te passe as opções e prazos?")
            }
            BoxText(msg)
        }
    }
}

private fun periodRange(option: AiPeriodOption): Pair<Long, Long> {
    val cal = Calendar.getInstance()
    val end = cal.timeInMillis

    val startCal = Calendar.getInstance()
    when (option) {
        AiPeriodOption.TODAY -> {
            startCal.set(Calendar.HOUR_OF_DAY, 0)
            startCal.set(Calendar.MINUTE, 0)
            startCal.set(Calendar.SECOND, 0)
            startCal.set(Calendar.MILLISECOND, 0)
        }
        AiPeriodOption.DAYS_7 -> startCal.add(Calendar.DAY_OF_YEAR, -7)
        AiPeriodOption.MONTH -> {
            startCal.set(Calendar.DAY_OF_MONTH, 1)
            startCal.set(Calendar.HOUR_OF_DAY, 0)
            startCal.set(Calendar.MINUTE, 0)
            startCal.set(Calendar.SECOND, 0)
            startCal.set(Calendar.MILLISECOND, 0)
        }
        AiPeriodOption.YEAR -> {
            startCal.set(Calendar.DAY_OF_YEAR, 1)
            startCal.set(Calendar.HOUR_OF_DAY, 0)
            startCal.set(Calendar.MINUTE, 0)
            startCal.set(Calendar.SECOND, 0)
            startCal.set(Calendar.MILLISECOND, 0)
        }
    }
    return startCal.timeInMillis to end
}