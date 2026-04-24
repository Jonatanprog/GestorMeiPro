package com.gestormei.pro.ui.services

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.model.Service
import com.gestormei.pro.data.repository.ServiceRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class ServiceUiState(
    val loading: Boolean = true,
    val services: List<Service> = emptyList(),
    val error: String? = null
)

class ServiceViewModel : ViewModel() {

    private val repo = ServiceRepository(
        db = FirebaseFirestore.getInstance(),
        auth = FirebaseAuth.getInstance()
    )

    private var registration: ListenerRegistration? = null

    private val _uiState = MutableStateFlow(ServiceUiState())
    val uiState: StateFlow<ServiceUiState> = _uiState

    init {
        listen()
    }

    private fun listen() {
        _uiState.update { it.copy(loading = true, error = null) }
        registration?.remove()
        registration = repo.listenServices(
            onUpdate = { list -> _uiState.update { it.copy(loading = false, services = list, error = null) } },
            onError = { e -> _uiState.update { it.copy(loading = false, error = e.message ?: "Erro ao carregar serviços") } }
        )
    }

    fun addService(service: Service, onDone: () -> Unit) {
        _uiState.update { it.copy(error = null) }
        repo.addService(
            service = service,
            onDone = onDone,
            onError = { e -> _uiState.update { it.copy(error = e.message ?: "Erro ao salvar serviço") } }
        )
    }

    fun deleteService(serviceId: String) {
        repo.deleteService(
            serviceId = serviceId,
            onDone = {},
            onError = { e -> _uiState.update { it.copy(error = e.message ?: "Erro ao excluir serviço") } }
        )
    }

    override fun onCleared() {
        registration?.remove()
        super.onCleared()
    }
}