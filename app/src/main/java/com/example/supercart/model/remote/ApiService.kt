package com.example.ecomerceapp.models


import com.example.ecomerceapp.models.AndroidResponseBody
import com.example.supercart.model.local.Address
import com.example.supercart.model.local.AddressResponse
import com.example.supercart.model.local.CategoriesResponse
import com.example.supercart.model.local.OrderRequestBody
import com.example.supercart.model.local.OrderResponse
import com.example.supercart.model.local.OrdersResponse
import com.example.supercart.model.local.ProductByQueryResponse
import com.example.supercart.model.local.ProductDetails
import com.example.supercart.model.local.subCategoryResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("User/register")
     @Headers("Content-Type: application/json")
    fun registerUser(
        @Body registerUserBody: RegisterUserBody
    ): Call<RegisterUserResponse>

    @POST("User/auth")
    @Headers("Content-Type: application/json")
    fun loginUser(
        @Body loginRequestBody: LoginRequestBody
    ): Call<LoginResponseBody>

    @GET("Category")
    suspend fun categoriesList(): Response<CategoriesResponse>

    @GET("SubCategory")
    suspend fun subCategoriesList(
        @Query("category_id") category_id: String
    ): Response<subCategoryResponse>

    @GET("Product/search")
    fun getProductsByQuery(
        @Query("query") keyword:String
    ): Call<ProductByQueryResponse>

    @GET("User/addresses/{user_id}")
    fun getAllAddress(
        @Path("user_id") user_id:String
    ): Call<AddressResponse>

    @POST("User/address")
    @Headers("Content-Type: application/json")
    fun postAddress(
        @Body address: Address
    ): Call<RegisterUserResponse>

    @GET("SubCategory/products/{sub_category_id}")
    @Headers("Content-Type: application/json")
    fun androidPhonesList(
        @Path ("sub_category_id") sub_category_id: String
    ): Call<AndroidResponseBody>

    @POST("Order")
    @Headers("Content-Type: application/json")
    fun postOrder(
        @Body orderRequestBody: OrderRequestBody
    ): Call<OrderResponse>

    @GET("Order/userOrders/{user_id}")
    fun getAllOrders(
        @Path("user_id") user_id: String
    ): Call<OrdersResponse>

    @GET("Product/details/{product_id}")
    fun getProductDetails(
        @Path("product_id") product_id: String
    ): Call<ProductDetails>


}
