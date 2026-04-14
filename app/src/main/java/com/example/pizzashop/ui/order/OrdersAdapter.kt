// OrdersAdapter.kt
package com.example.pizzashop.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pizzashop.data.model.Order
import com.example.pizzashop.databinding.ItemOrderBinding
import java.text.SimpleDateFormat
import java.util.*

class OrdersAdapter(
    private val onDeleteClick: (Order) -> Unit,
    private val onItemClick: (Order) -> Unit
) : ListAdapter<Order, OrdersAdapter.OrderViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding, onDeleteClick, onItemClick)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class OrderViewHolder(
        private val binding: ItemOrderBinding,
        private val onDeleteClick: (Order) -> Unit,
        private val onItemClick: (Order) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.orderId.text = "Заказ №${order.id}"
            val date = Date(order.orderDate)
            val formatted = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(date)
            binding.orderDate.text = formatted
            binding.orderTotal.text = "Сумма: $${order.totalAmount}"

            binding.deleteOrderButton.setOnClickListener {
                onDeleteClick(order)
            }
            binding.root.setOnClickListener {
                onItemClick(order)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Order, newItem: Order) = oldItem == newItem
    }
}