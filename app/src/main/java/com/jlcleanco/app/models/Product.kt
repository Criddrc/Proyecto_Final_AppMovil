package com.jlcleanco.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Locale

@Parcelize
data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val description: String = "",
    val category: String = "",
    val stock: Int = 0,
    val available: Boolean = true
) : Parcelable {
    constructor() : this("", "", 0.0, "", "", "", 0, true)

    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "name" to name,
            "description" to description,
            "price" to price,
            "category" to category,
            "stock" to stock,
            "available" to available,
            "imageUrl" to imageUrl
        )
    }

    companion object {
        fun fromFirestore(documentId: String, data: Map<String, Any>): Product {
            return Product(
                id = documentId,
                name = data["name"] as? String ?: "",
                description = data["description"] as? String ?: "",
                price = (data["price"] as? Number)?.toDouble() ?: 0.0,
                category = data["category"] as? String ?: "",
                stock = (data["stock"] as? Number)?.toInt() ?: 0,
                available = data["available"] as? Boolean ?: true,
                imageUrl = data["imageUrl"] as? String ?: data["inageltrl"] as? String ?: ""
            )
        }

        fun formatPrice(price: Double): String {
            return "$${String.format(Locale.US, "%,.0f", price)}"
        }
    }
}