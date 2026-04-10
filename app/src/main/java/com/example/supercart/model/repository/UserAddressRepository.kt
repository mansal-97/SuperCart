package com.example.supercart.model.repository

import com.example.ecomerceapp.models.ApiService
import com.example.ecomerceapp.models.RegisterUserResponse
import com.example.supercart.model.local.Address
import com.example.supercart.model.local.AddressResponse
import com.example.supercart.model.repository.interfaces.UserAddressRepositoryI
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserAddressRepository(val apiService: ApiService) : UserAddressRepositoryI {

    override fun getAllAddress(
        userId: String,
        onSuccess: (AddressResponse?) -> Unit,
        onError: (String) -> Unit
    ) {
        apiService.getAllAddress(userId).enqueue(object : Callback<AddressResponse> {
            override fun onResponse(
                call: Call<AddressResponse>,
                response: Response<AddressResponse>
            ) {
                if (response.isSuccessful) {
                    onSuccess(response.body())
                } else {
                    onError("Error: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<AddressResponse>, t: Throwable) {
                t.printStackTrace()
                onError(t.toString())
            }
        })
    }

    override fun postAddress(
        address: Address,
        onSuccess: (RegisterUserResponse) -> Unit,
        onError: (String) -> Unit
    ) {
        apiService.postAddress(address).enqueue(object : Callback<RegisterUserResponse> {
            override fun onResponse(
                call: Call<RegisterUserResponse>,
                response: Response<RegisterUserResponse>
            ) {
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

            override fun onFailure(call: Call<RegisterUserResponse>, t: Throwable) {
                onError("Error is : $t")
            }
        })
    }
}
