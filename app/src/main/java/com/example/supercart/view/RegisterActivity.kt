package com.example.supercart.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.ecomerceapp.models.RegisterUserBody
import com.example.supercart.databinding.ActivityRegisterBinding
import com.example.supercart.model.repository.UserAuthRepository
import com.example.supercart.viewModel.AuthViewModel
import com.example.supercart.viewModel.AuthViewModelFactory

class RegisterActivity : AppCompatActivity() {

    lateinit var binding: ActivityRegisterBinding
    lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initializeViewModel()
        setUpObservers()

        binding.registerBtn.setOnClickListener {
            val name = binding.nameEt.text.toString().trim()
            val mobile = binding.mobileNoEt.text.toString().trim()
            val email = binding.emailEt.text.toString().trim()
            val password = binding.passwordEt.text.toString().trim()

            if (name.isNotEmpty() && mobile.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                viewModel.registerUser(RegisterUserBody(name, mobile, email, password))
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.loginText.setOnClickListener {
            finish()
        }
    }

    private fun setUpObservers() {
        viewModel.registerLoading.observe(this) { loading ->
            if (loading == true) {
                binding.registerBtn.isEnabled = false
                Toast.makeText(this, "Registering user...", Toast.LENGTH_SHORT).show()
            } else {
                binding.registerBtn.isEnabled = true
            }
        }
        viewModel.registerResponse.observe(this) { response ->
            if (response != null) {
                Toast.makeText(this, "Registration Successful!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
        viewModel.registerError.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, "Error: $message", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun initializeViewModel() {
        val api = ApiClient.retrofit.create(ApiService::class.java)
        viewModel = ViewModelProvider(
            this,
            AuthViewModelFactory(UserAuthRepository(api))
        )[AuthViewModel::class.java]
    }
}
