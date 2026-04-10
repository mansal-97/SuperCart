package com.example.supercart.model.local

/**
 * Parsed from API product details `reviews` array.
 * Field names vary by backend; see [ProductReviewJsonDeserializer].
 */
data class ProductReview(
    val user_name: String = "",
    val rating: Double = 0.0,
    val title: String = "",
    val description: String = ""
)
