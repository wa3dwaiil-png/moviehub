package com.cyber7.moviehub

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyber7.moviehub.data.Movie
import com.cyber7.moviehub.data.YtsClient
import com.cyber7.moviehub.ui.MovieAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rv = findViewById<RecyclerView>(R.id.rvMovies)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = MovieAdapter { movie -> openPlayer(movie) }
        rv.adapter = adapter

        lifecycleScope.launch {
            try {
                val api = YtsClient.create()
                val res = api.listMovies(limit = 30, sortBy = "rating")
                adapter.submit(res.data.movies ?: emptyList())
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "YTS unreachable: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openPlayer(movie: Movie) {
        val i = Intent(this, PlayerActivity::class.java)
        i.putExtra("movie", movie)
        startActivity(i)
    }
}
