package com.gestormei.pro.ui.auth

import androidx.lifecycle.ViewModel
import com.gestormei.pro.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onError(task.exception?.message ?: "Erro ao logar")
                }
            }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val firebaseUser = auth.currentUser

                    if (firebaseUser != null) {

                        val user = User(
                            uid = firebaseUser.uid,
                            name = name,
                            email = email
                        )

                        db.collection("users")
                            .document(firebaseUser.uid)
                            .set(user)
                    }

                    onSuccess()

                } else {
                    onError(task.exception?.message ?: "Erro ao cadastrar")
                }
            }
    }
}