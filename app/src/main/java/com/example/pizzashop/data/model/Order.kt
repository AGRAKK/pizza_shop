package com.example.pizzashop.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.io.Serializable
@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val totalAmount: Double,
    val orderDate: Long = System.currentTimeMillis()
) : Serializable