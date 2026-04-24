package com.gestormei.pro.ui.ai

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.repository.FinancialRepository
import com.gestormei.pro.data.repository.RevenueStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AiPriceUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val stats: RevenueStats? = null
)

class AiPriceInsightsViewModel : ViewModel() {

    private val repo = FinancialRepository()

    private val _state = MutableStateFlow(AiPriceUiState())
    val state: StateFlow<AiPriceUiState> = _state.asStateFlow()

    fun loadStats(
        startMillis: Long,
        endMillis: Long,
        category: String?,
        clientId: String?
    ) {
        _state.value = AiPriceUiState(loading = true)

        repo.fetchRevenueStats(
            startMillis = startMillis,
            endMillis = endMillis,
            category = category,
            clientId = clientId,
            onSuccess = { stats ->
                _state.value = AiPriceUiState(
                    loading = false,
                    stats = stats,
                    error = null
                )
            },
            onError = { e ->
                _state.value = AiPriceUiState(
                    loading = false,
                    stats = null,
                    error = e.message ?: "Erro ao buscar dados"
                )
            }
        )
    }

    fun clear() {
        _state.value = AiPriceUiState()
    }
}