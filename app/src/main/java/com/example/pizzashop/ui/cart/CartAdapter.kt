package com.example.pizzashop.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pizzashop.R
import com.example.pizzashop.data.model.CartItem

class CartAdapter(
    private val onQuantityChanged: (CartItem, Int) -> Unit,
    private val onItemRemoved: (CartItem) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.cart_item_name)
        private val priceText: TextView = itemView.findViewById(R.id.cart_item_price)
        private val quantityText: TextView = itemView.findViewById(R.id.cart_item_quantity)
        private val increaseButton: Button = itemView.findViewById(R.id.cart_increase_button)
        private val decreaseButton: Button = itemView.findViewById(R.id.cart_decrease_button)
        private val removeButton: Button = itemView.findViewById(R.id.cart_remove_button)

        fun bind(item: CartItem) {
            nameText.text = item.name
            priceText.text = "$${item.price}"
            quantityText.text = item.quantity.toString()

            increaseButton.setOnClickListener {
                onQuantityChanged(item, item.quantity + 1)
            }
            decreaseButton.setOnClickListener {
                onQuantityChanged(item, item.quantity - 1)
            }
            removeButton.setOnClickListener {
                onItemRemoved(item)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<CartItem>() {
        override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem) = oldItem == newItem
    }
}