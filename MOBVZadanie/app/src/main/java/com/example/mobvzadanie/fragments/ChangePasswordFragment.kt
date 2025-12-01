package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.mobvzadanie.R
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.databinding.FragmentChangePasswordBinding
import com.example.mobvzadanie.viewmodels.AuthViewModel

class ChangePasswordFragment : Fragment(R.layout.fragment_change_password) {

    private var _binding: FragmentChangePasswordBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(DataRepository.getInstance(requireContext())) as T
            }
        })[AuthViewModel::class.java]
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentChangePasswordBinding.bind(view)
        viewModel.clear()
        binding.btnChangePasswordConfirm.setOnClickListener {
            val oldPass = binding.editOldPassword.text.toString()
            val newPass = binding.editNewPassword.text.toString()

            if (oldPass.isNotEmpty() && newPass.isNotEmpty()) {
                viewModel.changePassword(oldPass, newPass, requireContext())
            } else {
                Toast.makeText(requireContext(), "Vyplňte obe polia", Toast.LENGTH_SHORT).show()
            }
        }

        // Pozorovanie výsledku
        viewModel.changePasswordResult.observe(viewLifecycleOwner) { result ->
            result?.let {
                val (message, success) = it
                if (success) {
                    Toast.makeText(requireContext(), "Heslo bolo úspešne zmenené", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
