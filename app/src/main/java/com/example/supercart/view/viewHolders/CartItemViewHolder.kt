package com.example.supercart.view.viewHolders

import androidx.recyclerview.widget.RecyclerView
import com.example.ecomerceapp.models.ApiClient
import com.example.supercart.R
import com.example.supercart.databinding.ViewHolderCartItemsBinding
import com.example.supercart.model.tables.UserCartItem
import com.squareup.picasso.Picasso

class CartItemViewHolder(val binding: ViewHolderCartItemsBinding): RecyclerView.ViewHolder(binding.root) {

    fun bind(android: UserCartItem){

        with(binding) {
            androidNameId.text = android.product_name
            val unit = android.price.filter { it.isDigit() }.toIntOrNull() ?: 0
            val ctx = root.context
            unitPriceId.text = ctx.getString(R.string.cart_total_fmt, unit)
            quantityId.text = android.quantity.toString()
            Picasso.get().load(ApiClient.imageUrl(android.product_image_url))
                .placeholder(R.drawable.ic_launcher_foreground).into(androidMobileImage)
            val lineTotal = android.quantity * unit
            totalAmtId.text = ctx.getString(R.string.cart_total_fmt, lineTotal)
        }
    }
}