package com.jlcleanco.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.jlcleanco.app.adapters.AdminUserAdapter
import com.jlcleanco.app.databinding.ActivityAdminUsersBinding
import com.jlcleanco.app.repositories.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminUsersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminUsersBinding
    private lateinit var userRepository: UserRepository
    private lateinit var adminUserAdapter: AdminUserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminUsersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userRepository = UserRepository()

        setupToolbar()
        setupRecyclerView()
        loadUsers()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        adminUserAdapter = AdminUserAdapter(emptyList())
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@AdminUsersActivity)
            adapter = adminUserAdapter
        }
    }

    private fun loadUsers() {
        CoroutineScope(Dispatchers.Main).launch {
            val users = userRepository.getAllUsers()
            adminUserAdapter.updateUsers(users)
        }
    }
}