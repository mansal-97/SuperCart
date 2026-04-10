package com.example.supercart.view.viewHolders

import androidx.recyclerview.widget.RecyclerView
import com.example.ecomerceapp.models.ApiClient
import com.example.supercart.R
import com.example.supercart.databinding.ViewHolderCartItemBinding
import com.example.supercart.model.tables.UserCartItem
import com.squareup.picasso.Picasso

class CartViewHolder(private val binding: ViewHolderCartItemBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: UserCartItem, onQuantityDelta: (UserCartItem, Int, Int) -> Unit) {
        val unit = parseUnitPrice(item.price)
        val lineTotal = unit * item.quantity
        val ctx = binding.root.context

        binding.cartItemName.text = item.product_name
        binding.cartItemDescription.text = item.description
        binding.cartLineSubtotal.text = ctx.getString(R.string.cart_total_fmt, lineTotal)
        binding.tvUnitPriceAmount.text = ctx.getString(R.string.cart_total_fmt, unit)
        binding.tvQtyValue.text = item.quantity.toString()

        Picasso.get()
            .load(ApiClient.imageUrl(item.product_image_url))
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(binding.cartItemImage)

        binding.btnQtyMinus.setOnClickListener {
            val pos = bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onQuantityDelta(item, pos, -1)
        }
        binding.btnQtyPlus.setOnClickListener {
            val pos = bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onQuantityDelta(item, pos, +1)
        }
    }

    private fun parseUnitPrice(price: String): Int =
        price.filter { it.isDigit() }.toIntOrNull() ?: 0
}
