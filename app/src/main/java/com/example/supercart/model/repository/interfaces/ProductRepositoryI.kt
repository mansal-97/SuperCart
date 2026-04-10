package com.example.supercart.model.repository.interfaces

import com.example.ecomerceapp.models.AndroidResponseBody
import com.example.supercart.model.local.ProductByQueryResponse
import com.example.supercart.model.local.ProductDetails

interface ProductRepositoryI {
    fun getProductDetails(
        product_id: String,
        onSuccess: (ProductDetails) -> Unit,
        onError: (String) -> Unit
    )

    fun getProductByQuery(
        keyword: String,
        onLoading: (Boolean) -> Unit,
        onSuccess: (ProductByQueryResponse) -> Unit,
        onError: (String) -> Unit
    )

    fun androidPhonesList(
        sub_category_id: String,
        onLoading: (Boolean) -> Unit,
        onSuccess: (AndroidResponseBody) -> Unit,
        onError: (String) -> Unit
    )
}
