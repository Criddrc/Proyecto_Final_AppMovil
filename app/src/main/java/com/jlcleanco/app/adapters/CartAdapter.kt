package com.jlcleanco.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.jlcleanco.app.databinding.ItemCartBinding
import com.jlcleanco.app.models.CartItem
import com.jlcleanco.app.models.Product

class CartAdapter(
    private var cartItems: MutableList<CartItem>,
    private val onQuantityChanged: (CartItem, Int) -> Unit,
    private val onRemoveItem: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position])
    }

    override fun getItemCount(): Int = cartItems.size

    fun setItems(newItems: List<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class CartViewHolder(private val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(cartItem: CartItem) {
            binding.tvProductName.text = cartItem.product.name
            // Muestra el precio total por item (precio x cantidad)
            binding.tvProductPrice.text = Product.formatPrice(cartItem.product.price * cartItem.quantity)
            binding.tvQuantity.text = cartItem.quantity.toString()

            Glide.with(binding.root.context)
                .load(cartItem.product.imageUrl)
                .into(binding.ivProductImage)

            // Pasa el cartItem original para poder revertir si falla
            binding.btnIncreaseQuantity.setOnClickListener {
                val newQuantity = cartItem.quantity + 1
                onQuantityChanged(cartItem, newQuantity)
            }

            binding.btnDecreaseQuantity.setOnClickListener {
                if (cartItem.quantity > 1) {
                    val newQuantity = cartItem.quantity - 1
                    onQuantityChanged(cartItem, newQuantity)
                }
            }

            binding.btnRemoveItem.setOnClickListener {
                onRemoveItem(cartItem)
            }
        }
    }
}