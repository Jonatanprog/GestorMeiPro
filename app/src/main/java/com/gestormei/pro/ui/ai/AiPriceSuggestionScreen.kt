package com.gestormei.pro.ui.ai

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.gestormei.pro.data.model.Service
import com.gestormei.pro.data.repository.RevenueStats
import com.gestormei.pro.domain.model.Client
import java.util.Calendar
import kotlin.math.max

private enum class PeriodOption { TODAY, DAYS_7, MONTH, YEAR }

@Composable
fun AiPriceSuggestionSmartScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    insightsVm: AiPriceInsightsViewModel = viewModel(),
    lookupsVm: AiLookupsViewModel = viewModel()
) {
    var period by remember { mutableStateOf(PeriodOption.MONTH) }

    // Seleção real via dropdown:
    var selectedService by remember { mutableStateOf<Service?>(null) }
    var selectedClient by remember { mutableStateOf<Client?>(null) }

    // Campos preenchidos automaticamente a partir de Service/Client:
    var category by remember { mutableStateOf("") }
    var clientId by remember { mutableStateOf("") }

    // margem (usada no Premium)
    var marginText by remember { mutableStateOf("30") }

    val insightsState by insightsVm.state.collectAsState()
    val lookupsState by lookupsVm.state.collectAsState()

    // Sempre que selecionar serviço/cliente, sincroniza category e clientId automaticamente:
    category = selectedService?.safeCategory().orEmpty()
    clientId = selectedClient?.id.orEmpty()

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            TopBarLite(title = "Sugestão de preço (IA)", onBack = onBack)

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Agora a IA usa seu histórico de RECEITAS (REVENUE) e cruza com Serviço/Cliente.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Filtros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))

                    PeriodChips(selected = period, onSelect = { period = it })

                    Spacer(Modifier.height(12.dp))

                    // Serviços (dropdown)
                    DropdownField(
                        label = "Serviço (opcional)",
                        value = selectedService?.safeName().orEmpty().ifBlank { "Selecionar..." },
                        items = lookupsState.services,
                        itemLabel = { it.safeName().ifBlank { "(sem nome)" } },
                        onSelect = { selectedService = it }
                    )

                    Spacer(Modifier.height(10.dp))

                    // Clientes (dropdown)
                    DropdownField(
                        label = "Cliente (opcional)",
                        value = selectedClient?.safeName().orEmpty().ifBlank { "Selecionar..." },
                        items = lookupsState.clients,
                        itemLabel = { it.safeName().ifBlank { "(sem nome)" } },
                        onSelect = { selectedClient = it }
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it }, // deixo editável caso queira override
                        label = { Text("Categoria (auto pelo serviço, pode editar)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = clientId,
                        onValueChange = { clientId = it }, // deixo editável caso queira override
                        label = { Text("clientId (auto pelo cliente, pode editar)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = marginText,
                        onValueChange = { marginText = it },
                        label = { Text("Margem desejada (%) — usada no Premium") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions.Default
                    )

                    if (lookupsState.error != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = lookupsState.error!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val (start, end) = periodRange(period)
                                insightsVm.loadStats(
                                    startMillis = start,
                                    endMillis = end,
                                    category = category.takeIf { it.isNotBlank() },
                                    clientId = clientId.takeIf { it.isNotBlank() }
                                )
                            }
                        ) { Text(if (insightsState.loading) "Carregando..." else "Analisar") }

                        TextButton(onClick = {
                            period = PeriodOption.MONTH
                            selectedService = null
                            selectedClient = null
                            category = ""
                            clientId = ""
                            marginText = "30"
                            insightsVm.clear()
                        }) { Text("Limpar") }
                    }

                    if (insightsState.error != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = insightsState.error!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (insightsState.stats != null) {
                StatsAndSuggestionCard(
                    stats = insightsState.stats!!,
                    marginPercent = max(0.0, parseNumber(marginText) ?: 30.0)
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PeriodChips(
    selected: PeriodOption,
    onSelect: (PeriodOption) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Chip("Hoje", selected == PeriodOption.TODAY) { onSelect(PeriodOption.TODAY) }
        Chip("7 dias", selected == PeriodOption.DAYS_7) { onSelect(PeriodOption.DAYS_7) }
        Chip("Mês", selected == PeriodOption.MONTH) { onSelect(PeriodOption.MONTH) }
        Chip("Ano", selected == PeriodOption.YEAR) { onSelect(PeriodOption.YEAR) }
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
private fun <T> DropdownField(
    label: String,
    value: String,
    items: List<T>,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            label = { Text(label) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            readOnly = true
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (items.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Nenhum item encontrado") },
                    onClick = { expanded = false }
                )
            } else {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(itemLabel(item)) },
                        onClick = {
                            expanded = false
                            onSelect(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsAndSuggestionCard(stats: RevenueStats, marginPercent: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                append("Pelo meu histórico nesse tipo de serviço, o valor padrão costuma ficar em ")
                append(formatBRL(round2(standard)))
                append(".\n")
                append("Tenho uma opção mais econômica a partir de ")
                append(formatBRL(round2(conservative)))
                append(", e uma opção premium por ")
                append(formatBRL(round2(premium)))
                append(".\n\n")
                append("Quer que eu te passe as opções e prazos?")
            }
            BoxText(msg)
        }
    }
}

private fun periodRange(option: PeriodOption): Pair<Long, Long> {
    val cal = Calendar.getInstance()
    val end = cal.timeInMillis

    val startCal = Calendar.getInstance()
    when (option) {
        PeriodOption.TODAY -> {
            startCal.set(Calendar.HOUR_OF_DAY, 0)
            startCal.set(Calendar.MINUTE, 0)
            startCal.set(Calendar.SECOND, 0)
            startCal.set(Calendar.MILLISECOND, 0)
        }
        PeriodOption.DAYS_7 -> startCal.add(Calendar.DAY_OF_YEAR, -7)
        PeriodOption.MONTH -> {
            startCal.set(Calendar.DAY_OF_MONTH, 1)
            startCal.set(Calendar.HOUR_OF_DAY, 0)
            startCal.set(Calendar.MINUTE, 0)
            startCal.set(Calendar.SECOND, 0)
            startCal.set(Calendar.MILLISECOND, 0)
        }
        PeriodOption.YEAR -> {
            startCal.set(Calendar.DAY_OF_YEAR, 1)
            startCal.set(Calendar.HOUR_OF_DAY, 0)
            startCal.set(Calendar.MINUTE, 0)
            startCal.set(Calendar.SECOND, 0)
            startCal.set(Calendar.MILLISECOND, 0)
        }
    }
    return startCal.timeInMillis to end
}

/**
 * ✅ AJUSTE AQUI se seu model for diferente:
 * - Service: use os nomes reais dos campos
 * - Client: use o nome real do campo do nome
 */
private fun Service.safeName(): String {
    // troque "name" se seu Service usar outro campo (ex: title, serviceName)
    return try { this.name } catch (_: Throwable) { this.toString() }
}

private fun Service.safeCategory(): String {
    // troque "category" se seu Service usar outro campo
    return try { this.category } catch (_: Throwable) { "" }
}

private fun Client.safeName(): String {
    // troque "name" se seu Client usar outro campo (ex: fullName)
    return try { this.name } catch (_: Throwable) { this.toString() }
}