package com.example.mobvzadanie.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentUserDetailBinding

class UserDetail : Fragment(R.layout.fragment_user_detail) {
    private var binding: FragmentUserDetailBinding? = null


    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding = FragmentUserDetailBinding.bind(view)
        // Získaj údaje odoslané ako argumenty
        val userName = arguments?.getString("userName") ?: "Unknown"
        val profileUrl = arguments?.getString("profileUrl") ?: ""
        val profileUpdated = arguments?.getString("profileUpdated") ?: ""


        // Nastav údaje do UI
        binding?.apply {
            userNameText.text = userName
            userDate.text = getString(R.string.last_updated, profileUpdated)
            // Nastav profilovku  cez Glide
            Glide.with(this@UserDetail)
                .load(profileUrl)
                .skipMemoryCache(true)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .placeholder(R.drawable.icon_profile) // Defaultný obrázok
                .into(userProfileImage)
        }
    }
}