package com.example.pizzashop.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.pizzashop.R
import com.example.pizzashop.data.model.Pizza
import com.example.pizzashop.data.repository.PizzeriaRepository
import com.example.pizzashop.databinding.FragmentDetailBinding
import kotlinx.coroutines.launch

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: PizzeriaRepository
    private lateinit var pizza: Pizza

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = PizzeriaRepository(requireContext())

        // Получаем переданный объект Pizza
        pizza = arguments?.getSerializable("pizza") as? Pizza ?: return

        // Заполняем UI
        binding.detailName.text = pizza.name
        binding.detailDescription.text = pizza.description
        binding.detailPrice.text = "$${pizza.price}"

        // Загружаем картинку
        val imageResId = resources.getIdentifier(pizza.imageUrl, "drawable", requireContext().packageName)
        if (imageResId != 0) {
            Glide.with(this)
                .load(imageResId)
                .placeholder(R.drawable.ic_launcher_foreground)
                .into(binding.detailImage)
        } else {
            binding.detailImage.setImageResource(R.drawable.ic_launcher_foreground)
        }

        // Обработка кнопки "Добавить в корзину"
        binding.detailAddToCart.setOnClickListener {
            lifecycleScope.launch {
                repository.addToCart(pizza)
                Toast.makeText(requireContext(), "Добавлено: ${pizza.name}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}