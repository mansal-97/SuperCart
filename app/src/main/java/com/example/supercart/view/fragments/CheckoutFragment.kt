package com.example.supercart.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.R
import com.example.supercart.databinding.DialogAddAddressBinding
import com.example.supercart.databinding.FragmentCheckoutBinding
import com.example.supercart.model.local.Address
import com.example.supercart.model.local.AddressData
import com.example.supercart.model.local.DeliveryAddress
import com.example.supercart.model.local.Item
import com.example.supercart.model.local.OrderRequestBody
import com.example.supercart.model.repository.UserAddressRepository
import com.example.supercart.model.repository.UserOrderRepository
import com.example.supercart.model.tables.AppDatabase
import com.example.supercart.model.tables.LocalRepository
import com.example.supercart.model.tables.UserCartItem
import com.example.supercart.view.UserPreferences
import com.example.supercart.view.adapters.AddressAdapter
import com.example.supercart.view.adapters.CartFragmentAdapter
import com.example.supercart.view.adapters.PaymentOptionAdapter
import com.example.supercart.viewModel.CartViewModel
import com.example.supercart.viewModel.CartViewModelFactory
import com.example.supercart.viewModel.AddressViewModel
import com.example.supercart.viewModel.AddressViewModelFactory
import com.example.supercart.viewModel.OrdersViewModel
import com.example.supercart.viewModel.OrdersViewModelFactory

class CheckoutFragment : Fragment() {
    lateinit var binding: FragmentCheckoutBinding
    lateinit var cartViewModel: CartViewModel
    lateinit var addressViewModel: AddressViewModel
    lateinit var ordersViewModel: OrdersViewModel
    lateinit var userPreferences: UserPreferences
    lateinit var addressAdapter: AddressAdapter
    var selectedAddress: AddressData? = null
    val wiredPages = BooleanArray(4) { false }
    var tabLayoutMediator: TabLayoutMediator? = null

    var rvCheckoutCart: RecyclerView? = null
    var tvCheckoutCartTotal: TextView? = null
    var rvCheckoutSummaryItems: RecyclerView? = null
    var tvCheckoutSummaryTotal: TextView? = null
    var tvCheckoutSummaryAddressTitle: TextView? = null
    var tvCheckoutSummaryAddressBody: TextView? = null
    var tvCheckoutSummaryPayment: TextView? = null

    private val checkoutStepTitles: Array<Int> by lazy {
        arrayOf(
            R.string.checkout_tab_cart,
            R.string.checkout_tab_delivery,
            R.string.checkout_tab_payment,
            R.string.checkout_tab_summary
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userPreferences = UserPreferences(requireContext())
        val localRepo = LocalRepository(AppDatabase.getInstance(requireContext()))
        cartViewModel = ViewModelProvider(requireActivity(), CartViewModelFactory(localRepo))[CartViewModel::class.java]

        val api = ApiClient.retrofit.create(ApiService::class.java)
        addressViewModel = ViewModelProvider(
            this,
            AddressViewModelFactory(UserAddressRepository(api))
        )[AddressViewModel::class.java]
        ordersViewModel = ViewModelProvider(
            this,
            OrdersViewModelFactory(UserOrderRepository(api))
        )[OrdersViewModel::class.java]

        addressAdapter = AddressAdapter(emptyList()) { addr -> selectedAddress = addr }

        binding.checkoutViewPager.adapter = CheckoutPagesAdapter()
        binding.checkoutViewPager.offscreenPageLimit = 3

        tabLayoutMediator?.detach()
        tabLayoutMediator = TabLayoutMediator(
            binding.checkoutTabLayout,
            binding.checkoutViewPager
        ) { tab, position ->
            tab.text = getString(checkoutStepTitles[position])
        }
        tabLayoutMediator?.attach()

        binding.checkoutViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == 3) bindSummaryFields()
            }
        })

        loadCartForUser()
        loadAddresses()

        cartViewModel.cartItems.observe(viewLifecycleOwner) { items ->
            refreshCartUi(items)
        }

        cartViewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it.toString(), Toast.LENGTH_SHORT).show()
        }

        addressViewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it.toString(), Toast.LENGTH_SHORT).show()
        }
        ordersViewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it.toString(), Toast.LENGTH_SHORT).show()
        }

        addressViewModel.addressList.observe(viewLifecycleOwner) { resp ->
            val list = resp?.addresses.orEmpty()
            addressAdapter.updateData(list)
            if (selectedAddress == null && list.isNotEmpty()) {
                selectedAddress = list[0]
            }
        }

        ordersViewModel.postOrder.observe(viewLifecycleOwner) { msg ->
            if (msg.isNullOrBlank()) return@observe
            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            val uid = cartViewModel.getUserIdByEmailAndPassword(
                userPreferences.getUserEmail().orEmpty(),
                userPreferences.getUserPassword().orEmpty()
            )
            if (uid != null) {
                cartViewModel.clearCartForUser(uid)
            }
            ordersViewModel.consumePostOrderMessage()
            findNavController().popBackStack(R.id.homeFragment, false)
        }

        addressViewModel.postAddressResponse.observe(viewLifecycleOwner) {
            loadAddresses()
        }
        addressViewModel.postAddressError.observe(viewLifecycleOwner) { msg ->
            if (msg.isNotEmpty()) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }
    }

    private inner class CheckoutPagesAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemCount(): Int = 4

        override fun getItemViewType(position: Int): Int = position

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            val v = when (viewType) {
                0 -> inflater.inflate(R.layout.checkout_page_cart, parent, false)
                1 -> inflater.inflate(R.layout.checkout_page_delivery, parent, false)
                2 -> inflater.inflate(R.layout.checkout_page_payment, parent, false)
                else -> inflater.inflate(R.layout.checkout_page_summary, parent, false)
            }
            return object : RecyclerView.ViewHolder(v) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            wirePageIfNeeded(position, holder.itemView)
        }
    }

    private fun wirePageIfNeeded(position: Int, root: View) {
        if (wiredPages[position]) return
        wiredPages[position] = true
        when (position) {
            0 -> wireCartPage(root)
            1 -> wireDeliveryPage(root)
            2 -> wirePaymentPage(root)
            3 -> wireSummaryPage(root)
        }
    }

    private fun wireCartPage(root: View) {
        tvCheckoutCartTotal = root.findViewById(R.id.tvCheckoutCartTotal)
        rvCheckoutCart = root.findViewById(R.id.rvCheckoutCart)
        rvCheckoutCart?.layoutManager = LinearLayoutManager(requireContext())
        root.findViewById<Button>(R.id.btnCheckoutCartNext).setOnClickListener {
            selectCheckoutPage(1)
        }
        cartViewModel.cartItems.value?.let { refreshCartUi(it) }
    }

    private fun wireDeliveryPage(root: View) {
        val rv = root.findViewById<RecyclerView>(R.id.rvCheckoutAddresses)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = addressAdapter
        root.findViewById<Button>(R.id.btnCheckoutAddAddress).setOnClickListener { showAddAddressDialog() }
        root.findViewById<Button>(R.id.btnCheckoutDeliveryNext).setOnClickListener {
            if (selectedAddress == null) {
                Toast.makeText(requireContext(), "Please select an address", Toast.LENGTH_SHORT).show()
            } else {
                selectCheckoutPage(2)
            }
        }
    }

    private fun wirePaymentPage(root: View) {
        val labels = listOf(
            getString(R.string.payment_cod),
            getString(R.string.payment_internet_banking),
            getString(R.string.payment_card),
            getString(R.string.payment_paypal)
        )
        val saved = cartViewModel.selectedPaymentMethod.value
        val initialIdx = saved?.let { labels.indexOf(it).takeIf { idx -> idx >= 0 } } ?: 0
        if (saved.isNullOrBlank() || labels.indexOf(saved) < 0) {
            cartViewModel.selectedPaymentMethod.value = labels[initialIdx]
        }
        val paymentAdapter = PaymentOptionAdapter(labels, initialIdx) { label ->
            cartViewModel.selectedPaymentMethod.value = label
        }
        val rv = root.findViewById<RecyclerView>(R.id.rvCheckoutPaymentOptions)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = paymentAdapter

        root.findViewById<Button>(R.id.btnCheckoutPaymentNext).setOnClickListener {
            val pay = cartViewModel.selectedPaymentMethod.value
            if (pay.isNullOrBlank()) {
                Toast.makeText(requireContext(), "Please select a payment option", Toast.LENGTH_SHORT).show()
            } else {
                selectCheckoutPage(3)
            }
        }
    }

    private fun wireSummaryPage(root: View) {
        rvCheckoutSummaryItems = root.findViewById(R.id.rvCheckoutSummaryItems)
        tvCheckoutSummaryTotal = root.findViewById(R.id.tvCheckoutSummaryTotal)
        tvCheckoutSummaryAddressTitle = root.findViewById(R.id.tvCheckoutSummaryAddressTitle)
        tvCheckoutSummaryAddressBody = root.findViewById(R.id.tvCheckoutSummaryAddressBody)
        tvCheckoutSummaryPayment = root.findViewById(R.id.tvCheckoutSummaryPayment)
        rvCheckoutSummaryItems?.layoutManager = LinearLayoutManager(requireContext())
        root.findViewById<Button>(R.id.btnCheckoutPlaceOrder).setOnClickListener { placeOrder() }
        cartViewModel.cartItems.value?.let { refreshCartUi(it) }
    }

    private fun selectCheckoutPage(index: Int) {
        val i = index.coerceIn(0, 3)
        binding.checkoutViewPager.setCurrentItem(i, true)
    }

    private fun refreshCartUi(items: List<UserCartItem>) {
        val total = items.sumOf { it.quantity * it.price.toUnitPriceInt() }
        val totalLabel = getString(R.string.cart_total_fmt, total)
        tvCheckoutCartTotal?.text = totalLabel
        tvCheckoutSummaryTotal?.text = totalLabel
        val adapter = CartFragmentAdapter(items)
        rvCheckoutCart?.adapter = adapter
        rvCheckoutSummaryItems?.adapter = adapter
    }

    private fun bindSummaryFields() {
        val addr = selectedAddress
        if (addr != null) {
            tvCheckoutSummaryAddressTitle?.text = addr.title
            tvCheckoutSummaryAddressBody?.text = addr.address
        } else {
            tvCheckoutSummaryAddressTitle?.text = "—"
            tvCheckoutSummaryAddressBody?.text = ""
        }
        tvCheckoutSummaryPayment?.text =
            cartViewModel.selectedPaymentMethod.value ?: "—"
    }

    private fun loadCartForUser() {
        val uid = cartViewModel.getUserIdByEmailAndPassword(
            userPreferences.getUserEmail() ?: return,
            userPreferences.getUserPassword() ?: return
        ) ?: return
        cartViewModel.getUserCartItems(uid)
    }

    private fun loadAddresses() {
        val serverUserId = userPreferences.getUserId() ?: return
        addressViewModel.getAllAddress(serverUserId)
    }

    private fun showAddAddressDialog() {
        val dialogBinding = DialogAddAddressBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.etTitle.text.toString().trim()
            val addressText = dialogBinding.etAddress.text.toString().trim()
            if (title.isEmpty() || addressText.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val uid = userPreferences.getUserId() ?: run {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            addressViewModel.postAddress(
                Address(user_id = uid.toInt(), title = title, address = addressText)
            )
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun placeOrder() {
        val address = selectedAddress
        val paymentMethod = cartViewModel.selectedPaymentMethod.value
        if (address == null || paymentMethod.isNullOrBlank()) {
            Toast.makeText(requireContext(), "Missing address or payment method", Toast.LENGTH_SHORT).show()
            return
        }
        val uid = cartViewModel.getUserIdByEmailAndPassword(
            userPreferences.getUserEmail() ?: return,
            userPreferences.getUserPassword() ?: return
        ) ?: run {
            Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
            return
        }
        val items = cartViewModel.getUserCartItems(uid)
        if (items.isEmpty()) {
            Toast.makeText(requireContext(), "Cart is empty", Toast.LENGTH_SHORT).show()
            return
        }
        val itemList = items.map {
            Item(
                product_id = it.product_id.toInt(),
                quantity = it.quantity,
                unit_price = it.price.toUnitPriceInt()
            )
        }
        val totalBill = itemList.sumOf { it.unit_price * it.quantity }
        val serverUserId = userPreferences.getUserId() ?: run {
            Toast.makeText(requireContext(), "Missing user id", Toast.LENGTH_SHORT).show()
            return
        }
        val body = OrderRequestBody(
            user_id = serverUserId.toInt(),
            bill_amount = totalBill,
            delivery_address = DeliveryAddress(title = address.title, address = address.address),
            payment_method = paymentMethod,
            items = itemList
        )
        ordersViewModel.postOrder(body)
    }

    private fun String.toUnitPriceInt(): Int =
        filter { it.isDigit() }.toIntOrNull() ?: 0

}
