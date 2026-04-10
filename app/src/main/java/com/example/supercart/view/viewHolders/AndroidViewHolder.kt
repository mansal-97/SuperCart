package com.example.supercart.view.viewHolders

import androidx.recyclerview.widget.RecyclerView
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.Product
import com.example.supercart.R
import com.example.supercart.databinding.ViewHolderAndroidBinding
import com.squareup.picasso.Picasso

class AndroidViewHolder(var binding: ViewHolderAndroidBinding) : RecyclerView.ViewHolder(binding.root) {

    fun bind(android: Product) {
        with(binding) {
            androidNameId.text = android.product_name
            androidDescriptionId.text = android.description
            priceId.text = "$"+android.price
            androidRatingId.text = "Rating : "+android.average_rating
            Picasso.get().load(ApiClient.imageUrl(android.product_image_url)).placeholder(
                R.drawable.ic_launcher_foreground
            ).into(androidMobileImage)
        }
    }
}

