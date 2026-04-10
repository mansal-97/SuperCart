package com.example.supercart.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.R
import com.example.supercart.databinding.FragmentHomeBinding
import com.example.supercart.model.repository.CategoryRepository
import com.example.supercart.view.adapters.CategoryAdapter
import com.example.supercart.viewModel.CatalogViewModel
import com.example.supercart.viewModel.CatalogViewModelFactory

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var vm: CatalogViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val api = ApiClient.retrofit.create(ApiService::class.java)

        vm = ViewModelProvider(
            requireActivity(),
            CatalogViewModelFactory(CategoryRepository(api))
        )[CatalogViewModel::class.java]

        vm.showLoading.observe(viewLifecycleOwner) { loading ->
            if (loading == true) {
                Toast.makeText(requireContext(), "Loading categories...", Toast.LENGTH_SHORT).show()
            }
        }

        vm.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

        vm.categoriesResult.observe(viewLifecycleOwner) { body ->
            if (body != null) {
                val adapter = CategoryAdapter(body.categories)
                binding.rvCategories.layoutManager = GridLayoutManager(requireContext(), 2)
                binding.rvCategories.adapter = adapter

                adapter.setOnClickCategoryItemListner { category, _ ->
                    findNavController().navigate(
                        R.id.action_homeFragment_to_categoryFragment,
                        bundleOf(
                            "categoryId" to category.category_id,
                            "categoryName" to category.category_name
                        )
                    )
                }
            }
        }

        vm.getCategories()
    }
}