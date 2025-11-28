package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import androidx.navigation.findNavController
import com.example.mobvzadanie.R
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.databinding.FragmentRegisterBinding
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
        viewModel.clear()
        // Pozorovanie LiveData s bezpečnou kontrolou null
        viewModel.registrationResult.observe(viewLifecycleOwner) { result ->
            if (result == null) return@observe

            val (message, user) = result

            if (user != null) {
                // Skontrolujeme špeciálne hodnoty uid
                when (user.id) {
                    "-1" -> { // Username už existuje
                        Snackbar.make(
                            view.findViewById(R.id.btnRegisterSubmit),
                            "Používateľské meno už existuje. Vyberte iné.",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                    "-2" -> { // Email už existuje
                        Snackbar.make(
                            view.findViewById(R.id.btnRegisterSubmit),
                            "Email už existuje. Použite iný email.",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                    else -> {
                        // Úspešná registrácia
                        requireView().findNavController().navigate(R.id.action_registerFragment_to_feedFragment)
                    }
                }
            } else {
                // Iná chyba, napr. prázdne polia alebo sieť
                Snackbar.make(
                    view.findViewById(R.id.btnRegisterSubmit),
                    message,
                    Snackbar.LENGTH_LONG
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
