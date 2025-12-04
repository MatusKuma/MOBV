package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentLoginBinding
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var viewModel: AuthViewModel
    private var binding: FragmentLoginBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[AuthViewModel::class.java]
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentLoginBinding.bind(view).apply {
            lifecycleOwner = viewLifecycleOwner
            model = viewModel
        }.also { bnd ->
            viewModel.loginResult.observe(viewLifecycleOwner) {
                if (it.isNotEmpty()) {
                    Snackbar.make(
                        bnd.submitButton,
                        it,
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
            viewModel.userResult.observe(viewLifecycleOwner) {
                it?.let { user ->
                    PreferenceData.Companion.getInstance().putUser(requireContext(), user)
                    requireView().findNavController().navigate(R.id.feedFragment)
                } ?: PreferenceData.Companion.getInstance().putUser(requireContext(), null)
            }
            bnd.resetButton.setOnClickListener {
                findNavController().navigate(R.id.resetPasswordFragment)
            }
        }

        view.findViewById<TextInputLayout>(R.id.input1).setHint(getString(R.string.username).replaceFirstChar{it.titlecase()})
        view.findViewById<TextInputLayout>(R.id.input2).setHint(getString(R.string.password).replaceFirstChar{it.titlecase()})
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}