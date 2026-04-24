package com.gestormei.pro.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.gestormei.pro.data.model.User
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val db = FirebaseFirestore.getInstance()

    suspend fun createUser(user: User) {
        db.collection("users")
            .document(user.uid)
            .set(user)
            .await()
    }
}