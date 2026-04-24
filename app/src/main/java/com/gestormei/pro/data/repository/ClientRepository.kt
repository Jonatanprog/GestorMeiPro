package com.gestormei.pro.data.repository

import com.gestormei.pro.domain.model.Client
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.auth.FirebaseAuth

class ClientRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun uid(): String = auth.currentUser?.uid ?: ""

    fun listenClients(onUpdate: (List<Client>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return db.collection("users")
            .document(uid())
            .collection("clients")
            .orderBy("createdAt")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Client::class.java)?.copy(id = doc.id)
                }.orEmpty()
                onUpdate(list)
            }
    }

    fun addClient(client: Client, onDone: () -> Unit, onError: (Exception) -> Unit) {
        val ref = db.collection("users")
            .document(uid())
            .collection("clients")
            .document()

        ref.set(client.copy(id = ref.id))
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onError(it) }
    }

    fun updateClient(client: Client, onDone: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("users")
            .document(uid())
            .collection("clients")
            .document(client.id)
            .set(client)
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onError(it) }
    }

    fun deleteClient(clientId: String, onDone: () -> Unit, onError: (Exception) -> Unit) {
        db.collection("users")
            .document(uid())
            .collection("clients")
            .document(clientId)
            .delete()
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onError(it) }
    }
}