package com.example.supercart.view.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.supercart.R
import com.example.supercart.databinding.FragmentMyCartBinding
import com.example.supercart.model.tables.toLocalProduct
import com.example.supercart.model.tables.AppDatabase
import com.example.supercart.model.tables.LocalRepository
import com.example.supercart.view.UserPreferences
import com.example.supercart.view.adapters.CartAdapter
import com.example.supercart.viewModel.CartViewModel
import com.example.supercart.viewModel.CartViewModelFactory

class CartFragment : Fragment() {

    lateinit var binding: FragmentMyCartBinding
    lateinit var adapter: CartAdapter
    lateinit var viewModel: CartViewModel
    lateinit var userPreferences: UserPreferences
    lateinit var cartList: List<com.example.supercart.model.tables.UserCartItem>
    var cartUserId: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val appDatabase = AppDatabase.getInstance(requireContext())
        val localRepository = LocalRepository(appDatabase)
        viewModel = ViewModelProvider(this, CartViewModelFactory(localRepository))[CartViewModel::class.java]
        userPreferences = UserPreferences(requireContext())

        cartUserId = viewModel.getUserIdByEmailAndPassword(
            userPreferences.getUserEmail()!!,
            userPreferences.getUserPassword()!!
        )
        cartUserId?.let { viewModel.getUserCartItems(it) }

        binding.checkOutBtn.setOnClickListener {
            val items = viewModel.cartItems.value
            if (items.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Your cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            findNavController().navigate(R.id.action_myCartFragment_to_checkoutFragment)
        }

        setUpObservers()
    }

    private fun setUpObservers() {
        viewModel.cartItems.observe(viewLifecycleOwner) {
            var totalAmt = 0
            cartList = it
            cartList.forEach { item ->
                val unit = item.price.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0
                totalAmt += item.quantity * unit
            }
            val uid = cartUserId
            adapter = if (uid != null) {
                CartAdapter(it) { cartItem, _, delta ->
                    viewModel.adjustCartLineQuantity(uid, cartItem.toLocalProduct(), delta)
                }
            } else {
                CartAdapter(it) { _, _, _ -> }
            }
            binding.rvCartItems.layoutManager = LinearLayoutManager(requireContext())
            binding.rvCartItems.adapter = adapter
            binding.tvTotalAmount.text =
                getString(R.string.cart_total_fmt, totalAmt)
        }

        Log.d("cartItems4", viewModel.cartItems.toString())

        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it.toString(), Toast.LENGTH_LONG).show()
        }
    }
}
