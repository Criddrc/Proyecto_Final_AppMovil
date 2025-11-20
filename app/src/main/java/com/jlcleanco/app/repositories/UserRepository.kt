package com.jlcleanco.app.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.jlcleanco.app.models.User
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    suspend fun createUser(user: User): Boolean {
        return try {
            usersCollection.document(user.id).set(user.toMap()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getUserById(userId: String): User? {
        return try {
            val document = usersCollection.document(userId).get().await()
            if (document.exists()) {
                User.fromFirestore(document.id, document.data!!)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getAllUsers(): List<User> {
        return try {
            usersCollection.get().await().toObjects(User::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateUser(userId: String, updates: Map<String, Any>): Boolean {
        return try {
            usersCollection.document(userId).update(updates).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun checkEmailExists(email: String): Boolean {
        return try {
            val query = usersCollection.whereEqualTo("email", email).get().await()
            !query.isEmpty
        } catch (e: Exception) {
            false
        }
    }
}