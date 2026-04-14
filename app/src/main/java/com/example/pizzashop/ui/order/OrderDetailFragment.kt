package com.example.pizzashop.ui.orders
import com.example.pizzashop.data.model.Order
import com.example.pizzashop.ui.orders.OrderItemAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pizzashop.data.repository.PizzeriaRepository
import com.example.pizzashop.databinding.FragmentOrderDetailBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class OrderDetailFragment : Fragment() {

    private var _binding: FragmentOrderDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: PizzeriaRepository
    private lateinit var adapter: OrderItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = PizzeriaRepository(requireContext())

        val orderId = arguments?.getInt("orderId") ?: return
        val order = arguments?.getSerializable("order") as? Order ?: return

        // Заполняем информацию о заказе
        binding.orderDetailId.text = "Заказ №${order.id}"
        val date = Date(order.orderDate)
        val formatted = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(date)
        binding.orderDetailDate.text = formatted
        binding.orderDetailTotal.text = "Сумма: $${order.totalAmount}"

        adapter = OrderItemAdapter()
        binding.orderDetailRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.orderDetailRecycler.adapter = adapter

        lifecycleScope.launch {
            val items = repository.getOrderItems(orderId)
            adapter.submitList(items)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}