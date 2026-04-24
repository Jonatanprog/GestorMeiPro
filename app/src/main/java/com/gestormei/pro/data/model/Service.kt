package com.gestormei.pro.data.model

data class Service(
    val id: String = "",
    val name: String = "",
    val basePrice: Double = 0.0,
    val durationMinutes: Int = 60,
    val category: String = "",
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)