package com.example.mobvzadanie

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.mobvzadanie.databinding.FragmentListBinding

class ListFragment : Fragment(R.layout.fragment_list) {

    private var binding: FragmentListBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentListBinding.bind(view)

        binding?.textList?.text = "Zoznam"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
