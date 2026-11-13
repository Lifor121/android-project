package com.sharynin.myfirstapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

typealias OneFragment = HomeFragment
typealias FragmentOne = HomeFragment

class HomeFragment : Fragment() {

    private val myAdapter = PhonesAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        val etFrom = root.findViewById<EditText>(R.id.et_from)
        val etTo = root.findViewById<EditText>(R.id.et_to)
        val btnApply = root.findViewById<Button>(R.id.btn_apply)

        val recyclerView = root.findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = myAdapter

        loadData()

        btnApply.setOnClickListener {
            val from = etFrom.text.toString().toIntOrNull()
            val to = etTo.text.toString().toIntOrNull()
            loadData(from, to)
        }

        return root
    }

    private fun loadData(from: Int? = null, to: Int? = null) {
        myAdapter.setupPhones(PhonesData.phonesArr, from, to)
    }
}
