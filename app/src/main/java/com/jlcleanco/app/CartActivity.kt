package com.jlcleanco.app

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.jlcleanco.app.adapters.CartAdapter
import com.jlcleanco.app.databinding.ActivityCartBinding
import com.jlcleanco.app.models.CartItem
import com.jlcleanco.app.repositories.CartRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter
    private lateinit var cartRepository: CartRepository
    private var cartItems: MutableList<CartItem> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cartRepository = CartRepository()

        setupToolbar()
        setupRecyclerView()
        setupCheckoutButton()
        loadCartItems()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            cartItems,
            onQuantityChanged = { cartItem, newQuantity ->
                updateQuantity(cartItem, newQuantity)
            },
            onRemoveItem = { cartItem ->
                removeItem(cartItem)
            }
        )

        binding.rvCartItems.apply {
            layoutManager = LinearLayoutManager(this@CartActivity)
            adapter = cartAdapter
        }
    }

    private fun setupCheckoutButton() {
        binding.checkoutButton.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
            } else {
                val total = calculateTotal()
                Toast.makeText(this, "Total a pagar: ${String.format(Locale.getDefault(), "$%.2f", total)}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadCartItems() {
        showLoading(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val items = cartRepository.getCartItems()
                cartItems.clear()
                cartItems.addAll(items)
                cartAdapter.setItems(items) // Usa el nuevo método del adaptador

                if (cartItems.isEmpty()) {
                    showEmptyCart()
                } else {
                    showCartItems()
                    updateTotalPrice()
                }
            } catch (e: Exception) {
                Log.e("CartActivity", "Error al cargar el carrito", e)
                Toast.makeText(this@CartActivity, "Error al cargar el carrito", Toast.LENGTH_SHORT).show()
                showEmptyCart()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        val index = cartItems.indexOfFirst { it.product.id == cartItem.product.id }
        if (index == -1) return

        val originalItem = cartItems[index]
        val updatedItem = originalItem.copy(quantity = newQuantity)

        // 1. Actualización optimista de la UI
        cartItems[index] = updatedItem
        cartAdapter.notifyItemChanged(index)
        updateTotalPrice()

        // 2. Sincronización con Firebase en segundo plano
        CoroutineScope(Dispatchers.IO).launch {
            try {
                cartRepository.updateProductQuantity(cartItem.product.id, newQuantity)
            } catch (e: Exception) {
                Log.e("CartActivity", "Error al actualizar la cantidad en Firebase", e)
                // 3. Revertir el cambio en la UI si falla Firebase
                runOnUiThread {
                    cartItems[index] = originalItem // Revertir al estado original
                    cartAdapter.notifyItemChanged(index)
                    updateTotalPrice()
                    Toast.makeText(this@CartActivity, "Error al actualizar. Intente de nuevo.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun removeItem(cartItem: CartItem) {
        val index = cartItems.indexOfFirst { it.product.id == cartItem.product.id }
        if (index == -1) return

        // 1. Actualización optimista de la UI
        val removedItem = cartItems.removeAt(index)
        cartAdapter.notifyItemRemoved(index)
        updateTotalPrice()

        if (cartItems.isEmpty()) {
            showEmptyCart()
        }

        // 2. Sincronización con Firebase en segundo plano
        CoroutineScope(Dispatchers.IO).launch {
            try {
                cartRepository.removeProductFromCart(removedItem.product.id)
                runOnUiThread {
                    Toast.makeText(this@CartActivity, "'${removedItem.product.name}' eliminado", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("CartActivity", "Error al eliminar el producto en Firebase", e)
                // 3. Revertir el cambio en la UI si falla Firebase
                runOnUiThread {
                    cartItems.add(index, removedItem) // Añadir de nuevo el item
                    cartAdapter.notifyItemInserted(index)
                    updateTotalPrice()
                    if (cartItems.isNotEmpty()) showCartItems()
                    Toast.makeText(this@CartActivity, "Error al eliminar. Intente de nuevo.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateTotalPrice() {
        val total = calculateTotal()
        binding.tvTotalPrice.text = String.format(Locale.getDefault(), "Total: $%.2f", total)
    }

    private fun calculateTotal(): Double {
        return cartItems.sumOf { it.product.price * it.quantity }
    }

    private fun showEmptyCart() {
        binding.rvCartItems.visibility = View.GONE
        binding.tvEmpty.visibility = View.VISIBLE
        binding.tvTotalPrice.text = "Total: $0.00"
        binding.checkoutButton.isEnabled = false
    }

    private fun showCartItems() {
        binding.rvCartItems.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        binding.checkoutButton.isEnabled = true
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
}