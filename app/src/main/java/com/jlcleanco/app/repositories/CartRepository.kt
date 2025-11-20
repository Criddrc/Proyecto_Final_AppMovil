package com.jlcleanco.app.repositories

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jlcleanco.app.models.CartItem
import com.jlcleanco.app.models.Product
import kotlinx.coroutines.tasks.await

class CartRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    private fun getCartCollection() = db.collection("carts")

    suspend fun getCartItems(): List<CartItem> {
        val userId = getCurrentUserId() ?: return emptyList()
        val cartItems = mutableListOf<CartItem>()

        val cartSnapshot = getCartCollection().document(userId).collection("items").get().await()

        for (document in cartSnapshot.documents) {
            val productId = document.getString("productId")
            val quantity = document.getLong("quantity")?.toInt() ?: 0

            if (productId != null && quantity > 0) {
                val productSnapshot = db.collection("products").document(productId).get().await()
                val product = productSnapshot.toObject(Product::class.java)
                if (product != null) {
                    cartItems.add(CartItem(product, quantity))
                }
            }
        }
        return cartItems
    }

    suspend fun addProductToCart(productId: String, quantity: Int = 1): Boolean {
        val userId = getCurrentUserId() ?: return false

        return try {
            val cartItemRef = getCartCollection()
                .document(userId)
                .collection("items")
                .document(productId)

            db.runTransaction { transaction ->
                val snapshot = transaction.get(cartItemRef)
                if (snapshot.exists()) {
                    val currentQuantity = snapshot.getLong("quantity") ?: 0L
                    val newQuantity = currentQuantity + quantity
                    transaction.update(cartItemRef, "quantity", newQuantity)
                } else {
                    val data = hashMapOf(
                        "productId" to productId,
                        "quantity" to quantity,
                        "addedAt" to System.currentTimeMillis()  // Agregar timestamp
                    )
                    transaction.set(cartItemRef, data)
                }
            }.await()
            true
        } catch (e: Exception) {
            Log.e("CartRepository", "Error al agregar producto: ${e.message}", e)
            false
        }
    }

    suspend fun removeProductFromCart(productId: String) {
        val userId = getCurrentUserId() ?: return
        getCartCollection().document(userId).collection("items").document(productId).delete().await()
    }

    suspend fun updateProductQuantity(productId: String, newQuantity: Int) {
        val userId = getCurrentUserId() ?: return
        if (newQuantity > 0) {
            getCartCollection().document(userId).collection("items").document(productId)
                .update("quantity", newQuantity).await()
        } else {
            removeProductFromCart(productId)
        }
    }
}