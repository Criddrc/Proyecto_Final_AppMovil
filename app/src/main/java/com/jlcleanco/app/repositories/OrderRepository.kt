package com.jlcleanco.app.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.jlcleanco.app.models.Order
import kotlinx.coroutines.tasks.await

class OrderRepository {
    private val db = FirebaseFirestore.getInstance()
    private val ordersCollection = db.collection("orders")

    suspend fun getAllOrders(): List<Order> {
        return try {
            ordersCollection.get().await().toObjects(Order::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}