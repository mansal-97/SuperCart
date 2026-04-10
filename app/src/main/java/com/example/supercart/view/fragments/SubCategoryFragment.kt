package com.example.supercart.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.databinding.FragmentCategoryBinding
import com.example.supercart.model.local.subcategories
import com.example.supercart.model.repository.CategoryRepository
import com.example.supercart.model.repository.ProductRepository
import com.example.supercart.view.adapters.CategoryPagerAdapter
import com.example.supercart.viewModel.CatalogViewModel
import com.example.supercart.viewModel.CatalogViewModelFactory
import com.example.supercart.viewModel.ProductSearchViewModel
import com.example.supercart.viewModel.ProductSearchViewModelFactory
import com.google.android.material.tabs.TabLayoutMediator

class SubCategoryFragment : Fragment() {

    private lateinit var binding: FragmentCategoryBinding
    private lateinit var viewModel: CatalogViewModel
    private lateinit var productSearchViewModel: ProductSearchViewModel
    private var subCategories: List<subcategories> = emptyList()
    private var tabLayoutMediator: TabLayoutMediator? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val categoryId = arguments?.getString("categoryId")
        if (categoryId.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Invalid category ID", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
            return
        }

        val api = ApiClient.retrofit.create(ApiService::class.java)

        viewModel = ViewModelProvider(
            requireActivity(),
            CatalogViewModelFactory(CategoryRepository(api))
        )[CatalogViewModel::class.java]

        productSearchViewModel = ViewModelProvider(
            requireActivity(),
            ProductSearchViewModelFactory(ProductRepository(api))
        )[ProductSearchViewModel::class.java]

        viewModel.showLoading.observe(viewLifecycleOwner) { loading ->
            if (loading == true) {
                Toast.makeText(requireContext(), "Loading subcategories...", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.subCategoriesResult.observe(viewLifecycleOwner) { body ->
            if (body != null) {
                subCategories = body.subcategories
                bindSubcategoryPager(subCategories)
            }
        }

        productSearchViewModel.androidPhonesLoading.observe(viewLifecycleOwner) { loading ->
            if (loading == true) {
                Toast.makeText(requireContext(), "Loading products...", Toast.LENGTH_SHORT).show()
            }
        }

        productSearchViewModel.androidPhonesError.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.getSubCategories(categoryId)
    }

    override fun onDestroyView() {
        tabLayoutMediator?.detach()
        tabLayoutMediator = null
        super.onDestroyView()
    }

    private fun bindSubcategoryPager(list: List<subcategories>) {
        tabLayoutMediator?.detach()
        tabLayoutMediator = null

        if (list.isEmpty()) {
            binding.subcategoryTabLayout.visibility = View.GONE
            binding.categoryViewPager.adapter = null
            return
        }

        binding.subcategoryTabLayout.visibility = View.VISIBLE
        val ids = list.map { it.subcategory_id }
        binding.categoryViewPager.adapter = CategoryPagerAdapter(this, ids)

        tabLayoutMediator = TabLayoutMediator(
            binding.subcategoryTabLayout,
            binding.categoryViewPager
        ) { tab, position ->
            tab.text = list[position].subcategory_name
        }

        tabLayoutMediator?.attach()
    }
}