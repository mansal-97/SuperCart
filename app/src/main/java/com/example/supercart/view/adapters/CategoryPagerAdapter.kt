package com.example.supercart.view.adapters

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.supercart.view.fragments.AndroidFragment

class CategoryPagerAdapter(
    fragment: Fragment,
    val subcategoryIds: List<String>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = subcategoryIds.size

    override fun createFragment(position: Int): Fragment =
        AndroidFragment().apply {
            arguments = Bundle().apply {
                putString("subcategoryId", subcategoryIds[position])
            }
        }
}
