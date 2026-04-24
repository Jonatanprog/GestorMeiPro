package com.gestormei.pro.ui.ai

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.model.Service
import com.gestormei.pro.data.repository.ClientRepository
import com.gestormei.pro.data.repository.ServiceRepository
import com.gestormei.pro.domain.model.Client
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AiLookupsState(
    val loading: Boolean = false,
    val error: String? = null,
    val services: List<Service> = emptyList(),
    val clients: List<Client> = emptyList()
)

class AiLookupsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val serviceRepo = ServiceRepository(db, auth)
    private val clientRepo = ClientRepository(db, auth)

    private var servicesListener: ListenerRegistration? = null
    private var clientsListener: ListenerRegistration? = null

    private val _state = MutableStateFlow(AiLookupsState(loading = true))
    val state: StateFlow<AiLookupsState> = _state.asStateFlow()

    init {
        startListening()
    }

    private fun startListening() {
        _state.value = _state.value.copy(loading = true, error = null)

        servicesListener = serviceRepo.listenServices(
            onUpdate = { list ->
                _state.value = _state.value.copy(
                    services = list,
                    loading = false,
                    error = null
                )
            },
            onError = { e ->
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Erro ao carregar serviços"
                )
            }
        )

        clientsListener = clientRepo.listenClients(
            onUpdate = { list ->
                _state.value = _state.value.copy(
                    clients = list,
                    loading = false,
                    error = null
                )
            },
            onError = { e ->
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Erro ao carregar clientes"
                )
            }
        )
    }

    override fun onCleared() {
        servicesListener?.remove()
        clientsListener?.remove()
        super.onCleared()
    }
}