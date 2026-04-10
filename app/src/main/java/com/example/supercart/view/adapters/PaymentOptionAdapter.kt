package com.example.supercart.view.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.supercart.databinding.ItemPaymentOptionBinding
import com.example.supercart.view.viewHolders.PaymentOptionViewHolder

class PaymentOptionAdapter(
    private var items: List<String>,
    private var selectedIndex: Int,
    private val onItemSelected: (String) -> Unit
) : RecyclerView.Adapter<PaymentOptionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentOptionViewHolder {
        val binding = ItemPaymentOptionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PaymentOptionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaymentOptionViewHolder, position: Int) {
        holder.bind(items[position], position == selectedIndex)

        val select = {
            if (selectedIndex != position) {
                selectedIndex = position
                notifyDataSetChanged()
            }
            onItemSelected(items[position])
        }
        holder.binding.root.setOnClickListener { select() }
    }

    override fun getItemCount(): Int = items.size
}
