package com.jlcleanco.app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.jlcleanco.app.databinding.ActivityMainBinding
import com.jlcleanco.app.models.User
import com.jlcleanco.app.repositories.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var userRepository: UserRepository
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        userRepository = UserRepository()

        checkAuthentication()
        setupClickListeners()
    }

    private fun checkAuthentication() {
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        loadUserData(firebaseUser.uid)
    }

    private fun loadUserData(userId: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val user = withContext(Dispatchers.IO) {
                    userRepository.getUserById(userId)
                }

                if (user != null) {
                    currentUser = user
                    displayUserInfo(user)
                } else {
                    Toast.makeText(this@MainActivity, "Error al cargar datos del usuario", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayUserInfo(user: User) {
        binding.tvUserName.text = user.name
        if (user.role == "admin") {
            binding.btnProfile.text = "Panel de Admin"
        }
    }

    private fun setupClickListeners() {
        binding.btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        binding.btnProfile.setOnClickListener {
            if (currentUser?.role == "admin") {
                val intent = Intent(this, AdminDashboardActivity::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Funcionalidad solo para administradores", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnProducts.setOnClickListener {
            val intent = Intent(this, ProductsActivity::class.java)
            startActivity(intent)
        }
    }
}