package com.sharynin.myfirstapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

typealias HomeFragment = OneFragment
typealias FragmentOne = OneFragment

class OneFragment : Fragment() {

    private val moviesAdapter = MoviesAdapter()
    private var allMovies: List<MovieModel> = emptyList()

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var etFrom: EditText
    private lateinit var etTo: EditText

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_one, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etFrom = view.findViewById(R.id.et_from)
        etTo = view.findViewById(R.id.et_to)
        val btnApply = view.findViewById<Button>(R.id.btn_apply)
        tvEmptyState = view.findViewById(R.id.tv_empty_state)
        progressBar = view.findViewById(R.id.progress_loading)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = moviesAdapter

        btnApply.setOnClickListener {
            val from = etFrom.text.toString().replace(',', '.').toDoubleOrNull()
            val to = etTo.text.toString().replace(',', '.').toDoubleOrNull()
            applyFilter(from, to)
        }

        loadMoviesFromFirestore()
    }

    private fun loadMoviesFromFirestore() {
        progressBar.visibility = View.VISIBLE
        tvEmptyState.visibility = View.GONE

        FirebaseFirestore.getInstance()
            .collection("movies")
            .get()
            .addOnSuccessListener { documents ->
                if (!isAdded) return@addOnSuccessListener
                progressBar.visibility = View.GONE

                val loaded = ArrayList<MovieModel>()
                for (doc in documents) {
                    val title = doc.getString("title") ?: ""
                    val genre = doc.getString("genre") ?: ""
                    val director = doc.getString("director") ?: ""
                    val year = doc.getLong("year") ?: 0L
                    val rating = doc.getDouble("rating") ?: 0.0
                    loaded.add(
                        MovieModel(
                            title = title,
                            genre = genre,
                            director = director,
                            year = year,
                            rating = rating
                        )
                    )
                }
                allMovies = loaded.sortedByDescending { it.rating }

                val from = etFrom.text.toString().replace(',', '.').toDoubleOrNull()
                val to = etTo.text.toString().replace(',', '.').toDoubleOrNull()
                applyFilter(from, to)
            }
            .addOnFailureListener { exception ->
                if (!isAdded) return@addOnFailureListener
                progressBar.visibility = View.GONE
                Toast.makeText(
                    requireContext(),
                    exception.localizedMessage ?: "Ошибка загрузки списка",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun applyFilter(from: Double?, to: Double?) {
        val count = moviesAdapter.setupMovies(allMovies, from, to)
        if (count == 0) {
            tvEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
}
