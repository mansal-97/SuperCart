package com.example.supercart.model.repository

import com.example.ecomerceapp.models.ApiService
import com.example.ecomerceapp.models.LoginRequestBody
import com.example.ecomerceapp.models.LoginResponseBody
import com.example.ecomerceapp.models.RegisterUserBody
import com.example.ecomerceapp.models.RegisterUserResponse
import com.example.supercart.model.repository.interfaces.UserAuthRepositoryI
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserAuthRepository( val apiService: ApiService) : UserAuthRepositoryI {

    override fun registerUser(
        registerUserBody: RegisterUserBody,
        onLoading: (Boolean) -> Unit,
        onSuccess: (RegisterUserResponse) -> Unit,
        onError: (String) -> Unit
    ) {
        onLoading(true)
        apiService.registerUser(registerUserBody).enqueue(object : Callback<RegisterUserResponse> {
            override fun onResponse(
                call: Call<RegisterUserResponse>,
                response: Response<RegisterUserResponse>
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

            override fun onFailure(call: Call<RegisterUserResponse>, t: Throwable) {
                onLoading(false)
                t.printStackTrace()
                onError("Error is : $t")
            }
        })
    }

    override fun loginUser(
        loginRequestBody: LoginRequestBody,
        onLoading: (Boolean) -> Unit,
        onSuccess: (LoginResponseBody) -> Unit,
        onError: (String) -> Unit
    ) {
        onLoading(true)
        apiService.loginUser(loginRequestBody).enqueue(object : Callback<LoginResponseBody> {
            override fun onResponse(
                call: Call<LoginResponseBody>,
                response: Response<LoginResponseBody>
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

            override fun onFailure(call: Call<LoginResponseBody>, t: Throwable) {
                onLoading(false)
                t.printStackTrace()
                onError("Error is : $t")
            }
        })
    }
}
