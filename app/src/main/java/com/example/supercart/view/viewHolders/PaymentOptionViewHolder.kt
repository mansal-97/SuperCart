package com.example.supercart.view.viewHolders

import androidx.recyclerview.widget.RecyclerView
import com.example.supercart.databinding.ItemPaymentOptionBinding

class PaymentOptionViewHolder(val binding: ItemPaymentOptionBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(label: String, isSelected: Boolean) {
        binding.tvPaymentLabel.text = label
        binding.radioSelected.isChecked = isSelected
    }
}
