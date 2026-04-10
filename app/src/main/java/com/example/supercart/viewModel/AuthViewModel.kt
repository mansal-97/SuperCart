package com.example.supercart.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecomerceapp.models.LoginRequestBody
import com.example.ecomerceapp.models.LoginResponseBody
import com.example.ecomerceapp.models.RegisterUserBody
import com.example.ecomerceapp.models.RegisterUserResponse
import com.example.supercart.model.repository.interfaces.UserAuthRepositoryI

class AuthViewModel(
    private val authRepository: UserAuthRepositoryI
) : ViewModel() {

    private val _registerLoading = MutableLiveData<Boolean>()
    val registerLoading: LiveData<Boolean> = _registerLoading

    private val _registerResponse = MutableLiveData<RegisterUserResponse>()
    val registerResponse: LiveData<RegisterUserResponse> = _registerResponse

    private val _registerError = MutableLiveData<String>()
    val registerError: LiveData<String> = _registerError

    private val _loginLoading = MutableLiveData<Boolean>()
    val loginLoading: LiveData<Boolean> = _loginLoading

    private val _loginResponse = MutableLiveData<LoginResponseBody>()
    val loginResponse: LiveData<LoginResponseBody> = _loginResponse

    private val _loginError = MutableLiveData<String>()
    val loginError: LiveData<String> = _loginError

    fun registerUser(registerUserBody: RegisterUserBody) {
        authRepository.registerUser(
            registerUserBody,
            onLoading = { _registerLoading.postValue(it) },
            onSuccess = { _registerResponse.postValue(it) },
            onError = { _registerError.postValue(it) }
        )
    }

    fun loginUser(loginRequestBody: LoginRequestBody) {
        authRepository.loginUser(
            loginRequestBody,
            onLoading = { _loginLoading.postValue(it) },
            onSuccess = { _loginResponse.postValue(it) },
            onError = { _loginError.postValue(it) }
        )
    }
}

class AuthViewModelFactory(
    private val authRepository: UserAuthRepositoryI
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(authRepository) as T
    }
}
