package com.example.supercart.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.supercart.model.tables.*

class CartViewModel( val repository: LocalRepository) : ViewModel() {
    private val _cartItems = MutableLiveData<List<UserCartItem>>()
    val cartItems: LiveData<List<UserCartItem>> = _cartItems
    val selectedPaymentMethod = MutableLiveData<String>()
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getUserIdByEmailAndPassword(email: String, password: String): Long? {
        var userId: Long?=null

        try {
                val user = repository.getUserByEmailAndPassword(email, password)
                Log.d("user", user.toString())
                userId = user?.user_id
            } catch (e: Exception) {
                _error.postValue(e.toString())
            }

        return repository.getUserIdByEmailAndPassword(email,password)
    }

    fun loginUser(email: String, password: String) {

            try {
                var existingUser = repository.getUserByEmailAndPassword(email, password)
                if (existingUser != null) {
                    repository.updateUserLoginStatus(email, password, true)
                } else {
                    val newUser = User(email_id = email, password = password, isLogin = true)
                    repository.insertUser(newUser)
                    existingUser = newUser

                    _error.postValue("User not found")
                }
            } catch (e: Exception) {
                Log.d("ErrorMsg", e.toString())
                _error.postValue(e.toString())
            }
        }


    fun logoutUser(email: String, password: String) {

            try {
                repository.updateUserLoginStatus(email, password, false)
            } catch (e: Exception) {
                _error.postValue(e.toString())
            }

    }
  fun getUserCartItems(userId:Long):List<UserCartItem>{
      try{
          _cartItems.postValue(repository.getUserCartItems(userId))
          return repository.getUserCartItems(userId)

      }catch (e : Exception){
          _error.postValue(e.toString())
          return emptyList()
      }
  }
    fun adjustCartLineQuantity(userId: Long, product: Product, delta: Int) {
        if (delta == 0) return
        try {
            val pid = product.product_id
            val current = repository.getProductQuantityInCart(userId, pid)
            val newQty = current + delta
            if (newQty <= 0) {
                if (current > 0) {
                    repository.deleteCartItem(userId, pid)
                }
            } else if (current == 0) {
                repository.insertProduct(product)
                repository.insertCartItem(CartItem(user_id = userId, product_id = pid, quantity = newQty))
            } else {
                repository.updateCartItem(CartItem(user_id = userId, product_id = pid, quantity = newQty))
            }
            getUserCartItems(userId)
        } catch (e: Exception) {
            _error.postValue(e.toString())
        }
    }

    fun clearCartForUser(userId: Long) {
        try {
            repository.clearCartForUser(userId)
            getUserCartItems(userId)
        } catch (e: Exception) {
            _error.postValue(e.toString())
        }
    }

}

class CartViewModelFactory(private val repository: LocalRepository) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CartViewModel(repository) as T
    }
}
