package com.gestormei.pro.ui.dashboard

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.model.Transaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar

enum class PeriodFilter {
    TODAY,
    LAST_7_DAYS,
    MONTH,
    YEAR
}

class DashboardViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ✅ lista completa (todas as transações)
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    // ✅ lista filtrada pelo período selecionado (o que o dashboard deve exibir)
    private val _filteredTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val filteredTransactions: StateFlow<List<Transaction>> = _filteredTransactions

    private val _revenue = MutableStateFlow(0.0)
    val revenue: StateFlow<Double> = _revenue

    private val _expense = MutableStateFlow(0.0)
    val expense: StateFlow<Double> = _expense

    private val _profit = MutableStateFlow(0.0)
    val profit: StateFlow<Double> = _profit

    private val _selectedPeriod = MutableStateFlow(PeriodFilter.MONTH)
    val selectedPeriod: StateFlow<PeriodFilter> = _selectedPeriod

    init {
        listenTransactions()
    }

    fun setPeriod(period: PeriodFilter) {
        _selectedPeriod.value = period
        applyPeriodAndRecalculate(_transactions.value)
    }

    fun addExpense(value: Double, description: String, clientId: String = "", category: String = "") {
        saveTransaction(value, description, "EXPENSE", clientId, category)
    }

    fun addRevenue(value: Double, description: String, clientId: String = "", category: String = "") {
        saveTransaction(value, description, "REVENUE", clientId, category)
    }

    private fun saveTransaction(
        value: Double,
        description: String,
        type: String,
        clientId: String = "",
        category: String = ""
    ) {
        val userId = auth.currentUser?.uid ?: return

        val transaction = Transaction(
            description = description,
            value = value,
            type = type,
            category = category,
            date = System.currentTimeMillis(),
            clientId = clientId
        )

        firestore.collection("users")
            .document(userId)
            .collection("transactions")
            .add(transaction)
    }

    private fun listenTransactions() {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("users")
            .document(userId)
            .collection("transactions")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                    }
                        // ✅ mais recente primeiro (melhora UX)
                        .sortedByDescending { it.date }

                    _transactions.value = list
                    applyPeriodAndRecalculate(list)
                }
            }
    }

    private fun applyPeriodAndRecalculate(all: List<Transaction>) {
        val filtered = filterBySelectedPeriod(all)
        _filteredTransactions.value = filtered
        calculateTotals(filtered)
    }

    private fun filterBySelectedPeriod(list: List<Transaction>): List<Transaction> {
        val now = Calendar.getInstance()

        return list.filter { transaction ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = transaction.date

            when (_selectedPeriod.value) {

                PeriodFilter.TODAY ->
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                            cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)

                PeriodFilter.LAST_7_DAYS ->
                    transaction.date >= now.timeInMillis - (7L * 24 * 60 * 60 * 1000)

                PeriodFilter.MONTH ->
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                            cal.get(Calendar.MONTH) == now.get(Calendar.MONTH)

                PeriodFilter.YEAR ->
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
            }
        }
    }

    private fun calculateTotals(list: List<Transaction>) {
        var totalRevenue = 0.0
        var totalExpense = 0.0

        list.forEach { transaction ->
            if (transaction.type == "REVENUE") totalRevenue += transaction.value
            if (transaction.type == "EXPENSE") totalExpense += transaction.value
        }

        _revenue.value = totalRevenue
        _expense.value = totalExpense
        _profit.value = totalRevenue - totalExpense
    }
}