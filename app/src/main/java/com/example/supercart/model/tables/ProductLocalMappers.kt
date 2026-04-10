package com.example.supercart.model.tables

import com.example.supercart.model.local.ProductByQuery

fun com.example.ecomerceapp.models.Product.toLocalProduct(): Product = Product(
    average_rating = average_rating,
    description = description,
    price = price,
    product_id = product_id.toLong(),
    product_image_url = product_image_url,
    product_name = product_name
)

fun ProductByQuery.toLocalProduct(): Product = Product(
    average_rating = average_rating,
    description = description,
    price = price,
    product_id = product_id.toLong(),
    product_image_url = product_image_url,
    product_name = product_name
)

fun UserCartItem.toLocalProduct(): Product = Product(
    average_rating = average_rating,
    description = description,
    price = price,
    product_id = product_id,
    product_image_url = product_image_url,
    product_name = product_name
)
