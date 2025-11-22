package com.example.chefapp

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.chefapp.databinding.ActivityRecetaDetailBinding
import com.example.chefapp.model.Receta

class RecetaDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecetaDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecetaDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Recibir la receta de forma segura según la versión de Android
        val receta: Receta? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("receta", Receta::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Receta>("receta")
        }

        receta?.let { r ->
            // Mostrar datos principales
            binding.tvName.text = r.strMeal
            binding.tvCategory.text = r.strCategory
            binding.tvArea.text = r.strArea
            binding.tvInstructions.text = r.strInstructions

            // Mostrar ingredientes
            val ingredientes = listOfNotNull(
                r.strIngredient1,
                r.strIngredient2,
                r.strIngredient3,
                r.strIngredient4,
                r.strIngredient5,
                r.strIngredient6,
                r.strIngredient7,
                r.strIngredient8,
                r.strIngredient9,
                r.strIngredient10
            ).joinToString(separator = "\n") { ingrediente -> "- $ingrediente" }

            binding.tvIngredients.text = ingredientes

            // Cargar imagen con Glide
            Glide.with(this)
                .load(r.strMealThumb)
                .centerCrop()
                .into(binding.imgMeal)
        }
    }
}