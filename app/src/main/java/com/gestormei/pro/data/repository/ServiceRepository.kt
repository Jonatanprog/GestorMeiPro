package com.gestormei.pro.data.repository

import com.gestormei.pro.data.model.Service
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ServiceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun uid(): String = auth.currentUser?.uid ?: ""

    fun listenServices(
        onUpdate: (List<Service>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return db.collection("users")
            .document(uid())
            .collection("services")
            .orderBy("createdAt")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Service::class.java)?.copy(id = doc.id)
                }.orEmpty()
                onUpdate(list)
            }
    }

    fun addService(service: Service, onDone: () -> Unit, onError: (Exception) -> Unit) {
        val ref = db.collection("users")
            .document(uid())
            .collection("services")
            .document()

        ref.set(service.copy(id = ref.id))
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onError(it) }
    }

    fun updateService(service: Service, onDone: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("users")
            .document(uid())
            .collection("services")
            .document(service.id)
            .set(service)
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onError(it) }
    }

    fun deleteService(serviceId: String, onDone: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("users")
            .document(uid())
            .collection("services")
            .document(serviceId)
            .delete()
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onError(it) }
    }
}