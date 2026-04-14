package com.example.pizzashop.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.pizzashop.data.model.OrderItem

@Dao
interface OrderItemDao {
    @Insert
    suspend fun insertAll(items: List<OrderItem>)

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getItemsForOrder(orderId: Int): List<OrderItem>
}