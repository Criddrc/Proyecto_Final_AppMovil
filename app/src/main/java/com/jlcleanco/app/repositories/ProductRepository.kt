package com.jlcleanco.app.repositories

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.jlcleanco.app.models.Product
import kotlinx.coroutines.tasks.await

class ProductRepository {
    private val db = FirebaseFirestore.getInstance()
    private val productsCollection = db.collection("products")

    companion object {
        private const val TAG = "ProductRepository"
    }

    suspend fun getAllProducts(): List<Product> {
        return try {
            productsCollection.get().await().toObjects(Product::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener productos", e)
            emptyList()
        }
    }

    suspend fun addProduct(product: Product): Boolean {
        return try {
            productsCollection.add(product).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error al agregar producto", e)
            false
        }
    }

    suspend fun updateProduct(product: Product): Boolean {
        return try {
            productsCollection.document(product.id).set(product).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error al actualizar producto", e)
            false
        }
    }

    suspend fun deleteProduct(productId: String): Boolean {
        return try {
            productsCollection.document(productId).delete().await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error al eliminar producto", e)
            false
        }
    }
    suspend fun getCategories(): List<String> {
        return try {
            Log.d(TAG, "Obteniendo categorías...")

            val query = productsCollection
                .whereEqualTo("available", true)
                .get()
                .await()

            val categories = query.documents
                .mapNotNull { it.getString("category") }
                .distinct()
                .sorted()

            Log.d(TAG, "Categorías encontradas: $categories")
            categories

        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener categorías: ${e.message}", e)
            emptyList()
        }
    }
}