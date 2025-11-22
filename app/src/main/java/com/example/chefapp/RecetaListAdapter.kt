package com.example.chefapp

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.chefapp.databinding.ItemRecetaBinding
import com.example.chefapp.model.Receta

class RecetaListAdapter(
    private val onItemClick: (Receta) -> Unit
) : RecyclerView.Adapter<RecetaListAdapter.ViewHolder>() {

    private val recetas = mutableListOf<Receta>()

    fun submitList(list: List<Receta>) {
        recetas.clear()
        recetas.addAll(list)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemRecetaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(receta: Receta) {
            binding.tvMealName.text = receta.strMeal

            Glide.with(binding.root.context)
                .load(receta.strMealThumb)
                .centerCrop()
                .into(binding.imgMeal)

            binding.root.setOnClickListener {
                onItemClick(receta)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecetaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(recetas[position])
    }

    override fun getItemCount(): Int = recetas.size
}
