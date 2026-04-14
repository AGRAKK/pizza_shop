// OrdersFragment.kt (исправленный)
package com.example.pizzashop.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pizzashop.R
import com.example.pizzashop.data.repository.PizzeriaRepository
import com.example.pizzashop.databinding.FragmentOrdersBinding
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: PizzeriaRepository
    private lateinit var adapter: OrdersAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = PizzeriaRepository(requireContext())

        // ВНИМАНИЕ: адаптеру нужны оба параметра!
        adapter = OrdersAdapter(
            onDeleteClick = { order ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Удаление заказа")
                    .setMessage("Вы уверены?")
                    .setPositiveButton("Да") { _, _ ->
                        lifecycleScope.launch {
                            repository.deleteOrder(order)
                            Toast.makeText(requireContext(), "Заказ удалён", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton("Нет", null)
                    .show()
            },
            onItemClick = { order ->
                val bundle = Bundle().apply {
                    putInt("orderId", order.id)
                    putSerializable("order", order)
                }
                findNavController().navigate(R.id.orderDetailFragment, bundle)
            }
        )

        binding.recyclerViewOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewOrders.adapter = adapter

        lifecycleScope.launch {
            repository.getAllOrders().collect { orders ->
                adapter.submitList(orders)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}