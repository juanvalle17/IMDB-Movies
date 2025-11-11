package com.example.appimdb

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Log
import android.widget.Button
import android.content.Intent
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.appimdb.models.Movie
import com.example.appimdb.api.RetroFitClient
import com.example.appimdb.adapter.MovieAdapter
import android.widget.EditText
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appimdb.R

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MovieAdapter
    private lateinit var searchInput: EditText
    private lateinit var logoutButton: Button
    private var movieList = listOf<Movie>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerMovies)
        searchInput = findViewById(R.id.searchInput)
        logoutButton = findViewById(R.id.btnLogout)
        adapter = MovieAdapter(emptyList())

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadMovies()

        // Filtrado en tiempo real
        searchInput.addTextChangedListener { text ->
            val filtered = movieList.filter {
                it.title.contains(text.toString(), ignoreCase = true)
            }
            adapter.updateList(filtered)
        }

        // Logout: limpia sesión y vuelve a Login
        logoutButton.setOnClickListener {
            val session = com.example.appimdb.auth.SessionManager(this)
            session.clearSession()
            startActivity(Intent(this, com.example.appimdb.auth.LoginActivity::class.java))
            finish()
        }
    }

    private fun loadMovies() {
        RetroFitClient.instance.getTopMovies().enqueue(object : Callback<List<Movie>> {
            override fun onResponse(call: Call<List<Movie>>, response: Response<List<Movie>>) {
                if (response.isSuccessful && response.body() != null) {
                    movieList = response.body()!!
                    adapter.updateList(movieList)
                }
            }

            override fun onFailure(call: Call<List<Movie>>, t: Throwable) {
                t.printStackTrace()
            }
        })
    }
}