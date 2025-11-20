package com.jlcleanco.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.jlcleanco.app.adapters.AdminOrderAdapter
import com.jlcleanco.app.databinding.ActivityAdminOrdersBinding
import com.jlcleanco.app.repositories.OrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrdersBinding
    private lateinit var orderRepository: OrderRepository
    private lateinit var adminOrderAdapter: AdminOrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderRepository = OrderRepository()

        setupToolbar()
        setupRecyclerView()
        loadOrders()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        adminOrderAdapter = AdminOrderAdapter(emptyList())
        binding.rvOrders.apply {
            layoutManager = LinearLayoutManager(this@AdminOrdersActivity)
            adapter = adminOrderAdapter
        }
    }

    private fun loadOrders() {
        CoroutineScope(Dispatchers.Main).launch {
            val orders = orderRepository.getAllOrders()
            adminOrderAdapter.updateOrders(orders)
        }
    }
}