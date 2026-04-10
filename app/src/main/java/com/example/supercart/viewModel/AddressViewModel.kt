package com.example.supercart.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecomerceapp.models.RegisterUserResponse
import com.example.supercart.model.local.Address
import com.example.supercart.model.local.AddressResponse
import com.example.supercart.model.repository.interfaces.UserAddressRepositoryI

class AddressViewModel(val addressRepository: UserAddressRepositoryI) : ViewModel() {

    private val _addressList = MutableLiveData<AddressResponse?>()
    val addressList: LiveData<AddressResponse?> = _addressList

    private val _postAddressResponse = MutableLiveData<RegisterUserResponse>()
    val postAddressResponse: LiveData<RegisterUserResponse> = _postAddressResponse

    private val _postAddressError = MutableLiveData<String>()
    val postAddressError: LiveData<String> = _postAddressError

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getAllAddress(userId: String) {
        addressRepository.getAllAddress(
            userId,
            onSuccess = { _addressList.postValue(it) },
            onError = { _error.postValue(it) }
        )
    }

    fun postAddress(address: Address) {
        addressRepository.postAddress(
            address,
            onSuccess = { _postAddressResponse.postValue(it) },
            onError = { _postAddressError.postValue(it) }
        )
    }
}

class AddressViewModelFactory(
    private val addressRepository: UserAddressRepositoryI
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AddressViewModel(addressRepository) as T
    }
}
