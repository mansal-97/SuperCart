package com.example.supercart.view.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.supercart.databinding.ItemUserReviewBinding
import com.example.supercart.model.local.ProductReview
import com.example.supercart.view.viewHolders.UserReviewViewHolder

class UserReviewsAdapter(
    private val reviews: List<ProductReview>
) : RecyclerView.Adapter<UserReviewViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserReviewViewHolder {
        val binding = ItemUserReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserReviewViewHolder, position: Int) {
        holder.bind(reviews[position])
    }

    override fun getItemCount(): Int = reviews.size
}
