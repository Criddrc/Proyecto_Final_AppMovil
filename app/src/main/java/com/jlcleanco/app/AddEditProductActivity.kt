package com.jlcleanco.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jlcleanco.app.databinding.ActivityAddEditProductBinding
import com.jlcleanco.app.models.Product
import com.jlcleanco.app.repositories.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddEditProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditProductBinding
    private lateinit var productRepository: ProductRepository
    private var productToEdit: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productRepository = ProductRepository()

        setupToolbar()
        setupClickListeners()

        productToEdit = intent.getParcelableExtra("PRODUCT_TO_EDIT")
        if (productToEdit != null) {
            populateForm(productToEdit!!)
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupClickListeners() {
        binding.btnSaveProduct.setOnClickListener { saveProduct() }
    }

    private fun populateForm(product: Product) {
        binding.etProductName.setText(product.name)
        binding.etProductPrice.setText(product.price.toString())
        binding.etProductStock.setText(product.stock.toString())
        binding.etProductCategory.setText(product.category)
        binding.etProductImageUrl.setText(product.imageUrl)
        binding.etProductDescription.setText(product.description)
        binding.toolbar.title = "Editar Producto"
    }

    private fun saveProduct() {
        val name = binding.etProductName.text.toString().trim()
        val price = binding.etProductPrice.text.toString().toDoubleOrNull() ?: 0.0
        val stock = binding.etProductStock.text.toString().toIntOrNull() ?: 0
        val category = binding.etProductCategory.text.toString().trim()
        val imageUrl = binding.etProductImageUrl.text.toString().trim()
        val description = binding.etProductDescription.text.toString().trim()

        if (name.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Nombre y categoría son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val product = Product(
            id = productToEdit?.id ?: "",
            name = name,
            price = price,
            stock = stock,
            category = category,
            imageUrl = imageUrl,
            description = description
        )

        CoroutineScope(Dispatchers.Main).launch {
            val success = if (productToEdit == null) {
                productRepository.addProduct(product)
            } else {
                productRepository.updateProduct(product)
            }

            if (success) {
                Toast.makeText(this@AddEditProductActivity, "Producto guardado", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AddEditProductActivity, "Error al guardar", Toast.LENGTH_SHORT).show()
            }
        }
    }
}