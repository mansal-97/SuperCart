package com.example.supercart.view.viewHolders

import androidx.recyclerview.widget.RecyclerView
import com.example.ecomerceapp.models.ApiClient
import com.example.supercart.databinding.ItemCategoryBinding
import com.example.supercart.model.local.Categories
import com.squareup.picasso.Picasso

class CategoryViewHolder(private val binding: ItemCategoryBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(category: Categories) {
        binding.categoryName.text = category.category_name

        Picasso.get()
            .load(ApiClient.imageUrl(category.category_image_url))
            .into(binding.categoryImage)

    }
}
