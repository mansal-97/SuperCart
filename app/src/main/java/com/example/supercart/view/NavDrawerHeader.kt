package com.example.supercart.view

import android.widget.TextView
import com.example.supercart.R
import com.google.android.material.navigation.NavigationView

fun NavigationView.bindUserHeader(preferences: UserPreferences) {
    val header = getHeaderView(0)
    val fullName = preferences.getUserFullName().orEmpty().trim()
    val displayName = fullName.ifBlank { preferences.getUserEmail().orEmpty().trim() }
    val nameTv = header.findViewById<TextView>(R.id.nameTv)
    nameTv.text = if (displayName.isNotEmpty()) {
        context.getString(R.string.nav_header_welcome_format, displayName)
    } else {
        context.getString(R.string.nav_header_welcome_generic)
    }
    header.findViewById<TextView>(R.id.emailTv).text =
        preferences.getUserEmail().orEmpty()
    val phone = preferences.getUserMobile().orEmpty().trim()
    header.findViewById<TextView>(R.id.phoneTv).text =
        phone.ifEmpty { context.getString(R.string.nav_header_phone_placeholder) }
}
