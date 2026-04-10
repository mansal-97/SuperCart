package com.example.supercart.model.repository.interfaces

import androidx.lifecycle.MutableLiveData
import com.example.supercart.model.local.CategoriesResponse
import com.example.supercart.model.local.subCategoryResponse

interface CategoryRepositoryI {
    val error: MutableLiveData<String>
    val showLoading: MutableLiveData<Boolean>

    val categoriesResult: MutableLiveData<CategoriesResponse>
    val subCategoriesResult: MutableLiveData<subCategoryResponse>

    suspend fun getCategories()

    suspend fun getSubCategories(categoryId: String)
}
