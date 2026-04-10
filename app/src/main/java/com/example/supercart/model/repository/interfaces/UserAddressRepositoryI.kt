package com.example.supercart.model.repository.interfaces

import com.example.ecomerceapp.models.RegisterUserResponse
import com.example.supercart.model.local.Address
import com.example.supercart.model.local.AddressResponse

interface UserAddressRepositoryI {
    fun getAllAddress(
        userId: String,
        onSuccess: (AddressResponse?) -> Unit,
        onError: (String) -> Unit
    )

    fun postAddress(
        address: Address,
        onSuccess: (RegisterUserResponse) -> Unit,
        onError: (String) -> Unit
    )
}
