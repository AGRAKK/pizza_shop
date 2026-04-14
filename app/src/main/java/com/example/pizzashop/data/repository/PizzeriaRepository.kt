package com.example.pizzashop.data.repository

import android.content.Context
import com.example.pizzashop.data.database.AppDatabase
import com.example.pizzashop.data.model.CartItem
import com.example.pizzashop.data.model.Order
import com.example.pizzashop.data.model.OrderItem
import com.example.pizzashop.data.model.Pizza
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PizzeriaRepository(context: Context) {
    private val database = AppDatabase.getInstance(context)
    private val pizzaDao = database.pizzaDao()
    private val cartDao = database.cartItemDao()
    private val orderDao = database.orderDao()
    private val orderItemDao = database.orderItemDao()

    // Menu
    fun getAllPizzas(): Flow<List<Pizza>> = pizzaDao.getAllPizzas()

    suspend fun insertSamplePizzas() {
        val samplePizzas = listOf(
            Pizza(1, "Маргарита", "Томатный соус, моцарелла, базилик", 8.99, "margarita"),
            Pizza(2, "Пепперони", "Томатный соус, пепперони, моцарелла", 10.99, "pepperoni"),
            Pizza(3, "Гавайская", "Томатный соус, курица, ананас, моцарелла", 11.99, "hawaiian"),
            Pizza(4, "Четыре сыра", "Сливочный соус, моцарелла, пармезан, горгонзола, фета", 12.99, "chetyresyra"),
            Pizza(5, "Мясная", "Томатный соус, бекон, пепперони, ветчина, курица, моцарелла", 13.99, "meat"),
            Pizza(6, "Вегетарианская", "Томатный соус, сладкий перец, грибы, оливки, лук, помидоры, моцарелла", 11.99, "vegetarianskoy")
        )
        pizzaDao.insertAll(samplePizzas)
    }

    // Cart
    fun getCartItems(): Flow<List<CartItem>> = cartDao.getAllCartItems()

    suspend fun addToCart(pizza: Pizza) {
        val existingItem = cartDao.getAllCartItems().first().find { it.pizzaId == pizza.id }
        if (existingItem != null) {
            existingItem.quantity++
            cartDao.update(existingItem)
        } else {
            val cartItem = CartItem(pizzaId = pizza.id, name = pizza.name, price = pizza.price, quantity = 1)
            cartDao.insert(cartItem)
        }
    }

    suspend fun updateCartItem(item: CartItem) = cartDao.update(item)
    suspend fun removeFromCart(item: CartItem) = cartDao.delete(item)
    suspend fun clearCart() = cartDao.clearCart()

    // Order
    suspend fun placeOrder(customerName: String, customerPhone: String): Order {
        val cartItems = cartDao.getAllCartItems().first()
        val total = cartItems.sumOf { it.price * it.quantity }
        val order = Order(
            customerName = customerName,
            customerPhone = customerPhone,
            totalAmount = total,
            orderDate = System.currentTimeMillis()
        )
        val orderId = orderDao.insert(order).toInt()
        val orderItems = cartItems.map { OrderItem(orderId = orderId, pizzaName = it.name, quantity = it.quantity, price = it.price) }
        orderItemDao.insertAll(orderItems)
        clearCart()
        return order
    }

    fun getAllOrders(): Flow<List<Order>> = orderDao.getAllOrders()
    suspend fun getOrderItems(orderId: Int) = orderItemDao.getItemsForOrder(orderId)

    suspend fun deleteOrder(order: Order) {
        orderDao.deleteOrder(order)
    }
}