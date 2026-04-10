package com.example.supercart.view.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecomerceapp.models.Product
import com.example.supercart.R
import com.example.supercart.databinding.FragmentAndroidBinding
import com.example.supercart.model.tables.toLocalProduct
import com.example.supercart.model.tables.AppDatabase
import com.example.supercart.model.tables.CartDao
import com.example.supercart.model.tables.LocalRepository
import com.example.supercart.view.UserPreferences
import com.example.supercart.view.adapters.AndroidAdapter
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.model.repository.ProductRepository
import com.example.supercart.viewModel.CartViewModel
import com.example.supercart.viewModel.CartViewModelFactory
import com.example.supercart.viewModel.ProductSearchViewModel
import com.example.supercart.viewModel.ProductSearchViewModelFactory

class AndroidFragment : Fragment() {

    lateinit var binding: FragmentAndroidBinding
    var androidList: ArrayList<Product>? = null
    lateinit var adapter: AndroidAdapter
    lateinit var userPreferences: UserPreferences
    lateinit var localRepository: LocalRepository
    lateinit var cartDao: CartDao
    lateinit var cartViewModel: CartViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAndroidBinding.inflate(inflater, container, false)

        userPreferences = UserPreferences(requireActivity())
        val appDatabase = AppDatabase.getInstance(requireActivity())
        cartDao = appDatabase.cartDao()
        localRepository = LocalRepository(appDatabase)
        val factory = CartViewModelFactory(localRepository)
        cartViewModel = ViewModelProvider(this, factory)[CartViewModel::class.java]

        setupRecyclerView()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val subId = arguments?.getString("subcategoryId") ?: return

        val api = ApiClient.retrofit.create(ApiService::class.java)
        val phonesVm = ViewModelProvider(
            requireActivity(),
            ProductSearchViewModelFactory(ProductRepository(api))
        )[ProductSearchViewModel::class.java]

        phonesVm.androidPhonesForSubcategory.observe(viewLifecycleOwner) { result ->
            if (result.subcategoryId == subId) {
                updateData(ArrayList(result.body.products))
            }
        }
        phonesVm.androidPhonesList(subId)
    }

    private fun setupRecyclerView() {
        binding.rvAndroid.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAndroid.adapter = AndroidAdapter(ArrayList(), emptyMap())
    }

    fun updateData(newList: ArrayList<Product>) {
        androidList = newList
        Log.d("AndroidFragment", "products count: ${newList.size}")

        val productQuantities = mutableMapOf<String, Int>()
        val userId = cartViewModel.getUserIdByEmailAndPassword(
            userPreferences.getUserEmail()!!,
            userPreferences.getUserPassword()!!
        )

        if (userId != null) {
            cartViewModel.getUserCartItems(userId).forEach {
                productQuantities[it.product_id.toString()] = it.quantity
            }
        }

        adapter = AndroidAdapter(newList, productQuantities)
        binding.rvAndroid.adapter = adapter

        adapter.setOnItemClickListener { productId ->
            val bundle = Bundle().apply { putString("productId", productId) }
            findNavController().navigate(R.id.action_categoryFragment_to_productDetailsFragment, bundle)
        }

        adapter.setOnQuantityDelta { product, _, delta ->
            val uid = cartViewModel.getUserIdByEmailAndPassword(
                userPreferences.getUserEmail()!!,
                userPreferences.getUserPassword()!!
            ) ?: return@setOnQuantityDelta

            cartViewModel.adjustCartLineQuantity(uid, product.toLocalProduct(), delta)
            updateData(newList)
        }
    }

}
