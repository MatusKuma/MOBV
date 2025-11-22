package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.mobvzadanie.R
import com.example.mobvzadanie.databinding.FragmentFeedBinding

class FeedFragment : Fragment(R.layout.fragment_feed) {

    private var binding: FragmentFeedBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentFeedBinding.bind(view)

        // Defaultne zobrazi MapFragment
        childFragmentManager.beginTransaction()
            .replace(R.id.feedNavHostFragment, MapFragment())
            .commit()

        // Setup dolnej navigácie
        binding?.bottomNavigationView?.setOnItemSelectedListener { item ->
            val selectedFragment = when(item.itemId) {
                R.id.navigation_map -> MapFragment()
                R.id.navigation_list -> ListFragment()
                R.id.navigation_livedata -> FeedDataFragment()
                R.id.mars_photos -> MarsPhotosFragment()
                R.id.navigation_number -> NumberFragment()
                else -> MapFragment()
            }

            childFragmentManager.beginTransaction()
                .replace(R.id.feedNavHostFragment, selectedFragment)
                .commit()

            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
