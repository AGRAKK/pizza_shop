package com.example.pizzashop.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pizzashop.R
import com.example.pizzashop.data.model.CartItem
import com.example.pizzashop.data.repository.PizzeriaRepository
import kotlinx.coroutines.launch
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController

class CartFragment : Fragment() {

    private lateinit var repository: PizzeriaRepository
    private lateinit var cartAdapter: CartAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var totalPriceText: TextView
    private lateinit var checkoutButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = PizzeriaRepository(requireContext())

        recyclerView = view.findViewById(R.id.cart_recycler_view)
        totalPriceText = view.findViewById(R.id.total_price_text)
        checkoutButton = view.findViewById(R.id.checkout_button)

        cartAdapter = CartAdapter(
            onQuantityChanged = { cartItem, newQuantity ->
                lifecycleScope.launch {
                    if (newQuantity <= 0) {
                        repository.removeFromCart(cartItem)
                    } else {
                        cartItem.quantity = newQuantity
                        repository.updateCartItem(cartItem)
                    }
                    loadCart()
                }
            },
            onItemRemoved = { cartItem ->
                lifecycleScope.launch {
                    repository.removeFromCart(cartItem)
                    loadCart()
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = cartAdapter

        checkoutButton.setOnClickListener {
            showCheckoutDialog()
        }

        loadCart()
    }

    private fun loadCart() {
        lifecycleScope.launch {
            repository.getCartItems().collect { cartItems ->
                cartAdapter.submitList(cartItems)
                val total = cartItems.sumOf { it.price * it.quantity }
                totalPriceText.text = "Итого: $%.2f".format(total)
            }
        }
    }
    private fun showCheckoutDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_checkout, null)
        val editName = dialogView.findViewById<EditText>(R.id.editCustomerName)
        val editPhone = dialogView.findViewById<EditText>(R.id.editCustomerPhone)

        AlertDialog.Builder(requireContext())
            .setTitle("Оформление заказа")
            .setView(dialogView)
            .setPositiveButton("Оформить") { _, _ ->
                val name = editName.text.toString().trim()
                val phone = editPhone.text.toString().trim()
                if (name.isNotEmpty() && phone.isNotEmpty()) {
                    lifecycleScope.launch {
                        repository.placeOrder(name, phone)
                        Toast.makeText(requireContext(), "Заказ оформлен!", Toast.LENGTH_SHORT).show()
                        // Переход на экран заказов
                        findNavController().navigate(R.id.navigation_orders)
                    }
                } else {
                    Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}