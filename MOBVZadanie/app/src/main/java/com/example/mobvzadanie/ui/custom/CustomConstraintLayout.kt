package com.example.mobvzadanie.ui.custom

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.navigation.findNavController
import com.example.mobvzadanie.R

class CustomConstraintLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    init {
        LayoutInflater.from(context).inflate(R.layout.custom_layout, this, true)
        Log.d("CustomLayout", "CustomConstraintLayout inflated")

        val iconFeed : ImageView = findViewById(R.id.icon_list)
        iconFeed.setOnClickListener {
            findNavController().navigate(R.id.feedFragment)
        }

        val iconMap : ImageView = findViewById(R.id.icon_map)
        iconMap.setOnClickListener {
            findNavController().navigate(R.id.mapFragment)
        }

        val iconProfile : ImageView = findViewById(R.id.icon_profile)
        iconProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }
    }
    // pridanie metod, ktore dokazu menit stav widgetu
    // .. napriklad zvyraznenie, aktivnej ikony
}