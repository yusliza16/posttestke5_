package com.ica304.myapplication

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var storyRecycler: RecyclerView
    private lateinit var btnAdd: FloatingActionButton
    private val posts = ArrayList<Post>()
    private lateinit var adapter: PostAdapter

    private val ADD_POST_REQUEST = 100
    private val EDIT_POST_REQUEST = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        storyRecycler = findViewById(R.id.storyRecycler)
        btnAdd = findViewById(R.id.btnAdd)

        // --- Story Dummy Data ---
        val storyList = listOf(
            Story("Rina", "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d"),
            Story("Dika", "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e"),
            Story("Liza", "https://images.unsplash.com/photo-1544005313-94ddf0286df2"),
            Story("Bayu", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde"),
            Story("Salsa", "https://images.unsplash.com/photo-1502767089025-6572583495b0"),
            Story("Hafidz", "https://images.unsplash.com/photo-1547425260-76bcadfb4f2c")
        )

        val storyAdapter = StoryAdapter(storyList)
        storyRecycler.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        storyRecycler.adapter = storyAdapter

        // --- Feed Dummy Data ---
        posts.add(
            Post(
                "Rina",
                "Lihat pemandangan pagi 🌅",
                "https://images.unsplash.com/photo-1506744038136-46273834b3fb"
            )
        )
        posts.add(
            Post(
                "Dika",
                "Liburan ke pantai 🏖️",
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e"
            )
        )
        posts.add(
            Post(
                "Liza",
                "Hari yang produktif ☕",
                "https://images.unsplash.com/photo-1510626176961-4b57d4fbad03"
            )
        )

        // --- Setup RecyclerView Feed dengan PostAdapter dan callback edit ---
        adapter = PostAdapter(this, posts) { position ->
            // Callback edit post
            val post = posts[position]
            val intent = Intent(this, AddPostActivity::class.java)
            intent.putExtra("editPosition", position)
            intent.putExtra("username", post.username)
            intent.putExtra("caption", post.caption)
            intent.putExtra("imageUri", post.imageUrl)
            startActivityForResult(intent, EDIT_POST_REQUEST)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Tombol tambah post
        btnAdd.setOnClickListener {
            val intent = Intent(this, AddPostActivity::class.java)
            startActivityForResult(intent, ADD_POST_REQUEST)
        }
    }

    // Tangkap hasil dari AddPostActivity
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK && data != null) {
            val username = data.getStringExtra("username") ?: return
            val caption = data.getStringExtra("caption") ?: return
            val imageUri = data.getStringExtra("imageUri") ?: return

            when (requestCode) {
                ADD_POST_REQUEST -> {
                    // Tambah postingan baru di posisi atas feed
                    val newPost = Post(username, caption, imageUri)
                    posts.add(0, newPost)
                    adapter.notifyItemInserted(0)
                    recyclerView.scrollToPosition(0)
                }
                EDIT_POST_REQUEST -> {
                    val position = data.getIntExtra("editPosition", -1)
                    if (position != -1) {
                        posts[position] = Post(username, caption, imageUri)
                        adapter.notifyItemChanged(position)
                    }
                }
            }
        }
    }
}
