package com.example.supercart.view

import android.view.View
import com.example.supercart.databinding.ViewHolderAndroidBinding

enum class CartRowMode {
    Catalog,
    Cart
}

fun ViewHolderAndroidBinding.bindCartQuantityUi(quantity: Int, mode: CartRowMode) {
    when (mode) {
        CartRowMode.Catalog -> {
            if (quantity <= 0) {
                addCartBtn.visibility = View.VISIBLE
                qtyStepper.visibility = View.GONE
            } else {
                addCartBtn.visibility = View.GONE
                qtyStepper.visibility = View.VISIBLE
                tvQtyValue.text = quantity.toString()
            }
        }
        CartRowMode.Cart -> {
            addCartBtn.visibility = View.GONE
            qtyStepper.visibility = View.VISIBLE
            tvQtyValue.text = quantity.toString()
        }
    }
}
