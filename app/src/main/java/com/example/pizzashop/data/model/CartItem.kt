package com.example.pizzashop.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pizzaId: Int,
    val name: String,
    val price: Double,
    var quantity: Int
)