package com.gestormei.pro.ui.reports

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.model.Transaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar

enum class ReportPeriod { TODAY, LAST_7_DAYS, MONTH, YEAR }

data class ReportsUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val period: ReportPeriod = ReportPeriod.MONTH,

    // ✅ todas (do Firestore)
    val allTransactions: List<Transaction> = emptyList(),

    // ✅ filtradas pelo período (usadas para PDF/CSV/Top lists)
    val filteredTransactions: List<Transaction> = emptyList(),

    val revenue: Double = 0.0,
    val expense: Double = 0.0,
    val profit: Double = 0.0,

    val topExpenseCategories: List<Pair<String, Double>> = emptyList(),
    val topRevenueCategories: List<Pair<String, Double>> = emptyList(),

    // ✅ Top clientes por receita no período
    val topClients: List<Pair<String, Double>> = emptyList(), // (clientName, totalRevenue)
    val clientsCount: Int = 0
)

private data class ClientMini(
    val id: String = "",
    val name: String = ""
)

class ReportsViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState

    // cache simples: clientId -> name
    private var clientNameMap: Map<String, String> = emptyMap()

    init {
        listenClients()
        listenTransactions()
    }

    fun setPeriod(period: ReportPeriod) {
        _uiState.value = _uiState.value.copy(period = period)
        recompute(_uiState.value.allTransactions)
    }

    private fun listenClients() {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("users")
            .document(userId)
            .collection("clients")
            .addSnapshotListener { snapshot, _ ->
                val map = snapshot?.documents?.associate { doc ->
                    val name = doc.getString("name") ?: ""
                    doc.id to name
                } ?: emptyMap()

                clientNameMap = map
                _uiState.value = _uiState.value.copy(clientsCount = map.size)

                // recalcula top clientes com nomes atualizados
                recompute(_uiState.value.allTransactions)
            }
    }

    private fun listenTransactions() {
        val userId = auth.currentUser?.uid ?: run {
            _uiState.value = _uiState.value.copy(loading = false, error = "Usuário não autenticado.")
            return
        }

        firestore.collection("users")
            .document(userId)
            .collection("transactions")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _uiState.value = _uiState.value.copy(loading = false, error = e.message ?: "Erro ao carregar.")
                    return@addSnapshotListener
                }

                val all = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                }?.sortedByDescending { it.date } ?: emptyList()

                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = null,
                    allTransactions = all
                )

                recompute(all)
            }
    }

    private fun recompute(all: List<Transaction>) {
        val filtered = filterByPeriod(all, _uiState.value.period)

        val revenue = filtered.filter { it.type == "REVENUE" }.sumOf { it.value }
        val expense = filtered.filter { it.type == "EXPENSE" }.sumOf { it.value }
        val profit = revenue - expense

        val topExpenseCategories = aggregateByCategory(filtered, "EXPENSE")
        val topRevenueCategories = aggregateByCategory(filtered, "REVENUE")
        val topClients = aggregateTopClients(filtered)

        _uiState.value = _uiState.value.copy(
            filteredTransactions = filtered,
            revenue = revenue,
            expense = expense,
            profit = profit,
            topExpenseCategories = topExpenseCategories,
            topRevenueCategories = topRevenueCategories,
            topClients = topClients
        )
    }

    private fun aggregateByCategory(list: List<Transaction>, type: String): List<Pair<String, Double>> {
        val map = mutableMapOf<String, Double>()
        list.filter { it.type == type }.forEach { t ->
            val key = t.category.trim().ifBlank { "Sem categoria" }
            map[key] = (map[key] ?: 0.0) + t.value
        }
        return map.entries
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key to it.value }
    }

    private fun aggregateTopClients(filtered: List<Transaction>): List<Pair<String, Double>> {
        val map = mutableMapOf<String, Double>() // name -> sum
        filtered.filter { it.type == "REVENUE" }.forEach { t ->
            val name = clientNameMap[t.clientId]?.takeIf { it.isNotBlank() } ?: "Sem cliente"
            map[name] = (map[name] ?: 0.0) + t.value
        }

        return map.entries
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key to it.value }
    }

    private fun filterByPeriod(list: List<Transaction>, period: ReportPeriod): List<Transaction> {
        val now = Calendar.getInstance()

        return list.filter { t ->
            val cal = Calendar.getInstance().apply { timeInMillis = t.date }

            when (period) {
                ReportPeriod.TODAY ->
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                            cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)

                ReportPeriod.LAST_7_DAYS ->
                    t.date >= now.timeInMillis - (7L * 24 * 60 * 60 * 1000)

                ReportPeriod.MONTH ->
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                            cal.get(Calendar.MONTH) == now.get(Calendar.MONTH)

                ReportPeriod.YEAR ->
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
            }
        }
    }
}