package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobvzadanie.adapters.UserAdapter
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.databinding.FragmentListBinding
import com.example.mobvzadanie.viewmodels.UserListViewModel

class ListFragment : Fragment() {

    private lateinit var viewModel: UserListViewModel
    private lateinit var binding: FragmentListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(
            requireActivity(),
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UserListViewModel(DataRepository.getInstance(requireContext())) as T
                }
            }
        )[UserListViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // DataBinding
        binding.apply {
            lifecycleOwner = viewLifecycleOwner
            model = viewModel
        }

        // RecyclerView + Adapter
        val adapter = UserAdapter()
        binding.feedRecyclerview.layoutManager = LinearLayoutManager(context)
        binding.feedRecyclerview.adapter = adapter

        // Pozorovanie dát
        viewModel.feed_items.observe(viewLifecycleOwner) { items ->
            adapter.updateItems(items ?: emptyList())
        }

        // Pull-to-refresh
        binding.pullRefresh.setOnRefreshListener {
            viewModel.updateItems()
        }

        // Loading indikátor
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.pullRefresh.isRefreshing = isLoading
        }

        // Správy (toasty)
        viewModel.message.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { msg ->
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
