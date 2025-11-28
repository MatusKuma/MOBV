package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import com.example.mobvzadanie.R
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.databinding.FragmentLoginBinding
import com.example.mobvzadanie.viewmodels.AuthViewModel
import com.google.android.material.snackbar.Snackbar

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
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
        _binding = FragmentLoginBinding.bind(view)
        viewModel.clear()
        // Zabezpečíme, že LiveData nebude obsahovať starý používateľský objekt
        viewModel.resetLoginResult()

        // --- POZOROVANIE LOGIN ---
        viewModel.loginResult.observe(viewLifecycleOwner) { result ->
            if (result == null) return@observe
            val (message, user) = result
            if (user != null) {
                PreferenceData.getInstance().putUser(requireContext(), user)
                requireView().findNavController().navigate(R.id.action_loginFragment_to_feedFragment)
            } else {
                Snackbar.make(
                    view.findViewById(R.id.btnLoginSubmit),
                    message,
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        // --- LOGIN BUTTON ---
        binding.btnLoginSubmit.setOnClickListener {
            val username = binding.editUsername.text.toString()
            val password = binding.editPassword.text.toString()
            viewModel.loginUser(username, password, requireContext())
        }

        // --- ZABUDOL SOM HESLO BUTTON ---
        binding.btnForgotPassword.setOnClickListener {
            // Vytvoríme dialog s textovým inputom pre email
            val emailInput = EditText(requireContext())
            emailInput.hint = "Zadajte email"

            AlertDialog.Builder(requireContext())
                .setTitle("Obnova hesla")
                .setMessage("Zadajte svoj email pre obnovenie hesla")
                .setView(emailInput)
                .setPositiveButton("Odoslať") { dialog, _ ->
                    val email = emailInput.text.toString().trim()
                    if (email.isNotEmpty()) {
                        // Volanie ViewModelu na reset hesla
                        viewModel.resetPassword(email, requireContext())
                    } else {
                        Toast.makeText(requireContext(), "Zadajte email", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }
                .setNegativeButton("Zrušiť") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        viewModel.resetPasswordResult.observe(viewLifecycleOwner) { result ->
            result?.let { (message, success) ->
                if (success) {
                    Toast.makeText(requireContext(), "Email bol odoslaný", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Chyba: $message", Toast.LENGTH_SHORT).show()
                }
            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
