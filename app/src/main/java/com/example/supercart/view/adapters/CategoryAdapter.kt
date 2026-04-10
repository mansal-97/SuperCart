package com.example.supercart.view.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.supercart.databinding.ItemCategoryBinding
import com.example.supercart.model.local.Categories
import com.example.supercart.view.viewHolders.CategoryViewHolder

class CategoryAdapter(
     var categories: List<Categories>
) : RecyclerView.Adapter<CategoryViewHolder>() {

    lateinit var onClickCategoryItemListener: (Categories, Int) -> Unit

    fun setOnClickCategoryItemListner(listener: (Categories, Int) -> Unit) {
        onClickCategoryItemListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemCategoryBinding.inflate(inflater, parent, false)
        return CategoryViewHolder(binding)
    }

    override fun getItemCount(): Int = categories.size

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(categories[position])
        if(::onClickCategoryItemListener.isInitialized){
            holder.itemView.setOnClickListener {
                onClickCategoryItemListener(categories[position],position)
            }
        }
    }
}
