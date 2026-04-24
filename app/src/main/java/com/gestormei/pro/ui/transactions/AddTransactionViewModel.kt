package com.gestormei.pro.ui.transactions

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.repository.FinancialRepository

class AddTransactionViewModel : ViewModel() {

    private val repository = FinancialRepository()

    fun addRevenue(value: Double, description: String) {
        repository.addRevenue(value = value, description = description)
    }

    fun addExpense(value: Double, description: String) {
        repository.addExpense(value = value, description = description)
    }
}