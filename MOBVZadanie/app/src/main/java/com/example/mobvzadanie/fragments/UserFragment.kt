package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.mobvzadanie.R
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.model.User
import com.example.mobvzadanie.databinding.FragmentUserBinding
import kotlinx.coroutines.launch

class UserFragment : Fragment(R.layout.fragment_user) {

    private var _binding: FragmentUserBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: DataRepository
    private var userId: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentUserBinding.bind(view)

        repository = DataRepository.getInstance(requireContext())

        // Z Bundle
        userId = arguments?.getString("userId")

        userId?.let { uid ->
            lifecycleScope.launch {
                val (msg, user) = repository.apiGetUser(uid)
                if (user != null) {
                    showUser(user)
                } else {
                    // napr. Toast alebo fallback
                }
            }
        }
    }

    private fun showUser(user: User) {
        binding.tvUsername.text = user.username
        binding.tvUserId.text = user.id

        val photoUrl = user.photo
        Glide.with(this)
            .load(photoUrl ?: R.drawable.ic_launcher_background)
            .circleCrop()
            .into(binding.imgProfilePhoto)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
