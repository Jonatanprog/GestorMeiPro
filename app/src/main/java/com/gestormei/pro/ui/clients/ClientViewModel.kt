package com.gestormei.pro.ui.clients

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.repository.ClientRepository
import com.gestormei.pro.domain.model.Client
import com.gestormei.pro.domain.model.PaymentStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class ClientUiState(
    val loading: Boolean = false,
    val clients: List<Client> = emptyList(),
    val error: String? = null
)

class ClientViewModel : ViewModel() {

    private val repo = ClientRepository(
        db = FirebaseFirestore.getInstance(),
        auth = FirebaseAuth.getInstance()
    )

    private var registration: ListenerRegistration? = null

    private val _uiState = MutableStateFlow(ClientUiState(loading = true))
    val uiState: StateFlow<ClientUiState> = _uiState

    init {
        listen()
    }

    private fun listen() {
        _uiState.update { it.copy(loading = true, error = null) }
        registration?.remove()
        registration = repo.listenClients(
            onUpdate = { list ->
                _uiState.update { it.copy(loading = false, clients = list, error = null) }
            },
            onError = { e ->
                _uiState.update { it.copy(loading = false, error = e.message ?: "Erro ao carregar clientes") }
            }
        )
    }

    fun addClient(client: Client, onDone: () -> Unit) {
        _uiState.update { it.copy(error = null) }
        repo.addClient(
            client = client,
            onDone = onDone,
            onError = { e -> _uiState.update { it.copy(error = e.message ?: "Erro ao salvar cliente") } }
        )
    }

    fun updatePaymentStatus(client: Client, status: String) {
        repo.updateClient(
            client = client.copy(paymentStatus = status),
            onDone = {},
            onError = { e -> _uiState.update { it.copy(error = e.message ?: "Erro ao atualizar status") } }
        )
    }

    fun deleteClient(clientId: String) {
        repo.deleteClient(
            clientId = clientId,
            onDone = {},
            onError = { e -> _uiState.update { it.copy(error = e.message ?: "Erro ao excluir cliente") } }
        )
    }

    override fun onCleared() {
        registration?.remove()
        super.onCleared()
    }

    fun badgeText(status: String): String = when (status) {
        PaymentStatus.PAID -> "Pago"
        PaymentStatus.OVERDUE -> "Atrasado"
        else -> "Pendente"
    }
}