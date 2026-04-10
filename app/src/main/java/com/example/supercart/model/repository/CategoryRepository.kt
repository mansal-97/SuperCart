package com.example.supercart.model.repository

import androidx.lifecycle.MutableLiveData
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.model.local.CategoriesResponse
import com.example.supercart.model.local.subCategoryResponse
import com.example.supercart.model.repository.interfaces.CategoryRepositoryI
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CategoryRepository(val apiService: ApiService) : CategoryRepositoryI {

    override val error = MutableLiveData<String>()
    override val showLoading = MutableLiveData<Boolean>()

    override val categoriesResult = MutableLiveData<CategoriesResponse>()
    override val subCategoriesResult = MutableLiveData<subCategoryResponse>()

    override suspend fun getCategories() {
        showLoading.postValue(true)
        try {
            val response = apiService.categoriesList()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    categoriesResult.postValue(body)
                } else {
                    error.postValue("Empty response")
                }
            } else {
                error.postValue("Error: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            error.postValue(e.message ?: "Something went wrong")
        } finally {
            showLoading.postValue(false)
        }
    }

    override suspend fun getSubCategories(categoryId: String) {
        showLoading.postValue(true)
        try {
            val response = apiService.subCategoriesList(categoryId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    subCategoriesResult.postValue(body)
                } else {
                    error.postValue("Empty response")
                }
            } else {
                error.postValue("Error: ${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            error.postValue(e.message ?: "Something went wrong")
        } finally {
            showLoading.postValue(false)
        }
    }
}