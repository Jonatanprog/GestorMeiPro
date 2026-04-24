package com.gestormei.pro.ui.dashboard

import android.graphics.Color as AndroidColor
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.github.mikephil.charting.charts.BarChart as MpBarChart
import com.github.mikephil.charting.charts.PieChart as MpPieChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.firebase.auth.FirebaseAuth
import com.gestormei.pro.data.model.Transaction
import com.gestormei.pro.navigation.AiRoutes
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    navController: NavHostController,
    viewModel: DashboardViewModel = viewModel()
) {
    val transactions by viewModel.filteredTransactions.collectAsState()
    val revenue by viewModel.revenue.collectAsState()
    val expense by viewModel.expense.collectAsState()
    val profit by viewModel.profit.collectAsState()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()

    val periodLabel = when (selectedPeriod) {
        PeriodFilter.TODAY -> "Hoje"
        PeriodFilter.LAST_7_DAYS -> "7 Dias"
        PeriodFilter.MONTH -> "Mês"
        PeriodFilter.YEAR -> "Ano"
    }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Resumo", "Gráficos")

    val gradient = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F2027),
                Color(0xFF203A43),
                Color(0xFF2C5364)
            )
        )
    }

    val groupedRows = remember(transactions) { buildTransactionRows(transactions) }

    // Drawer
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // FAB menu
    var fabMenuOpen by remember { mutableStateOf(false) }

    val drawerItems = remember {
        listOf(
            DrawerItem("Dashboard", Icons.Filled.Home, route = "dashboard"),
            DrawerItem("Adicionar Receita", Icons.Filled.Add, route = "add_revenue", accent = Color(0xFF2ECC71)),
            DrawerItem("Adicionar Despesa", Icons.Filled.Remove, route = "add_expense", accent = Color(0xFFE74C3C)),
            DrawerItem("Clientes", Icons.Filled.Groups, route = "clients"),
            DrawerItem("Serviços", Icons.Filled.MiscellaneousServices, route = "services"),
            DrawerItem("Atendimento", Icons.Filled.Work, route = "attendance"),
            DrawerItem("Relatórios", Icons.Filled.ReceiptLong, route = "reports"),
            DrawerItem("IA Assistente", Icons.Filled.SupportAgent, route = AiRoutes.AiHub),
            DrawerItem("PRO (remover anúncios)", Icons.Filled.Bolt, route = "pro_paywall"),
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DashboardDrawer(
                gradient = gradient,
                items = drawerItems,
                onItemClick = { route ->
                    scope.launch { drawerState.close() }
                    if (route == "dashboard") return@DashboardDrawer
                    navController.navigate(route)
                },
                onLogout = {
                    scope.launch { drawerState.close() }
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") { popUpTo("dashboard") { inclusive = true } }
                }
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(20.dp)
        ) {

            // -------- CONTEÚDO (fica por trás do FAB) --------
            Column(modifier = Modifier.fillMaxSize()) {

                // Topo (menu + título + PRO chip + logout icon)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = "Gestor Financeiro",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(10.dp)) // ✅ dá “respiro” pro PRO

                    AssistChip(
                        onClick = { navController.navigate("pro_paywall") },
                        label = {
                            Text(
                                text = "PRO",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier.height(28.dp),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0xFFFFC107),
                            labelColor = Color(0xFF1B1B1B),
                            leadingIconContentColor = Color(0xFF1B1B1B)
                        ),
                        border = null
                    )

                    Spacer(Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            FirebaseAuth.getInstance().signOut()
                            navController.navigate("login") { popUpTo("dashboard") { inclusive = true } }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = "Sair",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Chips do período
                PeriodFilterBar(
                    selectedPeriod = selectedPeriod,
                    onSelect = { viewModel.setPeriod(it) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, color = Color.White) },
                            selectedContentColor = Color.White,
                            unselectedContentColor = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Crossfade(
                    targetState = selectedTab,
                    modifier = Modifier.weight(1f),
                    label = ""
                ) { tab ->
                    when (tab) {

                        // ✅ RESUMO
                        0 -> {
                            val animatedRevenue by animateFloatAsState(revenue.toFloat(), label = "")
                            val animatedExpense by animateFloatAsState(expense.toFloat(), label = "")
                            val animatedProfit by animateFloatAsState(profit.toFloat(), label = "")

                            androidx.compose.foundation.lazy.LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 92.dp) // ✅ espaço pro FAB
                            ) {

                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SummaryMiniCardCompact(
                                            title = "Receita",
                                            value = animatedRevenue.toDouble(),
                                            accent = Color(0xFF2ECC71),
                                            modifier = Modifier.weight(1f)
                                        )
                                        SummaryMiniCardCompact(
                                            title = "Despesa",
                                            value = animatedExpense.toDouble(),
                                            accent = Color(0xFFE74C3C),
                                            modifier = Modifier.weight(1f)
                                        )
                                        SummaryMiniCardCompact(
                                            title = "Saldo",
                                            value = animatedProfit.toDouble(),
                                            accent = if (animatedProfit >= 0) Color(0xFF2ECC71) else Color(0xFFE74C3C),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Transações (${transactions.size})",
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = periodLabel,
                                            color = Color.White.copy(alpha = 0.75f),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                if (transactions.isEmpty()) {
                                    item {
                                        Card(
                                            shape = RoundedCornerShape(18.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color.White),
                                            elevation = CardDefaults.cardElevation(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text("Nenhuma transação neste período", fontWeight = FontWeight.Bold)
                                                Text(
                                                    "Adicione uma receita ou despesa para começar.",
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    items(groupedRows) { row ->
                                        when (row) {
                                            is TxRow.Header -> TransactionDayHeader(title = row.title)
                                            is TxRow.Item -> TransactionRow(row.transaction)
                                        }
                                    }
                                }
                            }
                        }

                        // ✅ GRÁFICOS
                        1 -> {
                            val animatedProfit by animateFloatAsState(profit.toFloat(), label = "")

                            androidx.compose.foundation.lazy.LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 92.dp) // ✅ espaço pro FAB
                            ) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(22.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
                                        elevation = CardDefaults.cardElevation(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "Distribuição • $periodLabel",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.BarChart,
                                                    contentDescription = null,
                                                    tint = Color(0xFF203A43)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(14.dp))

                                            AndroidView(
                                                factory = { context ->
                                                    MpPieChart(context).apply {
                                                        description.isEnabled = false
                                                        legend.isEnabled = false
                                                        setDrawEntryLabels(false)

                                                        isDrawHoleEnabled = true
                                                        holeRadius = 72f
                                                        transparentCircleRadius = 78f
                                                        setHoleColor(AndroidColor.WHITE)

                                                        setUsePercentValues(true)
                                                        setDrawCenterText(true)

                                                        isRotationEnabled = true
                                                        isHighlightPerTapEnabled = true
                                                        setDrawRoundedSlices(true)

                                                        setDrawSlicesUnderHole(true)
                                                        setTransparentCircleAlpha(90)

                                                        setExtraOffsets(20f, 20f, 20f, 20f)
                                                    }
                                                },
                                                update = { chart ->
                                                    val safeRevenue = if (revenue <= 0.0) 0.01f else revenue.toFloat()
                                                    val safeExpense = if (expense <= 0.0) 0.01f else expense.toFloat()

                                                    val entries = listOf(
                                                        PieEntry(safeRevenue, "Receita"),
                                                        PieEntry(safeExpense, "Despesa")
                                                    )

                                                    val dataSet = PieDataSet(entries, "").apply {
                                                        colors = listOf(
                                                            AndroidColor.parseColor("#2ECC71"),
                                                            AndroidColor.parseColor("#E74C3C")
                                                        )
                                                        sliceSpace = 6f
                                                        selectionShift = 14f
                                                        valueTextSize = 14f
                                                        valueTextColor = AndroidColor.WHITE
                                                        setDrawValues(true)
                                                    }

                                                    chart.data = PieData(dataSet)
                                                    chart.centerText = "Saldo\nR$ %.2f".format(animatedProfit)
                                                    chart.setCenterTextSize(18f)
                                                    chart.setCenterTextColor(
                                                        if (profit >= 0) AndroidColor.parseColor("#2ECC71")
                                                        else AndroidColor.parseColor("#E74C3C")
                                                    )
                                                    chart.animateY(950)
                                                    chart.invalidate()
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(340.dp)
                                            )

                                            Spacer(modifier = Modifier.height(18.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                DashboardLegendItem(color = Color(0xFF2ECC71), title = "Receita", value = revenue)
                                                DashboardLegendItem(color = Color(0xFFE74C3C), title = "Despesa", value = expense)
                                            }
                                        }
                                    }
                                }

                                item {
                                    CategoryBarCard(
                                        title = "Despesas por categoria • $periodLabel",
                                        transactions = transactions,
                                        type = "EXPENSE"
                                    )
                                }

                                item {
                                    CategoryBarCard(
                                        title = "Receitas por categoria • $periodLabel",
                                        transactions = transactions,
                                        type = "REVENUE"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // -------- FAB (+) FIXO NO CANTO (não “empurra” a tela) --------
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 10.dp, end = 10.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Box {
                    FloatingActionButton(
                        onClick = { fabMenuOpen = !fabMenuOpen },
                        containerColor = Color(0xFF00C853),
                        contentColor = Color.White
                    ) {
                        Icon(
                            imageVector = if (fabMenuOpen) Icons.Filled.Close else Icons.Filled.Add,
                            contentDescription = "Adicionar"
                        )
                    }

                    DropdownMenu(
                        expanded = fabMenuOpen,
                        onDismissRequest = { fabMenuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Adicionar Receita") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = Color(0xFF2ECC71)
                                )
                            },
                            onClick = {
                                fabMenuOpen = false
                                navController.navigate("add_revenue")
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Adicionar Despesa") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = null,
                                    tint = Color(0xFFE74C3C)
                                )
                            },
                            onClick = {
                                fabMenuOpen = false
                                navController.navigate("add_expense")
                            }
                        )
                    }
                }
            }
        }
    }
}

/* ---------------- Drawer ---------------- */

private data class DrawerItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val accent: Color? = null
)

@Composable
private fun DashboardDrawer(
    gradient: Brush,
    items: List<DrawerItem>,
    onItemClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.Transparent,
        drawerContentColor = Color.White
    ) {
        // ✅ SCROLL NO MENU
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 280.dp, max = 320.dp)
                .background(gradient)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Gestor MEI Pro",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Text(
                text = "Menu",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.75f)
            )

            Spacer(Modifier.height(12.dp))

            items.forEach { item ->
                DrawerRow(
                    icon = item.icon,
                    label = item.label,
                    accent = item.accent,
                    onClick = { onItemClick(item.route) }
                )
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(8.dp))
            Divider(color = Color.White.copy(alpha = 0.15f))
            Spacer(Modifier.height(10.dp))

            DrawerRow(
                icon = Icons.Filled.Logout,
                label = "Sair",
                onClick = onLogout
            )

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun DrawerRow(
    icon: ImageVector,
    label: String,
    accent: Color? = null,
    onClick: () -> Unit
) {
    val iconTint = accent ?: Color.White
    val pillBg = accent?.copy(alpha = 0.18f) ?: Color.White.copy(alpha = 0.12f)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(pillBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint)
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/* ---------------- Conteúdo existente (mantido) ---------------- */

@Composable
private fun PeriodFilterBar(
    selectedPeriod: PeriodFilter,
    onSelect: (PeriodFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PeriodFilter.values().forEach { period ->
            val label = when (period) {
                PeriodFilter.TODAY -> "Hoje"
                PeriodFilter.LAST_7_DAYS -> "7 Dias"
                PeriodFilter.MONTH -> "Mês"
                PeriodFilter.YEAR -> "Ano"
            }

            val selected = period == selectedPeriod

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) Color.White else Color.White.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        color = if (selected) Color.Transparent else Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(period) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = label,
                    color = if (selected) Color(0xFF203A43) else Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SummaryMiniCardCompact(
    title: String,
    value: Double,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = modifier.height(72.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "R$ %.2f".format(value),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(accent.copy(alpha = 0.18f), shape = RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val color = if (transaction.type == "REVENUE") Color(0xFF2ECC71) else Color(0xFFE74C3C)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = transaction.description,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "R$ %.2f".format(transaction.value),
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DashboardLegendItem(
    color: Color,
    title: String,
    value: Double
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("R$ %.2f".format(value), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CategoryBarCard(
    title: String,
    transactions: List<Transaction>,
    type: String
) {
    val items = remember(transactions, type) {
        val map = mutableMapOf<String, Double>()
        transactions
            .filter { it.type == type }
            .forEach { t ->
                val key = t.category.trim().ifBlank { "Sem categoria" }
                map[key] = (map[key] ?: 0.0) + t.value
            }

        map.entries
            .sortedByDescending { it.value }
            .take(6)
            .mapIndexed { index, entry ->
                CategoryBarItem(index.toFloat(), entry.key, entry.value.toFloat())
            }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
        elevation = CardDefaults.cardElevation(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))

            if (items.isEmpty()) {
                Text("Sem dados neste período.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                return@Column
            }

            AndroidView(
                factory = { context ->
                    MpBarChart(context).apply {
                        description.isEnabled = false
                        legend.isEnabled = false

                        axisRight.isEnabled = false
                        axisLeft.setDrawGridLines(true)
                        axisLeft.textColor = AndroidColor.parseColor("#203A43")

                        xAxis.setDrawGridLines(false)
                        xAxis.textColor = AndroidColor.parseColor("#203A43")
                        xAxis.granularity = 1f
                        xAxis.setDrawAxisLine(false)

                        setFitBars(true)
                        setExtraOffsets(12f, 12f, 12f, 6f)
                    }
                },
                update = { chart ->
                    val entries = items.map { BarEntry(it.x, it.value) }

                    val dataSet = BarDataSet(entries, "").apply {
                        valueTextSize = 12f
                        valueTextColor = AndroidColor.parseColor("#203A43")
                        color = if (type == "EXPENSE") AndroidColor.parseColor("#E74C3C")
                        else AndroidColor.parseColor("#2ECC71")
                    }

                    chart.xAxis.valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            val idx = value.toInt()
                            return items.getOrNull(idx)?.label ?: ""
                        }
                    }

                    chart.data = BarData(dataSet).apply { barWidth = 0.7f }
                    chart.setVisibleXRangeMaximum(6f)
                    chart.animateY(800)
                    chart.invalidate()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            )
        }
    }
}

private data class CategoryBarItem(
    val x: Float,
    val label: String,
    val value: Float
)

// ---- LISTA AGRUPADA ----
private sealed class TxRow {
    data class Header(val title: String) : TxRow()
    data class Item(val transaction: Transaction) : TxRow()
}

private fun buildTransactionRows(list: List<Transaction>): List<TxRow> {
    if (list.isEmpty()) return emptyList()

    val rows = mutableListOf<TxRow>()
    var lastHeader: String? = null

    for (t in list) {
        val header = headerForDate(t.date)
        if (header != lastHeader) {
            rows.add(TxRow.Header(header))
            lastHeader = header
        }
        rows.add(TxRow.Item(t))
    }
    return rows
}

private fun headerForDate(timeMillis: Long): String {
    val cal = Calendar.getInstance()
    val now = Calendar.getInstance()

    cal.timeInMillis = timeMillis

    val isToday =
        cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)

    if (isToday) return "Hoje"

    val yesterday = Calendar.getInstance().apply {
        timeInMillis = now.timeInMillis
        add(Calendar.DAY_OF_YEAR, -1)
    }

    val isYesterday =
        cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)

    if (isYesterday) return "Ontem"

    val fmt = SimpleDateFormat("dd MMM", Locale("pt", "BR"))
    return fmt.format(Date(timeMillis))
}

@Composable
private fun TransactionDayHeader(title: String) {
    Text(
        text = title.uppercase(Locale("pt", "BR")),
        color = Color.White.copy(alpha = 0.85f),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}