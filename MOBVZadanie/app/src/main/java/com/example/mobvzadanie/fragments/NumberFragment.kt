package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.example.mobvzadanie.R
import com.example.mobvzadanie.viewmodels.NumberViewModel
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.activityViewModels

class NumberFragment : Fragment() {
    private val viewModel: NumberViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_number, container, false)

        val textView = view.findViewById<TextView>(R.id.textViewNumber)
        val button = view.findViewById<Button>(R.id.buttonGenerate)

        viewModel.randomNumber.observe(viewLifecycleOwner) { number ->
            textView.text = number.toString()
            Toast.makeText(requireContext(), "Nové číslo: $number", Toast.LENGTH_SHORT).show()
        }

        button.setOnClickListener {
            viewModel.generateRandomNumber()
        }

        return view
    }
}