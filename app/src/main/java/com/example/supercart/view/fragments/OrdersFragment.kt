package com.example.supercart.view.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.databinding.FragmentOrdersBinding
import com.example.supercart.model.repository.UserOrderRepository
import com.example.supercart.view.UserPreferences
import com.example.supercart.view.adapters.OrdersAdapter
import com.example.supercart.viewModel.OrdersViewModel
import com.example.supercart.viewModel.OrdersViewModelFactory

class OrdersFragment : Fragment() {

   lateinit var binding: FragmentOrdersBinding

   lateinit var ordersViewModel: OrdersViewModel
   lateinit var ordersAdapter: OrdersAdapter
   lateinit var userPreferences: UserPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())
        val api = ApiClient.retrofit.create(ApiService::class.java)
        ordersViewModel = ViewModelProvider(
            this,
            OrdersViewModelFactory(UserOrderRepository(api))
        )[OrdersViewModel::class.java]

        ordersAdapter = OrdersAdapter(emptyList())
        binding.rvOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrders.adapter = ordersAdapter

        val userId = userPreferences.getUserId().toString()
        ordersViewModel.getAllOrders(userId)

        ordersViewModel.ordersList.observe(viewLifecycleOwner) { response ->
            val orders = response.orders
            Log.d("orders", orders.toString())
            binding.ordersCount.text = "Total Orders: ${orders.size}"
            ordersAdapter.updateData(orders)
        }

        ordersViewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it.toString(), Toast.LENGTH_SHORT).show()
        }
    }

}
