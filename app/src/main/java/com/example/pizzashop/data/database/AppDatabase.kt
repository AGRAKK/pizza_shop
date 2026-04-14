package com.example.pizzashop.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pizzashop.data.model.CartItem
import com.example.pizzashop.data.model.Order
import com.example.pizzashop.data.model.OrderItem
import com.example.pizzashop.data.model.Pizza

@Database(
    entities = [Pizza::class, CartItem::class, Order::class, OrderItem::class],
    version = 1,
    exportSchema = false,
    // converters = arrayOf(Converters::class) // converters подчеркивается красным
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pizzaDao(): PizzaDao
    abstract fun cartItemDao(): CartItemDao
    abstract fun orderDao(): OrderDao
    abstract fun orderItemDao(): OrderItemDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pizzeria_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}