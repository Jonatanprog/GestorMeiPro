package com.gestormei.pro.data.repository

import com.gestormei.pro.data.model.Transaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore



data class RevenueStats(
    val count: Int,
    val avg: Double,
    val median: Double,
    val p25: Double,
    val p75: Double,
    val min: Double,
    val max: Double
)
class FinancialRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun addRevenue(value: Double, description: String, category: String = "") {
        saveTransaction(
            Transaction(
                description = description,
                value = value,
                type = "REVENUE",
                category = category,
                date = System.currentTimeMillis()
            )
        )
    }

    fun addExpense(value: Double, description: String, category: String = "") {
        saveTransaction(
            Transaction(
                description = description,
                value = value,
                type = "EXPENSE",
                category = category,
                date = System.currentTimeMillis()
            )
        )
    }

    private fun saveTransaction(transaction: Transaction) {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("users")
            .document(userId)
            .collection("transactions")
            .add(transaction)
    }


    fun fetchRevenueStats(
        startMillis: Long,
        endMillis: Long,
        category: String?,
        clientId: String?,
        onSuccess: (RevenueStats) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        val userId = auth.currentUser?.uid ?: run {
            onError(IllegalStateException("Usuário não logado"))
            return
        }

        var query = firestore.collection("users")
            .document(userId)
            .collection("transactions")
            .whereEqualTo("type", "REVENUE")
            .whereGreaterThanOrEqualTo("date", startMillis)
            .whereLessThanOrEqualTo("date", endMillis)

        val cat = category?.trim().orEmpty()
        if (cat.isNotEmpty()) {
            query = query.whereEqualTo("category", cat)
        }

        val cid = clientId?.trim().orEmpty()
        if (cid.isNotEmpty()) {
            query = query.whereEqualTo("clientId", cid)
        }

        query.get()
            .addOnSuccessListener { snapshot ->
                val values = snapshot.documents.mapNotNull { doc ->
                    val t = doc.toObject(Transaction::class.java)
                    t?.value
                }.filter { it > 0.0 }
                    .sorted()

                if (values.isEmpty()) {
                    onSuccess(
                        RevenueStats(
                            count = 0,
                            avg = 0.0,
                            median = 0.0,
                            p25 = 0.0,
                            p75 = 0.0,
                            min = 0.0,
                            max = 0.0
                        )
                    )
                    return@addOnSuccessListener
                }

                fun percentile(p: Double): Double {
                    if (values.size == 1) return values.first()
                    val idx = (p * (values.size - 1)).coerceIn(0.0, (values.size - 1).toDouble())
                    val lo = idx.toInt()
                    val hi = (lo + 1).coerceAtMost(values.size - 1)
                    val w = idx - lo
                    return values[lo] * (1 - w) + values[hi] * w
                }

                val avg = values.sum() / values.size
                val median = percentile(0.50)
                val p25 = percentile(0.25)
                val p75 = percentile(0.75)

                onSuccess(
                    RevenueStats(
                        count = values.size,
                        avg = avg,
                        median = median,
                        p25 = p25,
                        p75 = p75,
                        min = values.first(),
                        max = values.last()
                    )
                )
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }
}
