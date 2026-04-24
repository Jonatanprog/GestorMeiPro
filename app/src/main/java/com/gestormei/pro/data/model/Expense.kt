package com.gestormei.pro.data.model

data class Expense(
    val id: String = "",
    val value: Double = 0.0,
    val description: String = "",
    val date: Long = System.currentTimeMillis()
)