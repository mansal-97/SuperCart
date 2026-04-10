package com.example.ecomerceapp.models

import com.example.supercart.model.local.ProductReview
import com.example.supercart.model.local.ProductReviewJsonDeserializer
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object ApiClient {
    const val IMAGES_BASE_URL: String = "http://103.163.198.93/myshop/images/"

    fun imageUrl(relativePath: String?): String {
        if (relativePath.isNullOrBlank()) return ""
        return IMAGES_BASE_URL+ relativePath
    }

    val retrofit : Retrofit by lazy{

        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY

        val okHttp = OkHttpClient.Builder().addInterceptor(loggingInterceptor).build()

        Retrofit.Builder().apply {
            baseUrl("http://103.163.198.93/myshop/index.php/")
            client(okHttp)
            addConverterFactory(GsonConverterFactory.create())
        }.build()

    }

}