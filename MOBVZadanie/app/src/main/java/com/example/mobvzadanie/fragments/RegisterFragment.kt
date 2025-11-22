package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.example.mobvzadanie.R
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.databinding.FragmentRegisterBinding
import com.example.mobvzadanie.viewmodels.RegisterViewModel
import com.google.android.material.snackbar.Snackbar

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(DataRepository.getInstance(requireContext())) as T
            }
        })[AuthViewModel::class.java]
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRegisterBinding.bind(view)



        // Pozorovanie LiveData
        viewModel.registrationResult.observe(viewLifecycleOwner){
            if (it.second != null){
                requireView().findNavController().navigate(R.id.action_registerFragment_to_feedFragment)
            }else{
                Snackbar.make(
                    view.findViewById(R.id.btnRegisterSubmit),
                    it.first,
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }


        binding.btnRegisterSubmit.setOnClickListener {
            val username = binding.editRegisterUsername.text.toString()
            val email = binding.editRegisterEmail.text.toString()
            val password = binding.editRegisterPassword.text.toString()
            viewModel.registerUser(username, email, password)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
