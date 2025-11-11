package com.example.appimdb

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appimdb.adapter.MovieAdapter
import com.example.appimdb.api.RetroFitClient
import com.example.appimdb.auth.LoginActivity
import com.example.appimdb.auth.SessionManager
import com.example.appimdb.models.Movie
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    private lateinit var adapter: MovieAdapter
    private var movieList = listOf<Movie>()
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Se revierte a setContentView con el layout para eliminar la dependencia de ViewBinding
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        recyclerView = findViewById(R.id.recyclerMovies)
        adapter = MovieAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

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
        when (item.itemId) {
            R.id.action_toggle_view -> {
                adapter.isGridView = !adapter.isGridView
                if (adapter.isGridView) {
                    recyclerView.layoutManager = GridLayoutManager(this, 2)
                    item.icon = getDrawable(android.R.drawable.ic_menu_agenda)
                } else {
                    recyclerView.layoutManager = LinearLayoutManager(this)
                    item.icon = getDrawable(android.R.drawable.ic_menu_gallery)
                }
                adapter.notifyItemRangeChanged(0, adapter.itemCount)
                return true
            }
            R.id.action_favorites -> {
                val intent = Intent(this, FavoritesActivity::class.java)
                startActivity(intent)
                return true
            }
            R.id.action_logout -> {
                val session = SessionManager(this)
                session.clearSession()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadMovies() {
        // Se asegura que RetrofitClient y Movie estén importados y sean correctos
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