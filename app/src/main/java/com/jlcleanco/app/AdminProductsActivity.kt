package com.jlcleanco.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.jlcleanco.app.adapters.AdminProductAdapter
import com.jlcleanco.app.databinding.ActivityAdminProductsBinding
import com.jlcleanco.app.models.Product
import com.jlcleanco.app.repositories.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminProductsBinding
    private lateinit var productRepository: ProductRepository
    private lateinit var adminProductAdapter: AdminProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productRepository = ProductRepository()

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        adminProductAdapter = AdminProductAdapter(
            emptyList(),
            onEditClick = { product ->
                val intent = Intent(this, AddEditProductActivity::class.java)
                intent.putExtra("PRODUCT_TO_EDIT", product)
                startActivity(intent)
            },
            onDeleteClick = { product ->
                deleteProduct(product)
            }
        )
        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(this@AdminProductsActivity)
            adapter = adminProductAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddProduct.setOnClickListener {
            val intent = Intent(this, AddEditProductActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadProducts() {
        CoroutineScope(Dispatchers.Main).launch {
            val products = productRepository.getAllProducts()
            adminProductAdapter.updateProducts(products)
        }
    }

    private fun deleteProduct(product: Product) {
        CoroutineScope(Dispatchers.Main).launch {
            val success = productRepository.deleteProduct(product.id)
            if (success) {
                Toast.makeText(this@AdminProductsActivity, "Producto eliminado", Toast.LENGTH_SHORT).show()
                loadProducts()
            } else {
                Toast.makeText(this@AdminProductsActivity, "Error al eliminar", Toast.LENGTH_SHORT).show()
            }
        }
    }
}