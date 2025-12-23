package com.example.miniproject

import android.content.Intent
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.miniproject.adapter.PostAdapter
import com.example.miniproject.api.RetrofitClient
import com.example.miniproject.database.DatabaseHelper
import com.example.miniproject.databinding.ActivityMainBinding
import com.example.miniproject.model.Post
import com.example.miniproject.utils.ThemeManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var adapter: PostAdapter
    private var postList = listOf<Post>()

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            ThemeManager.applyTheme(this)
            super.onCreate(savedInstanceState)
            
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            setSupportActionBar(binding.toolbar)

            databaseHelper = DatabaseHelper(this)

            setupRecyclerView()
            setupInputs()

            // Initial Data Load
            if (savedInstanceState == null) {
                fetchPosts()
            } else {
                 // If rotating, maybe load from DB to avoid refetch, or let ViewModel handle (using DB here for simplicity)
                 loadPostsFromDb()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Using runOnUiThread just in case, though onCreate is on UI thread
            runOnUiThread {
                Toast.makeText(this, "Startup Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = PostAdapter(
            posts = listOf(),
            onItemClick = { post ->
                // Navigate to WebView
                val intent = WebViewActivity.newIntent(this, "https://jsonplaceholder.typicode.com/posts/${post.id}")
                startActivity(intent)
            },
            onLongClick = { post, view ->
                showPopupMenu(view, post)
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }
    
    // Popup Menu Implementation
    private fun showPopupMenu(view: View, post: Post) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.menu_context, popup.menu) // Reusing context menu items
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    Toast.makeText(this, "Editing ${post.title}", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_delete -> {
                    databaseHelper.deletePost(post.id)
                    loadPostsFromDb()
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
    
    // Context Menu Logic (Alternative to Popup, attached to View)
    override fun onCreateContextMenu(menu: ContextMenu?, v: View?, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.menu_context, menu)
    }

    private fun setupInputs() {
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listOf("All", "My Posts"))
        binding.spinnerFilter.adapter = spinnerAdapter
        
        binding.switchOffline.setOnCheckedChangeListener { _, isChecked -> 
            if (isChecked) {
                loadPostsFromDb()
                Toast.makeText(this, "Offline Mode: Showing Local Data", Toast.LENGTH_SHORT).show()
            } else {
                fetchPosts()
            }
        }
    }

    private fun fetchPosts() {
        RetrofitClient.instance.getPosts().enqueue(object : Callback<List<Post>> {
            override fun onResponse(call: Call<List<Post>>, response: Response<List<Post>>) {
                if (response.isSuccessful) {
                    response.body()?.let { posts ->
                        // Cache to DB
                        posts.forEach { databaseHelper.insertPost(it) }
                        // Update UI
                        loadPostsFromDb()
                    }
                }
            }

            override fun onFailure(call: Call<List<Post>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Network Error. Loading Offline Data.", Toast.LENGTH_LONG).show()
                loadPostsFromDb()
            }
        })
    }

    private fun loadPostsFromDb() {
        postList = databaseHelper.getAllPosts()
        adapter.updateData(postList)
    }
    
    // Options Menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.theme_light -> {
                ThemeManager.saveTheme(this, ThemeManager.THEME_LIGHT)
                recreate()
                true
            }
            R.id.theme_dark -> {
                ThemeManager.saveTheme(this, ThemeManager.THEME_DARK)
                recreate()
                true
            }
            R.id.theme_custom -> {
                ThemeManager.saveTheme(this, ThemeManager.THEME_CUSTOM)
                recreate()
                true
            }
            R.id.action_logout -> {
                val prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
                prefs.edit().clear().apply()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // No need to save manually as DB is persistent, but if we had transient filter states:
        // outState.putString("filter", binding.etSearch.text.toString())
    }
    
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        // logic to restore
    }
}
