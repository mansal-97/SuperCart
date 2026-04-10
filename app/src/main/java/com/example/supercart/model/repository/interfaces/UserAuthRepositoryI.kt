package com.example.supercart.model.repository.interfaces

import com.example.ecomerceapp.models.LoginRequestBody
import com.example.ecomerceapp.models.LoginResponseBody
import com.example.ecomerceapp.models.RegisterUserBody
import com.example.ecomerceapp.models.RegisterUserResponse

interface UserAuthRepositoryI {
    fun registerUser(
        registerUserBody: RegisterUserBody,
        onLoading: (Boolean) -> Unit,
        onSuccess: (RegisterUserResponse) -> Unit,
        onError: (String) -> Unit
    )

    fun loginUser(
        loginRequestBody: LoginRequestBody,
        onLoading: (Boolean) -> Unit,
        onSuccess: (LoginResponseBody) -> Unit,
        onError: (String) -> Unit
    )
}
