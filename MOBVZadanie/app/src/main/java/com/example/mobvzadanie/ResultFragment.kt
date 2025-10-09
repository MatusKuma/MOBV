package com.example.mobvzadanie

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.example.mobvzadanie.databinding.FragmentResultBinding

class ResultFragment : Fragment(R.layout.fragment_result) {

    private val args: ResultFragmentArgs by navArgs()
    private var binding: FragmentResultBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentResultBinding.bind(view)

        binding?.textResult?.text =
            "Ste prihlásený ako: ${args.username}\nHeslo: ${args.password}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
