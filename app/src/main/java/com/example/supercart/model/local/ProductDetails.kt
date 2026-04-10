package com.example.supercart.model.local

data class ProductDetails(
    val message: String,
    val product: ProductIdDetails,
    val status: Int
)


data class ProductByQueryResponse(
    val status: Int,
    val message: String,
    val products: List<ProductByQuery>
)

data class ProductByQuery(
    val product_id: String,
    val product_name: String,
    val description: String,
    val category_id: String,
    val category_name: String,
    val sub_category_id: String,
    val subcategory_name: String,
    val price: String,
    val average_rating: String,
    val product_image_url: String
)
