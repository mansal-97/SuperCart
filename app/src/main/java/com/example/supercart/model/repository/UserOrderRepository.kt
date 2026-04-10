package com.example.supercart.model.repository

import com.example.ecomerceapp.models.ApiService
import com.example.supercart.model.local.OrderRequestBody
import com.example.supercart.model.local.OrderResponse
import com.example.supercart.model.local.OrdersResponse
import com.example.supercart.model.repository.interfaces.UserOrderRepositoryI
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserOrderRepository(val apiService: ApiService) : UserOrderRepositoryI {

    override fun postOrders(
        orderRequestBody: OrderRequestBody,
        onSuccessMessage: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        apiService.postOrder(orderRequestBody).enqueue(object : Callback<OrderResponse> {
            override fun onResponse(call: Call<OrderResponse>, response: Response<OrderResponse>) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.order_id >= 1) {
                    onSuccessMessage("Order is placed with id : ${body.order_id}")
                } else {
                    onError("Order not placed")
                }
            }

            override fun onFailure(call: Call<OrderResponse>, t: Throwable) {
                onError("Order not placed : $t")
            }
        })
    }

    override fun getAllOrders(
        userId: String,
        onSuccess: (OrdersResponse) -> Unit,
        onError: (String) -> Unit
    ) {
        apiService.getAllOrders(userId).enqueue(object : Callback<OrdersResponse> {
            override fun onResponse(
                call: Call<OrdersResponse>,
                response: Response<OrdersResponse>
            ) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        onSuccess(body)
                    } else {
                        onError("response is null")
                    }
                } else {
                    onError("Error: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<OrdersResponse>, t: Throwable) {
                onError(t.toString())
            }
        })
    }
}
