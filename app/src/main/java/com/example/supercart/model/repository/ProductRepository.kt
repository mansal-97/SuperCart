package com.example.supercart.model.repository

import com.example.ecomerceapp.models.AndroidResponseBody
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.model.local.ProductByQueryResponse
import com.example.supercart.model.local.ProductDetails
import com.example.supercart.model.repository.interfaces.ProductRepositoryI
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProductRepository(val apiService: ApiService) : ProductRepositoryI {

    override fun getProductDetails(
        product_id: String,
        onSuccess: (ProductDetails) -> Unit,
        onError: (String) -> Unit
    ) {
        apiService.getProductDetails(product_id).enqueue(object : Callback<ProductDetails> {
            override fun onResponse(call: Call<ProductDetails>, response: Response<ProductDetails>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        onSuccess(body)
                    } else {
                        onError("Empty result from server")
                    }
                } else {
                    onError("Error: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<ProductDetails>, t: Throwable) {
                onError(t.toString())
            }
        })
    }

    override fun getProductByQuery(
        keyword: String,
        onLoading: (Boolean) -> Unit,
        onSuccess: (ProductByQueryResponse) -> Unit,
        onError: (String) -> Unit
    ) {
        onLoading(true)
        apiService.getProductsByQuery(keyword).enqueue(object : Callback<ProductByQueryResponse> {
            override fun onResponse(
                call: Call<ProductByQueryResponse>,
                response: Response<ProductByQueryResponse>
            ) {
                onLoading(false)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        onSuccess(body)
                    } else {
                        onError("Empty result from server")
                    }
                } else {
                    onError("Error: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<ProductByQueryResponse>, t: Throwable) {
                onLoading(false)
                t.printStackTrace()
                onError("Exception: ${t.message}")
            }
        })
    }

    override fun androidPhonesList(
        sub_category_id: String,
        onLoading: (Boolean) -> Unit,
        onSuccess: (AndroidResponseBody) -> Unit,
        onError: (String) -> Unit
    ) {
        onLoading(true)
        apiService.androidPhonesList(sub_category_id).enqueue(object : Callback<AndroidResponseBody> {
            override fun onResponse(
                call: Call<AndroidResponseBody>,
                response: Response<AndroidResponseBody>
            ) {
                onLoading(false)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        onSuccess(body)
                    } else {
                        onError("Empty result from server")
                    }
                } else {
                    onError("Error: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<AndroidResponseBody>, t: Throwable) {
                onLoading(false)
                t.printStackTrace()
                onError("Error is : $t")
            }
        })
    }
}
