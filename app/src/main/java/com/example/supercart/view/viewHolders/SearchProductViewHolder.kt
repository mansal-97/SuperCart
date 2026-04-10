package com.example.supercart.view.viewHolders

import androidx.recyclerview.widget.RecyclerView
import com.example.ecomerceapp.models.ApiClient
import com.example.supercart.R
import com.example.supercart.databinding.ViewHolderAndroidBinding
import com.example.supercart.model.local.ProductByQuery
import com.squareup.picasso.Picasso

class SearchProductViewHolder(var binding: ViewHolderAndroidBinding): RecyclerView.ViewHolder(binding.root) {


    fun bind(android: ProductByQuery) {
        val ctx = binding.root.context
        with(binding) {
            androidNameId.text = android.product_name
            androidDescriptionId.text = android.description
            val priceRaw = android.price.trim().removePrefix("$").trim()
            priceId.text = ctx.getString(R.string.search_result_price_fmt, priceRaw)
            androidRatingId.text =
                ctx.getString(R.string.search_result_rating_fmt, android.average_rating.trim())
            Picasso.get().load(ApiClient.imageUrl(android.product_image_url)).placeholder(
                R.drawable.ic_launcher_foreground
            ).into(androidMobileImage)
        }
    }
}