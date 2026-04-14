package com.example.pizzashop.ui.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.pizzashop.R
import com.example.pizzashop.data.model.Pizza
import com.example.pizzashop.databinding.ItemPizzaBinding

class MenuAdapter(private val onAddToCart: (Pizza) -> Unit,
private val onItemClick: (Pizza) -> Unit
): ListAdapter<Pizza, MenuAdapter.PizzaViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PizzaViewHolder {
        val binding = ItemPizzaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PizzaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PizzaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PizzaViewHolder(private val binding: ItemPizzaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(pizza: Pizza) {
            binding.pizzaName.text = pizza.name
            binding.pizzaDescription.text = pizza.description
            binding.pizzaPrice.text = "$${pizza.price}"

            // Загрузка изображения из drawable
            val imageResId = binding.root.context.resources
                .getIdentifier(pizza.imageUrl, "drawable", binding.root.context.packageName)
            if (imageResId != 0) {
                Glide.with(binding.root.context)
                    .load(imageResId)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(binding.pizzaImage)
            } else {
                Glide.with(binding.root.context)
                    .load(R.drawable.ic_launcher_foreground)
                    .into(binding.pizzaImage)
            }
            binding.root.setOnClickListener {
                onItemClick(pizza)
            }
            binding.addToCartButton.setOnClickListener {
                onAddToCart(pizza)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Pizza>() {
        override fun areItemsTheSame(oldItem: Pizza, newItem: Pizza): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: Pizza, newItem: Pizza): Boolean {
            return oldItem == newItem
        }
    }
}