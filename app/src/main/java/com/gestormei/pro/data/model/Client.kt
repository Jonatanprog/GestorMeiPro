package com.gestormei.pro.domain.model

data class Client(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val notes: String = "",
    val paymentStatus: String = PaymentStatus.PENDING, // PENDING / PAID / OVERDUE
    val createdAt: Long = System.currentTimeMillis()
)

object PaymentStatus {
    const val PENDING = "PENDING"
    const val PAID = "PAID"
    const val OVERDUE = "OVERDUE"
}