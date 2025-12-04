package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentResetPasswordBinding
import com.google.android.material.snackbar.Snackbar

class ResetPasswordFragment : Fragment(R.layout.fragment_reset_password) {
    private lateinit var viewModel: AuthViewModel
    private lateinit var binding: FragmentResetPasswordBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[AuthViewModel::class.java]
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentResetPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.apply {
            lifecycleOwner = viewLifecycleOwner
            model = viewModel
        }.also { bnd ->
            viewModel.resetStatus.observe(viewLifecycleOwner) { status ->
                viewModel.resetMessage.observe(viewLifecycleOwner) { message ->
                    if (status == "success") {
                        findNavController().navigate(R.id.introFragment)
                    } else {
                        Snackbar.make(
                            bnd.root,
                            status.toString(),
                            Snackbar.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}