package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.adapters.FeedAdapter
import com.example.mobvzadanie.viewmodels.FeedViewModel
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentFeedBinding
import com.google.android.material.snackbar.Snackbar

class FeedFragment: Fragment(R.layout.fragment_feed) {
    private lateinit var viewModel: FeedViewModel
    private var binding: FragmentFeedBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(requireActivity(), object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FeedViewModel(DataRepository.Companion.getInstance(requireContext())) as T
            }
        })[FeedViewModel::class.java]
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentFeedBinding.bind(view).apply {
            lifecycleOwner = viewLifecycleOwner
        }.also { bnd ->
            bnd.feedRecyclerview.layoutManager = LinearLayoutManager(context)
            // Create an instance of the FeedAdapter with the onItemClick listener
            val feedAdapter = FeedAdapter { userName, profileUrl, profileUpdated ->
                val bundle = Bundle().apply {
                    putString("userName", userName)
                    putString("profileUrl", profileUrl)
                    putString("profileUpdated", profileUpdated)
                }
                findNavController().navigate(R.id.action_feedFragment_to_userDetail, bundle)
            }
            bnd.feedRecyclerview.adapter = feedAdapter

            viewModel.feed_items.observe(viewLifecycleOwner) { items ->
                Log.d("FeedFragment", "nove hodnoty $items")
                if (items != null) {
                    feedAdapter.updateItems(items.filterNotNull() ?: emptyList())
                }
            }

            bnd.pullRefresh.setOnRefreshListener {
                viewModel.updateItems()
            }

            viewModel.loading.observe(viewLifecycleOwner) {
                bnd.pullRefresh.isRefreshing = it
            }

            if (!PreferenceData.Companion.getInstance().getSharing(requireContext())) {
                Snackbar.make(
                    bnd.root,
                    getString(R.string.turn_on_sharing_location),
                    Snackbar.LENGTH_LONG
                ).show()
            }

            viewModel.updateItems()
        }
    }
}