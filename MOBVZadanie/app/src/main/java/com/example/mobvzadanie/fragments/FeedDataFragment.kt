package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobvzadanie.R
import com.example.mobvzadanie.adapters.FeedAdapter
import com.example.mobvzadanie.databinding.FragmentFeedDataBinding
import com.example.mobvzadanie.model.MyItem
import com.example.mobvzadanie.viewmodels.FeedViewModel

class FeedDataFragment : Fragment(R.layout.fragment_feed_data) {

    private var binding: FragmentFeedDataBinding? = null
    private val viewModel: FeedViewModel by activityViewModels()
    private lateinit var adapter: FeedAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentFeedDataBinding.bind(view)

        adapter = FeedAdapter()

        val addButton = view.findViewById<Button>(R.id.button_add)
        addButton.setOnClickListener { viewModel.addItem(MyItem(3, "Dalsia polozka")) }

        binding!!.feedRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding!!.feedRecyclerView.adapter = adapter

        // Pozorovanie zmien v LiveData
        viewModel.feedItems.observe(viewLifecycleOwner) { items ->
            adapter.updateItems(items)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
