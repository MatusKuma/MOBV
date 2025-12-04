package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.R
import com.google.android.material.snackbar.Snackbar

class RegisterFragment : Fragment(R.layout.fragment_signup) {
    private lateinit var viewModel: AuthViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[AuthViewModel::class.java]

        viewModel.registrationResult.observe(viewLifecycleOwner){
            if (it.second != null){
                findNavController().navigate(R.id.loginFragment)
            }else{
                Snackbar.make(
                    view.findViewById(R.id.btn_reg),
                    it.first,
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        view.findViewById<TextView>(R.id.btn_reg).apply {
            setOnClickListener {
                viewModel.registerUser(
                    view.findViewById<EditText>(R.id.editTextUsername).text.toString(),
                    view.findViewById<EditText>(R.id.editTextEmail).text.toString(),
                    view.findViewById<EditText>(R.id.editTextPassword1).text.toString()
                )
            }
        }
    }
}