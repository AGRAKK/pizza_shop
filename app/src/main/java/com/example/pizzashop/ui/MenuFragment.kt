package com.example.pizzashop.ui.menu

import android.os.Bundle
import android.view.*
import android.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.example.pizzashop.R
import com.example.pizzashop.data.model.Pizza
import com.example.pizzashop.data.repository.PizzeriaRepository
import com.example.pizzashop.databinding.FragmentMenuBinding
import com.example.pizzashop.utils.AuthManager   // импорт
import kotlinx.coroutines.launch

class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: PizzeriaRepository
    private lateinit var adapter: MenuAdapter
    private var allPizzas = listOf<Pizza>()
    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = PizzeriaRepository(requireContext())
        authManager = AuthManager(requireContext())   // инициализация

        adapter = MenuAdapter(
            onAddToCart = { pizza ->
                lifecycleScope.launch {
                    repository.addToCart(pizza)
                    Toast.makeText(requireContext(), "Добавлено: ${pizza.name}", Toast.LENGTH_SHORT).show()
                }
            },
            onItemClick = { pizza ->
                Toast.makeText(requireContext(), "Выбрана пицца: ${pizza.name}", Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerViewMenu.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewMenu.adapter = adapter

        lifecycleScope.launch {
            repository.getAllPizzas().collect { pizzas ->
                allPizzas = pizzas
                adapter.submitList(pizzas)
            }
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterPizzas(newText.orEmpty())
                return true
            }
        })

        // Обработка выхода
        binding.buttonLogout.setOnClickListener {
            authManager.logout()
            // Переход на экран входа
            findNavController().navigate(R.id.loginFragment)
            Toast.makeText(requireContext(), "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show()
        }
    }

    private fun filterPizzas(query: String) {
        val filtered = if (query.isEmpty()) {
            allPizzas
        } else {
            allPizzas.filter { pizza ->
                pizza.name.contains(query, ignoreCase = true) ||
                        pizza.description.contains(query, ignoreCase = true)
            }
        }
        adapter.submitList(filtered)
        binding.emptyView.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}