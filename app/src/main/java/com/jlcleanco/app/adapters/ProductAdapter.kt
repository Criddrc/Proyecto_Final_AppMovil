package com.jlcleanco.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.jlcleanco.app.R
import com.jlcleanco.app.models.Product

class ProductAdapter(
    private var products: List<Product> = emptyList(),
    private val onAddToCart: (Product) -> Unit = {},
    private val onProductClick: (Product) -> Unit = {}
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivProductImage: ImageView = itemView.findViewById(R.id.ivProductImage)
        private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvProductDescription: TextView = itemView.findViewById(R.id.tvProductDescription)
        private val tvProductPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        private val tvProductCategory: TextView = itemView.findViewById(R.id.tvProductCategory)
        private val tvProductStock: TextView = itemView.findViewById(R.id.tvProductStock)
        private val btnAddToCart: Button = itemView.findViewById(R.id.btnAddToCart)

        fun bind(product: Product) {
            // Cargar imagen con Glide
            if (product.imageUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.ic_baseline_image_24)
                    .error(R.drawable.ic_baseline_image_24)
                    .into(ivProductImage)
            } else {
                ivProductImage.setImageResource(R.drawable.ic_baseline_image_24)
            }

            tvProductName.text = product.name
            tvProductDescription.text = product.description
            tvProductPrice.text = Product.formatPrice(product.price)
            tvProductCategory.text = product.category
            tvProductStock.text = "Stock: ${product.stock}"

            // Manejar stock - CORREGIDO
            if (product.stock == 0) {
                btnAddToCart.text = "Sin stock"
                btnAddToCart.isEnabled = false
                btnAddToCart.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(itemView.context, R.color.disabled_gray)
                )
            } else {
                btnAddToCart.text = "Agregar"
                btnAddToCart.isEnabled = true
                btnAddToCart.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(itemView.context, R.color.primary_blue)
                )
            }

            // Click en el producto
            itemView.setOnClickListener {
                onProductClick(product)
            }

            // Click en agregar al carrito
            btnAddToCart.setOnClickListener {
                if (product.stock > 0) {
                    onAddToCart(product)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}