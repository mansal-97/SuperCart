package com.example.supercart.view.viewHolders

import androidx.recyclerview.widget.RecyclerView
import com.example.supercart.databinding.ItemUserReviewBinding
import com.example.supercart.model.local.ProductReview

class UserReviewViewHolder(
    private val binding: ItemUserReviewBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(review: ProductReview) {
        binding.tvUserName.text = review.user_name
        binding.tvHeadline.text = review.title
        binding.tvBody.text = review.description
        binding.ratingBarReview.rating = review.rating.toFloat().coerceIn(0f, 5f)
    }
}
