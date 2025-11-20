package com.jlcleanco.app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.jlcleanco.app.databinding.ActivityRegisterBinding
import com.jlcleanco.app.models.User
import com.jlcleanco.app.repositories.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        userRepository = UserRepository()

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (!validateInputs(name, phone, email, password)) {
            return
        }

        showLoading(true)

        // Usar Coroutines para operaciones asíncronas
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Verificar si el email ya existe
                val emailExists = withContext(Dispatchers.IO) {
                    userRepository.checkEmailExists(email)
                }

                if (emailExists) {
                    showLoading(false)
                    Toast.makeText(this@RegisterActivity, "Este email ya está registrado", Toast.LENGTH_LONG).show()
                    return@launch
                }

                // Crear usuario en Authentication
                val authResult = withContext(Dispatchers.IO) {
                    auth.createUserWithEmailAndPassword(email, password).await()
                }

                val user = authResult.user
                if (user != null) {
                    // Actualizar perfil con nombre
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()

                    user.updateProfile(profileUpdates).await()

                    // Crear objeto User
                    val newUser = User(
                        id = user.uid,
                        name = name,
                        email = email,
                        phone = phone,
                        role = "user",
                        createdAt = System.currentTimeMillis()
                    )

                    // Guardar en Firestore
                    val success = withContext(Dispatchers.IO) {
                        userRepository.createUser(newUser)
                    }

                    if (success) {
                        showLoading(false)
                        Toast.makeText(this@RegisterActivity, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                        navigateToMainActivity()
                    } else {
                        showLoading(false)
                        Toast.makeText(this@RegisterActivity, "Error al guardar datos del usuario", Toast.LENGTH_LONG).show()
                        // Opcional: eliminar usuario de Auth si falla Firestore
                        user.delete().await()
                    }
                }
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(this@RegisterActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun validateInputs(name: String, phone: String, email: String, password: String): Boolean {
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return false
        }

        if (password.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Por favor, ingresa un email válido", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnRegister.isEnabled = !show
    }
}