package com.example.supercart.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.example.supercart.R
import com.example.supercart.databinding.ActivityDashboardBinding
import com.example.supercart.model.tables.AppDatabase
import com.example.supercart.model.tables.LocalRepository
import com.example.supercart.view.fragments.SearchFragment
import com.example.supercart.viewModel.CartViewModel
import com.example.supercart.viewModel.CartViewModelFactory
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var cartViewModel: CartViewModel
    private lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        userPreferences = UserPreferences(this)

        val localRepo = LocalRepository(AppDatabase.getInstance(this))
        cartViewModel = ViewModelProvider(this, CartViewModelFactory(localRepo))[CartViewModel::class.java]

        val navHost = supportFragmentManager.findFragmentById(R.id.dashboardNavHost) as NavHostFragment
        navController = navHost.navController

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.searchFragment,
                R.id.myCartFragment,
                R.id.ordersFragment
            ),
            binding.drawerLayout
        )

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration)

        val titleView = binding.toolbar.findViewById<TextView>(R.id.titletv)
        val toolbarSearch = binding.toolbar.findViewById<ImageView>(R.id.ivToolbarSearch)

        navController.addOnDestinationChangedListener { _, destination, arguments ->
            val showSearch =
                destination.id == R.id.homeFragment ||
                    destination.id == R.id.searchFragment
            toolbarSearch.visibility = if (showSearch) View.VISIBLE else View.GONE

            titleView.text = when (destination.id) {
                R.id.homeFragment -> getString(R.string.toolbar_title_home)
                R.id.categoryFragment -> {
                    val raw = arguments?.getString("categoryName").orEmpty().trim()
                    if (raw.isNotEmpty()) raw.uppercase(Locale.getDefault())
                    else getString(R.string.category_screen_title)
                }
                R.id.searchFragment -> getString(R.string.toolbar_title_home)
                R.id.productDetailsFragment -> getString(R.string.product_details_title)
                R.id.myCartFragment -> getString(R.string.drawer_cart)
                R.id.ordersFragment -> getString(R.string.drawer_orders)
                R.id.checkoutFragment -> getString(R.string.checkout_toolbar_title)
                else -> getString(R.string.toolbar_title_home)
            }

            bindNavigationDrawerSelection(destination.id)
        }

        toolbarSearch.setOnClickListener {
            when (navController.currentDestination?.id) {
                R.id.homeFragment ->
                    navController.navigate(R.id.action_homeFragment_to_searchFragment)
                R.id.searchFragment ->
                    getSearchFragment()?.focusSearchField()
                else -> {
                    if (navController.popBackStack(R.id.homeFragment, false)) {
                        binding.root.post {
                            navController.navigate(R.id.action_homeFragment_to_searchFragment)
                        }
                    }
                }
            }
        }

        val initialShowSearch =
            navController.currentDestination?.id == R.id.homeFragment ||
                navController.currentDestination?.id == R.id.searchFragment
        toolbarSearch.visibility = if (initialShowSearch) View.VISIBLE else View.GONE
        titleView.text = getString(R.string.toolbar_title_home)

        binding.navView.bindUserHeader(userPreferences)
        bindNavigationDrawerSelection(navController.currentDestination?.id ?: R.id.homeFragment)

        binding.navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.logout -> {
                    logOutUser()
                    binding.drawerLayout.closeDrawers()
                    true
                }
                R.id.profile -> {
                    Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show()
                    binding.drawerLayout.closeDrawers()
                    true
                }
                else -> {
                    val handled = NavigationUI.onNavDestinationSelected(item, navController)
                    if (handled) binding.drawerLayout.closeDrawers()
                    handled
                }
            }
        }
    }

    private fun getSearchFragment(): SearchFragment? {
        val navHost = supportFragmentManager.findFragmentById(R.id.dashboardNavHost) as? NavHostFragment
        return navHost?.childFragmentManager?.primaryNavigationFragment as? SearchFragment
    }

    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
            || super.onSupportNavigateUp()
    }

    private fun bindNavigationDrawerSelection(destinationId: Int) {
        val selectedItem = when (destinationId) {
            R.id.homeFragment, R.id.searchFragment -> R.id.homeFragment
            R.id.myCartFragment -> R.id.myCartFragment
            R.id.ordersFragment -> R.id.ordersFragment
            else -> null
        }
        val menu = binding.navView.menu
        listOf(R.id.homeFragment, R.id.myCartFragment, R.id.ordersFragment).forEach { id ->
            menu.findItem(id)?.isChecked = selectedItem != null && id == selectedItem
        }
    }

    private fun logOutUser() {
        cartViewModel.logoutUser(userPreferences.getUserEmail()!!, userPreferences.getUserPassword()!!)
        userPreferences.logoutUser()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
