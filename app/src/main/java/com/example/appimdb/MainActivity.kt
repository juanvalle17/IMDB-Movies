package com.example.appimdb

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MovieAdapter
    private lateinit var searchInput: EditText
    private var movieList = listOf<Movie>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recyclerView = findViewById(R.id.recyclerMovies)
        searchInput = findViewById(R.id.searchInput)
        adapter = MovieAdapter(emptyList())
        binding.recyclerMovies.layoutManager = LinearLayoutManager(this)
        binding.recyclerMovies.adapter = adapter

        loadMovies()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.search_menu, menu)
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val filtered = movieList.filter {
                    it.title.contains(newText.orEmpty(), ignoreCase = true)
                }
                adapter.updateList(filtered)
                return true
            }
        })

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_toggle_view -> {
                adapter.isGridView = !adapter.isGridView
                if (adapter.isGridView) {
                    binding.recyclerMovies.layoutManager = GridLayoutManager(this, 2)
                    item.icon = getDrawable(android.R.drawable.ic_menu_agenda)
                } else {
                    binding.recyclerMovies.layoutManager = LinearLayoutManager(this)
                    item.icon = getDrawable(android.R.drawable.ic_menu_gallery)
                }
                adapter.notifyItemRangeChanged(0, adapter.itemCount)
                true
            }
            R.id.action_favorites -> {
                val intent = Intent(this, FavoritesActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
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
                if (response.isSuccessful) {
                    movieList = response.body() ?: emptyList()
                    adapter.updateList(movieList)
                }
            }

            override fun onFailure(call: Call<List<Movie>>, t: Throwable) {
                t.printStackTrace()
            }
        })
    }
}