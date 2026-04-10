package com.example.supercart.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.ecomerceapp.models.ApiClient
import com.example.ecomerceapp.models.ApiService
import com.example.supercart.R
import com.example.supercart.databinding.FragmentProductDetailsBinding
import com.example.supercart.databinding.ItemProductSpecRowBinding
import com.example.supercart.model.local.ProductDetails
import com.example.supercart.model.repository.ProductRepository
import com.example.supercart.view.adapters.ProductImagesAdapter
import com.example.supercart.view.adapters.UserReviewsAdapter
import com.example.supercart.viewModel.ProductSearchViewModel
import com.example.supercart.viewModel.ProductSearchViewModelFactory

class ProductDetailsFragment : Fragment() {

    private lateinit var binding: FragmentProductDetailsBinding

    private lateinit var viewModel: ProductSearchViewModel
    private var dotsPageCallback: ViewPager2.OnPageChangeCallback? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProductDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val productId = arguments?.getString("productId") ?: return

        val api = ApiClient.retrofit.create(ApiService::class.java)
        viewModel = ViewModelProvider(
            this,
            ProductSearchViewModelFactory(ProductRepository(api))
        )[ProductSearchViewModel::class.java]

        viewModel.getProductDetails(productId)

        viewModel.apiProductDetailsResult.observe(viewLifecycleOwner) { productDetails ->
            bindProductDetails(productDetails)
        }

        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
    }

    private fun bindProductDetails(product: ProductDetails) {
        val productData = product.product

        binding.tvProductTitle.text = productData.product_name
        binding.tvDescription.text = productData.description
        binding.tvPrice.text = "$ ${productData.price.trim()}"
        binding.ratingBar.rating = productData.average_rating.toFloatOrNull() ?: 0f

        val imagePaths = productData.images.map { it.image }
        val imageAdapter = ProductImagesAdapter(imagePaths)
        binding.viewPagerImages.adapter = imageAdapter
        setupDotsIndicator(imagePaths.size)

        binding.specsContainer.removeAllViews()
        val inflater = layoutInflater
        for (spec in productData.specifications) {
            val row = ItemProductSpecRowBinding.inflate(inflater, binding.specsContainer, true)
            row.tvSpecLabel.text = spec.title
            row.tvSpecValue.text = spec.specification
        }

        val reviews = productData.reviews.orEmpty().filter { review ->
            review.user_name.isNotBlank() || review.title.isNotBlank() ||
                review.description.isNotBlank() || review.rating > 0.0
        }
        binding.tvReviewsSectionTitle.visibility = View.VISIBLE
        if (reviews.isEmpty()) {
            binding.tvReviewsEmpty.visibility = View.VISIBLE
            binding.recyclerReviews.visibility = View.GONE
        } else {
            binding.tvReviewsEmpty.visibility = View.GONE
            binding.recyclerReviews.visibility = View.VISIBLE
            binding.recyclerReviews.layoutManager = LinearLayoutManager(requireContext())
            binding.recyclerReviews.adapter = UserReviewsAdapter(reviews)
        }
    }

    private fun setupDotsIndicator(pageCount: Int) {
        dotsPageCallback?.let { binding.viewPagerImages.unregisterOnPageChangeCallback(it) }
        dotsPageCallback = null
        binding.dotsIndicator.removeAllViews()

        if (pageCount <= 1) {
            binding.dotsIndicator.visibility = View.GONE
            return
        }
        binding.dotsIndicator.visibility = View.VISIBLE

        val density = resources.displayMetrics.density
        val dotSize = (8 * density).toInt().coerceAtLeast(1)
        val dotMarginEnd = (6 * density).toInt()
        val dots = ArrayList<ImageView>(pageCount)
        repeat(pageCount) { index ->
            val dot = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(dotSize, dotSize).apply {
                    if (index < pageCount - 1) marginEnd = dotMarginEnd
                }
                scaleType = ImageView.ScaleType.FIT_XY
                setImageResource(
                    if (index == 0) R.drawable.dot_indicator_selected
                    else R.drawable.dot_indicator_unselected
                )
            }
            binding.dotsIndicator.addView(dot)
            dots.add(dot)
        }

        val callback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                dots.forEachIndexed { i, imageView ->
                    imageView.setImageResource(
                        if (i == position) R.drawable.dot_indicator_selected
                        else R.drawable.dot_indicator_unselected
                    )
                }
            }
        }
        dotsPageCallback = callback
        binding.viewPagerImages.registerOnPageChangeCallback(callback)
    }

}
