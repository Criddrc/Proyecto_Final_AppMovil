package com.jlcleanco.app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.jlcleanco.app.adapters.ProductAdapter
import com.jlcleanco.app.databinding.ActivityProductsBinding
import com.jlcleanco.app.models.Product
import com.jlcleanco.app.repositories.CartRepository
import com.jlcleanco.app.repositories.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding
    private lateinit var productRepository: ProductRepository
    private lateinit var cartRepository: CartRepository
    private lateinit var productAdapter: ProductAdapter
    private var allProducts: List<Product> = emptyList()
    private var selectedCategory: String = "Todos"

    companion object {
        private const val TAG = "ProductsActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productRepository = ProductRepository()
        cartRepository = CartRepository()

        setupToolbar()
        setupRecyclerView()
        loadProducts()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.products_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_cart -> {
                startActivity(Intent(this, CartActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            onAddToCart = { product ->
                addToCart(product)
            },
            onProductClick = { product ->
                showProductDetails(product)
            }
        )

        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(this@ProductsActivity)
            adapter = productAdapter
        }
    }

    private fun loadProducts() {
        showLoading(true)

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val products = withContext(Dispatchers.IO) {
                    productRepository.getAllProducts()
                }

                allProducts = products
                val categories = withContext(Dispatchers.IO) {
                    productRepository.getCategories()
                }

                setupCategoriesFilter(categories)
                filterProductsByCategory(selectedCategory)

            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar productos: ${e.message}", e)
                Toast.makeText(this@ProductsActivity, "Error al cargar productos: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun setupCategoriesFilter(categories: List<String>) {
        binding.categoriesLayout.removeAllViews()

        val allButton = createCategoryButton("Todos", selectedCategory == "Todos")
        allButton.setOnClickListener {
            selectedCategory = "Todos"
            filterProductsByCategory("Todos")
            updateCategoryButtons()
        }
        binding.categoriesLayout.addView(allButton)

        categories.forEach { category ->
            val button = createCategoryButton(category, selectedCategory == category)
            button.setOnClickListener {
                selectedCategory = category
                filterProductsByCategory(category)
                updateCategoryButtons()
            }
            binding.categoriesLayout.addView(button)
        }
    }

    private fun createCategoryButton(category: String, isSelected: Boolean): Button {
        return Button(this).apply {
            text = category
            setTextColor(if (isSelected) getColor(android.R.color.white) else getColor(android.R.color.black))
            background = if (isSelected) {
                getDrawable(R.drawable.bg_category_selected)
            } else {
                getDrawable(R.drawable.bg_category_unselected)
            }
            setPadding(32, 16, 32, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = 8
            }
        }
    }

    private fun updateCategoryButtons() {
        for (i in 0 until binding.categoriesLayout.childCount) {
            val button = binding.categoriesLayout.getChildAt(i) as Button
            val buttonCategory = button.text.toString()
            val isSelected = buttonCategory == selectedCategory

            button.setTextColor(if (isSelected) getColor(android.R.color.white) else getColor(android.R.color.black))
            button.background = if (isSelected) {
                getDrawable(R.drawable.bg_category_selected)
            } else {
                getDrawable(R.drawable.bg_category_unselected)
            }
        }
    }

    private fun filterProductsByCategory(category: String) {
        val filteredProducts = if (category == "Todos") {
            allProducts
        } else {
            allProducts.filter { it.category == category }
        }

        productAdapter.updateProducts(filteredProducts)

        binding.tvEmpty.visibility = if (filteredProducts.isEmpty()) View.VISIBLE else View.GONE
        binding.rvProducts.visibility = if (filteredProducts.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun addToCart(product: Product) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                cartRepository.addProductToCart(product.id)
                Toast.makeText(this@ProductsActivity, "${product.name} agregado al carrito", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "Error al agregar al carrito: ${e.message}", e)
                Toast.makeText(this@ProductsActivity, "Error al agregar al carrito", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showProductDetails(product: Product) {
        Toast.makeText(this, "Ver detalles de ${product.name}", Toast.LENGTH_SHORT).show()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
}