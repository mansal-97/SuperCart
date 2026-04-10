package com.example.supercart.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.supercart.model.local.CategoriesResponse
import com.example.supercart.model.local.subCategoryResponse
import com.example.supercart.model.repository.interfaces.CategoryRepositoryI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val repository: CategoryRepositoryI
) : ViewModel() {

    val error: LiveData<String> = repository.error
    val showLoading: LiveData<Boolean> = repository.showLoading
    val categoriesResult: LiveData<CategoriesResponse> = repository.categoriesResult
    val subCategoriesResult: LiveData<subCategoryResponse> = repository.subCategoriesResult

    fun getCategories() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getCategories()
        }
    }

    fun getSubCategories(categoryId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getSubCategories(categoryId)
        }
    }
}

class CatalogViewModelFactory(
    private val categoryCatalogRepository: CategoryRepositoryI
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CatalogViewModel(categoryCatalogRepository) as T
    }
}