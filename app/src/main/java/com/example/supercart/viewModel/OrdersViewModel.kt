package com.example.supercart.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.supercart.model.local.OrderRequestBody
import com.example.supercart.model.local.OrdersResponse
import com.example.supercart.model.repository.interfaces.UserOrderRepositoryI

class OrdersViewModel(
    private val orderRepository: UserOrderRepositoryI
) : ViewModel() {

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _postOrder = MutableLiveData<String?>()
    val postOrder: LiveData<String?> = _postOrder

    fun consumePostOrderMessage() {
        _postOrder.postValue(null)
    }

    private val _ordersList = MutableLiveData<OrdersResponse>()
    val ordersList: LiveData<OrdersResponse> = _ordersList

    fun postOrder(orderRequestBody: OrderRequestBody) {
        orderRepository.postOrders(
            orderRequestBody,
            onSuccessMessage = { _postOrder.postValue(it) },
            onError = { _error.postValue(it) }
        )
    }

    fun getAllOrders(userId: String) {
        orderRepository.getAllOrders(
            userId,
            onSuccess = { _ordersList.postValue(it) },
            onError = { _error.postValue(it) }
        )
    }
}

class OrdersViewModelFactory(
    private val orderRepository: UserOrderRepositoryI
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OrdersViewModel(orderRepository) as T
    }
}
