package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentProfileBinding

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var binding: FragmentProfileBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentProfileBinding.bind(view)

        binding?.textProfile?.text = "Profil"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
