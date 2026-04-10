package com.example.supercart.view.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.supercart.databinding.ViewHolderCartItemBinding
import com.example.supercart.model.tables.UserCartItem
import com.example.supercart.view.viewHolders.CartViewHolder

class CartAdapter(
    private var cartItemList: List<UserCartItem>,
    private val onQuantityDelta: (UserCartItem, Int, Int) -> Unit
) : RecyclerView.Adapter<CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ViewHolderCartItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }

    override fun getItemCount(): Int = cartItemList.size

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItemList[position], onQuantityDelta)
    }
}
