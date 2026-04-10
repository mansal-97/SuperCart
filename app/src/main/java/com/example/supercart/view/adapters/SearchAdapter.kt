package com.example.supercart.view.adapters



import android.view.LayoutInflater

import android.view.ViewGroup

import androidx.recyclerview.widget.RecyclerView

import com.example.supercart.databinding.ViewHolderAndroidBinding

import com.example.supercart.model.local.ProductByQuery

import com.example.supercart.view.CartRowMode

import com.example.supercart.view.bindCartQuantityUi

import com.example.supercart.view.viewHolders.SearchProductViewHolder

class SearchAdapter(

    private val productList: List<ProductByQuery>,

    private var quantities: Map<String, Int>,

    private val onProductClick: (ProductByQuery) -> Unit,

    private val onQuantityDelta: (ProductByQuery, Int, Int) -> Unit

) : RecyclerView.Adapter<SearchProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchProductViewHolder {

        val binding = ViewHolderAndroidBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return SearchProductViewHolder(binding)

    }



    override fun getItemCount(): Int = productList.size



    override fun onBindViewHolder(holder: SearchProductViewHolder, position: Int) {

        val product = productList[position]

        holder.bind(product)

        val quantity = quantities[product.product_id] ?: 0

        holder.binding.bindCartQuantityUi(quantity, CartRowMode.Catalog)

        holder.itemView.setOnClickListener { onProductClick(product) }

        holder.binding.androidDescriptionId.setOnClickListener { onProductClick(product) }

        holder.binding.androidNameId.setOnClickListener { onProductClick(product) }



        val delta: (Int) -> Unit = { d -> onQuantityDelta(product, position, d) }

        holder.binding.addCartBtn.setOnClickListener { delta(+1) }

        holder.binding.btnQtyPlus.setOnClickListener { delta(+1) }

        holder.binding.btnQtyMinus.setOnClickListener { delta(-1) }

    }


    fun updateQuantities(newQuantities: Map<String, Int>, position: Int) {

        this.quantities = newQuantities

        notifyItemChanged(position)

    }

}

