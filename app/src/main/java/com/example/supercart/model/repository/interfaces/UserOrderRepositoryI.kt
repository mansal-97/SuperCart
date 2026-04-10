package com.example.supercart.model.repository.interfaces

import com.example.supercart.model.local.OrderRequestBody
import com.example.supercart.model.local.OrdersResponse

interface UserOrderRepositoryI {
    fun postOrders(
        orderRequestBody: OrderRequestBody,
        onSuccessMessage: (String) -> Unit,
        onError: (String) -> Unit
    )

    fun getAllOrders(
        userId: String,
        onSuccess: (OrdersResponse) -> Unit,
        onError: (String) -> Unit
    )
}
