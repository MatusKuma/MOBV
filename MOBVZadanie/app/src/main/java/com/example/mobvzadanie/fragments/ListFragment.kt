package com.example.mobvzadanie.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobvzadanie.R
import com.example.mobvzadanie.adapters.ItemAdapter

class ListFragment : Fragment(R.layout.fragment_list) {

    private lateinit var adapter: ItemAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewItems)
        val editItemName = view.findViewById<EditText>(R.id.editItemName)
        val btnAddItem = view.findViewById<Button>(R.id.buttonAddItem)

        adapter = ItemAdapter(mutableListOf())
        // Pridáme predvyplnených 20 položiek
        for (i in 1..20) {
            adapter.addItem("Položka $i")
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        btnAddItem.setOnClickListener {
            val newItem = editItemName.text.toString().trim()
            if (newItem.isNotEmpty()) {
                adapter.addItem(newItem)
                editItemName.text.clear()
            }
        }
    }
}
