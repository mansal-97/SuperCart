package com.example.supercart.view.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.R
import com.example.supercart.databinding.FragmentSearchBinding
import com.example.supercart.model.local.ProductByQuery
import com.example.supercart.model.repository.ProductRepository
import com.example.supercart.model.tables.AppDatabase
import com.example.supercart.model.tables.LocalRepository
import com.example.supercart.model.tables.toLocalProduct
import com.example.supercart.view.UserPreferences
import com.example.supercart.view.adapters.SearchAdapter
import com.example.supercart.viewModel.CartViewModel
import com.example.supercart.viewModel.CartViewModelFactory
import com.example.supercart.viewModel.ProductSearchViewModel
import com.example.supercart.viewModel.ProductSearchViewModelFactory

class SearchFragment : Fragment() {
    lateinit var binding: FragmentSearchBinding
    private lateinit var productSearchViewModel: ProductSearchViewModel
    private lateinit var cartViewModel: CartViewModel
    private lateinit var userPreferences: UserPreferences
    private lateinit var adapter: SearchAdapter
    private var currentProductList = emptyList<ProductByQuery>()
    private val productQuantities = mutableMapOf<String, Int>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())
        val localRepo = LocalRepository(AppDatabase.getInstance(requireContext()))
        cartViewModel = ViewModelProvider(requireActivity(), CartViewModelFactory(localRepo))[CartViewModel::class.java]

        val api = ApiClient.retrofit.create(ApiService::class.java)
        productSearchViewModel = ViewModelProvider(
            requireActivity(),
            ProductSearchViewModelFactory(ProductRepository(api))
        )[ProductSearchViewModel::class.java]

        productSearchViewModel.clearProductByQueryResult()

        productSearchViewModel.productByQueryLoading.observe(viewLifecycleOwner) {}
        productSearchViewModel.productByQueryError.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

        binding.etSearchBox.addTextChangedListener { text ->
            val hasText = text.isNullOrBlank().not()
            binding.ivClearSearch.visibility = if (hasText) View.VISIBLE else View.GONE
        }

        binding.ivClearSearch.setOnClickListener {
            binding.etSearchBox.text?.clear()
            binding.ivClearSearch.visibility = View.GONE
        }

        binding.etSearchBox.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearchBox.text.toString().trim()
                if (query.isNotEmpty()) performSearch(query)
                true
            } else {
                false
            }
        }

        binding.etSearchBox.post {
            binding.etSearchBox.requestFocus()
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.etSearchBox, InputMethodManager.SHOW_IMPLICIT)
        }

        productSearchViewModel.productByQueryResponse.observe(viewLifecycleOwner) { body ->
            if (body == null) return@observe
            currentProductList = body.products
            syncQuantitiesFromCart()
            adapter = SearchAdapter(
                currentProductList,
                productQuantities.toMap(),
                ::onProductClick,
                ::onQuantityDelta
            )
            binding.rvProduct.layoutManager = LinearLayoutManager(requireContext())
            binding.rvProduct.adapter = adapter
            if (currentProductList.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.no_search_results), Toast.LENGTH_SHORT).show()
            }
        }

        binding.ivSearchIcon.setOnClickListener {
            val query = binding.etSearchBox.text.toString().trim()
            if (query.isNotEmpty()) performSearch(query)
        }
    }

    fun focusSearchField() {
        if (!this::binding.isInitialized) return
        binding.etSearchBox.requestFocus()
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.etSearchBox, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun syncQuantitiesFromCart() {
        productQuantities.clear()
        val userId = cartViewModel.getUserIdByEmailAndPassword(
            userPreferences.getUserEmail() ?: "",
            userPreferences.getUserPassword() ?: ""
        ) ?: return
        cartViewModel.getUserCartItems(userId).forEach {
            productQuantities[it.product_id.toString()] = it.quantity
        }
    }

    private fun performSearch(query: String) {
        adapter = SearchAdapter(emptyList(), emptyMap(), ::onProductClick, ::onQuantityDelta)
        binding.rvProduct.adapter = adapter
        binding.rvProduct.layoutManager = LinearLayoutManager(requireContext())
        productSearchViewModel.getProductByQuery(query)
    }

    private fun onProductClick(product: ProductByQuery) {
        findNavController().navigate(
            R.id.action_searchFragment_to_productDetailsFragment,
            bundleOf("productId" to product.product_id)
        )
    }

    private fun onQuantityDelta(product: ProductByQuery, position: Int, delta: Int) {
        val userId = cartViewModel.getUserIdByEmailAndPassword(
            userPreferences.getUserEmail() ?: "",
            userPreferences.getUserPassword() ?: ""
        ) ?: return
        cartViewModel.adjustCartLineQuantity(userId, product.toLocalProduct(), delta)
        val next = (productQuantities[product.product_id] ?: 0) + delta
        if (next <= 0) {
            productQuantities.remove(product.product_id)
        } else {
            productQuantities[product.product_id] = next
        }
        adapter.updateQuantities(productQuantities.toMap(), position)
    }
}
