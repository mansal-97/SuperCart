package com.example.supercart.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecomerceapp.models.AndroidResponseBody
import com.example.supercart.model.local.ProductByQueryResponse
import com.example.supercart.model.local.ProductDetails
import com.example.supercart.model.repository.interfaces.ProductRepositoryI

data class AndroidPhonesForSubcategory(
    val subcategoryId: String,
    val body: AndroidResponseBody
)

class ProductSearchViewModel(
    private val productListingRepository: ProductRepositoryI
) : ViewModel() {

    private val _androidPhonesLoading = MutableLiveData<Boolean>()
    val androidPhonesLoading: LiveData<Boolean> = _androidPhonesLoading

    private val _androidPhonesForSubcategory = MutableLiveData<AndroidPhonesForSubcategory>()
    val androidPhonesForSubcategory: LiveData<AndroidPhonesForSubcategory> = _androidPhonesForSubcategory

    private val _androidPhonesError = MutableLiveData<String>()
    val androidPhonesError: LiveData<String> = _androidPhonesError

    private val _productByQueryLoading = MutableLiveData<Boolean>()
    val productByQueryLoading: LiveData<Boolean> = _productByQueryLoading

    private val _productByQueryResponse = MutableLiveData<ProductByQueryResponse?>()
    val productByQueryResponse: LiveData<ProductByQueryResponse?> = _productByQueryResponse

    private val _productByQueryError = MutableLiveData<String>()
    val productByQueryError: LiveData<String> = _productByQueryError

    private val _apiProductDetailsResult = MutableLiveData<ProductDetails>()
    val apiProductDetailsResult: LiveData<ProductDetails> = _apiProductDetailsResult

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getProductDetails(product_id: String) {
        productListingRepository.getProductDetails(
            product_id,
            onSuccess = { _apiProductDetailsResult.postValue(it) },
            onError = { _error.postValue(it) }
        )
    }

    fun getProductByQuery(keyword: String) {
        productListingRepository.getProductByQuery(
            keyword,
            onLoading = { _productByQueryLoading.postValue(it) },
            onSuccess = {
                Log.d("productQuery", it.toString())
                _productByQueryResponse.postValue(it)
            },
            onError = { _productByQueryError.postValue(it) }
        )
    }

    fun clearProductByQueryResult() {
        _productByQueryResponse.value = null
    }

    fun androidPhonesList(sub_category_id: String) {
        productListingRepository.androidPhonesList(
            sub_category_id,
            onLoading = { _androidPhonesLoading.postValue(it) },
            onSuccess = { body ->
                _androidPhonesForSubcategory.postValue(
                    AndroidPhonesForSubcategory(sub_category_id, body)
                )
            },
            onError = { _androidPhonesError.postValue(it) }
        )
    }
}

class ProductSearchViewModelFactory(
    private val productListingRepository: ProductRepositoryI
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProductSearchViewModel(productListingRepository) as T
    }
}
