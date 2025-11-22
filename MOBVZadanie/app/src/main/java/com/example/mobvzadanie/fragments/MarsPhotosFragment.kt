package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobvzadanie.R
import com.example.mobvzadanie.adapters.MarsPhotosAdapter
import com.example.mobvzadanie.data.MarsRepository
import com.example.mobvzadanie.viewmodels.MarsViewModel
import com.example.mobvzadanie.viewmodels.MarsViewModelFactory


class MarsPhotosFragment : Fragment(){
    private lateinit var viewModel : MarsViewModel
    private lateinit var adapter: MarsPhotosAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_mars_photos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recycle_view)
        adapter = MarsPhotosAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        val factory = MarsViewModelFactory(MarsRepository.getInstance())
        viewModel = ViewModelProvider(requireActivity(), factory)[MarsViewModel::class.java]

        // ✅ Potom nastav observer
        viewModel.photos.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }

        // ✅ A až nakoniec tlačidlo
        val loadButton = view.findViewById<Button>(R.id.load_button)
        loadButton.setOnClickListener {
            viewModel.loadMarsPhotos()
        }

        val clearButton = view.findViewById<Button>(R.id.clear_button)
        clearButton.setOnClickListener {
            viewModel.clearPhotos()
        }
    }
}