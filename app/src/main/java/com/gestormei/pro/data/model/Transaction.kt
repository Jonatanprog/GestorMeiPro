package com.gestormei.pro.data.model

data class Transaction(
    val id: String = "",
    val description: String = "",
    val value: Double = 0.0,
    val type: String = "",        // "REVENUE" | "EXPENSE"
    val category: String = "",
    val date: Long = System.currentTimeMillis(),
    val clientId: String = ""      // NOVO: vínculo cliente → receita/despesa (opcional)
)