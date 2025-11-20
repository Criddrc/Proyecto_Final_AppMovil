package com.jlcleanco.app.models

import java.util.*

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "user", // "user" o "admin"
    val createdAt: Long = System.currentTimeMillis()
) {
    // Constructor secundario para facilitar la creación desde Firestore
    constructor() : this("", "", "", "", "user", System.currentTimeMillis())

    // Función para convertir a Map (para Firestore)
    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "name" to name,
            "email" to email,
            "phone" to phone,
            "role" to role,
            "createdAt" to createdAt
        )
    }

    companion object {
        // Función para crear User desde DocumentSnapshot de Firestore
        fun fromFirestore(documentId: String, data: Map<String, Any>): User {
            return User(
                id = documentId,
                name = data["name"] as? String ?: "",
                email = data["email"] as? String ?: "",
                phone = data["phone"] as? String ?: "",
                role = data["role"] as? String ?: "user",
                createdAt = (data["createdAt"] as? Long) ?: System.currentTimeMillis()
            )
        }
    }
}