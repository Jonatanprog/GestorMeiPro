package com.gestormei.pro.ui.clients

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.model.Transaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class ClientFinanceUiState(
    val loading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val revenue: Double = 0.0,
    val expense: Double = 0.0,
    val profit: Double = 0.0,
    val error: String? = null
)

class ClientFinanceViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var registration: ListenerRegistration? = null

    private val _uiState = MutableStateFlow(ClientFinanceUiState())
    val uiState: StateFlow<ClientFinanceUiState> = _uiState

    private fun uid(): String = auth.currentUser?.uid ?: ""

    fun listenClientTransactions(clientId: String) {
        _uiState.update { it.copy(loading = true, error = null) }
        registration?.remove()

        registration = db.collection("users")
            .document(uid())
            .collection("transactions")
            .whereEqualTo("clientId", clientId)
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    _uiState.update { it.copy(loading = false, error = e.message ?: "Erro ao carregar histórico") }
                    return@addSnapshotListener
                }

                val list: List<Transaction> = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                }.orEmpty().sortedByDescending { it.date }

                val rev = list.filter { it.type == "REVENUE" }.sumOf { it.value }
                val exp = list.filter { it.type == "EXPENSE" }.sumOf { it.value }
                val profit = rev - exp

                _uiState.update {
                    it.copy(
                        loading = false,
                        transactions = list,
                        revenue = rev,
                        expense = exp,
                        profit = profit,
                        error = null
                    )
                }
            }
    }

    override fun onCleared() {
        registration?.remove()
        super.onCleared()
    }
}