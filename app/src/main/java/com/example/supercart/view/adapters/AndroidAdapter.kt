package com.example.supercart.view.adapters

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.FragmentActivity
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.example.ecomerceapp.models.Product
import com.example.supercart.R
import com.example.supercart.databinding.ViewHolderAndroidBinding
import com.example.supercart.view.CartRowMode
import com.example.supercart.view.bindCartQuantityUi
import com.example.supercart.view.viewHolders.AndroidViewHolder
import androidx.navigation.findNavController
import com.example.supercart.view.DashboardActivity

class AndroidAdapter(
    val androidList: List<Product>, val itemQuantities: Map<String, Int>
) : RecyclerView.Adapter<AndroidViewHolder>() {

    private var onItemClick: ((productId: String) -> Unit)? = null
    private var onQuantityDelta: ((product: Product, position: Int, delta: Int) -> Unit)? = null
    fun setOnItemClickListener(listener: (productId: String) -> Unit) {
        onItemClick = listener
    }

    fun setOnQuantityDelta(listener: (product: Product, position: Int, delta: Int) -> Unit) {
        onQuantityDelta = listener
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AndroidViewHolder {
        val binding = ViewHolderAndroidBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AndroidViewHolder(binding)
    }
    override fun onBindViewHolder(holder: AndroidViewHolder, position: Int) {
        val product = androidList[position]
        holder.bind(product)

        val quantity = itemQuantities[product.product_id] ?: 0
        holder.binding.bindCartQuantityUi(quantity, CartRowMode.Catalog)

        holder.itemView.setOnClickListener {
            val activity = holder.itemView.context as? DashboardActivity ?: return@setOnClickListener
            activity.findNavController(R.id.dashboardNavHost).navigate(
                R.id.action_categoryFragment_to_productDetailsFragment,
                Bundle().apply { putString("productId", product.product_id) }
            )
        }

        val deltaListener: (Int) -> Unit = { d ->
            Log.d("AndroidAdapter", "qty delta $d for ${product.product_id}")
            onQuantityDelta?.invoke(product, position, d)
        }

        holder.binding.addCartBtn.setOnClickListener { deltaListener(+1) }
        holder.binding.btnQtyPlus.setOnClickListener { deltaListener(+1) }
        holder.binding.btnQtyMinus.setOnClickListener { deltaListener(-1) }
    }

    override fun getItemCount(): Int = androidList.size

}
