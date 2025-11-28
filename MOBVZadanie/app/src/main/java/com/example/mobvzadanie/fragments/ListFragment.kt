package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobvzadanie.R

class ListFragment : Fragment(R.layout.fragment_list) {


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewItems)
        val editItemName = view.findViewById<EditText>(R.id.editItemName)
        val btnAddItem = view.findViewById<Button>(R.id.buttonAddItem)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())


    }
}
