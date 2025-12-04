package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mobvzadanie.R

class IntroFragment : Fragment(R.layout.fragment_intro) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val navController = findNavController()

        val logBtn : Button = view.findViewById(R.id.button_log)
        logBtn.setOnClickListener {
            navController.navigate(R.id.loginFragment)
        }

        val regBtn : Button = view.findViewById(R.id.button_reg)
        regBtn.setOnClickListener {
            navController.navigate(R.id.regFragment)
        }
    }
}