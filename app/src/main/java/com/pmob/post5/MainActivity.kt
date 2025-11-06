package com.pmob.post5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.floatingactionbutton.FloatingActionButton

data class User(val username: String, var profileImageResId: Int = 0, var profileImageUri: Uri? = null)

class MainActivity : AppCompatActivity() {

    private val PICK_IMAGE_REQUEST = 1
    private lateinit var imageViewPost: ImageView
    private var selectedImageUri: Uri? = null

    private val users = mutableListOf(
        User("Harits", profileImageResId = R.drawable.jeffrey),
        User("Xi Jinping", profileImageResId = R.drawable.xi)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupStoryItems()

        val postView1 = findViewById<CardView>(R.id.post_card_1)
        val optionsMenuButton1 = findViewById<ImageButton>(R.id.post_options_menu)
        setupPopupMenu(optionsMenuButton1, postView1)

        val postView2 = findViewById<CardView>(R.id.post_card_2)
        val optionsMenuButton2 = findViewById<ImageButton>(R.id.post_options_menu_2)
        setupPopupMenu(optionsMenuButton2, postView2)

        val fabAddPost = findViewById<FloatingActionButton>(R.id.fab_add_post)
        fabAddPost.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun setupStoryItems() {
        val storiesContainer = findViewById<LinearLayout>(R.id.stories_container)

        for (i in 0 until minOf(users.size, 2)) {
            val user = users[i]
            val storyView = if (i == 0) findViewById<LinearLayout>(R.id.story_1) else findViewById<LinearLayout>(R.id.story_2)
            storyView.findViewById<TextView>(if (i == 0) R.id.story_username_1 else R.id.story_username_2).text = user.username
            val storyImageView = storyView.findViewById<ImageView>(if (i == 0) R.id.story_profile_image_1 else R.id.story_profile_image_2)
            if (user.profileImageUri != null) {
                storyImageView.setImageURI(user.profileImageUri)
            } else if (user.profileImageResId != 0) {
                storyImageView.setImageResource(user.profileImageResId)
            }
        }
    }

    private fun setupPopupMenu(optionsMenuButton: ImageButton, postView: View) {
        optionsMenuButton.setOnClickListener { view ->
            val popupMenu = PopupMenu(this, view)
            popupMenu.menuInflater.inflate(R.menu.post_options_menu, popupMenu.menu)
            popupMenu.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        showEditPostDialog(postView)
                        true
                    }
                    R.id.action_delete -> {
                        (postView.parent as ViewGroup).removeView(postView)
                        Toast.makeText(this, "Post deleted", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
            popupMenu.show()
        }
    }

    private fun showAddPostDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.add_post_dialog, null)
        val dialogBuilder = AlertDialog.Builder(this)
            .setView(dialogView)

        val alertDialog = dialogBuilder.create()

        val buttonAddImage = dialogView.findViewById<Button>(R.id.button_add_image)
        imageViewPost = dialogView.findViewById(R.id.image_view_post)
        selectedImageUri = null

        buttonAddImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        val buttonSave = dialogView.findViewById<Button>(R.id.button_save)
        buttonSave.setOnClickListener {
            val username = dialogView.findViewById<EditText>(R.id.edit_text_username).text.toString()
            val caption = dialogView.findViewById<EditText>(R.id.edit_text_caption).text.toString()

            if (username.isNotEmpty() && caption.isNotEmpty() && selectedImageUri != null) {
                var user = users.find { it.username == username }
                if (user == null) {
                    user = User(username = username, profileImageUri = selectedImageUri)
                    users.add(user)
                    addStoryItem(user!!)
                }
                addPostToView(user!!, caption, selectedImageUri!!)
                Toast.makeText(this, "Post by $username saved", Toast.LENGTH_SHORT).show()
                alertDialog.dismiss()
            } else {
                Toast.makeText(this, "Please fill all fields and add an image", Toast.LENGTH_SHORT).show()
            }
        }

        alertDialog.show()
    }

    private fun showEditPostDialog(postView: View) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.edit_post_dialog, null)
        val dialogBuilder = AlertDialog.Builder(this).setView(dialogView)
        val alertDialog = dialogBuilder.create()

        val editTextUsername = dialogView.findViewById<EditText>(R.id.edit_text_username)
        val editTextCaption = dialogView.findViewById<EditText>(R.id.edit_text_caption)
        val buttonAddImage = dialogView.findViewById<Button>(R.id.button_add_image)
        imageViewPost = dialogView.findViewById(R.id.image_view_post)
        selectedImageUri = null

        val usernameTextView = postView.findViewById<TextView>(R.id.post_username) ?: postView.findViewById(R.id.new_post_username)
        val captionTextView = postView.findViewById<TextView>(R.id.caption) ?: postView.findViewById(R.id.new_post_caption)
        val postImageView = postView.findViewById<ImageView>(R.id.post_image) ?: postView.findViewById(R.id.new_post_image)

        editTextUsername.setText(usernameTextView?.text)
        editTextCaption.setText(captionTextView?.text)
        if (postImageView?.drawable != null) {
            imageViewPost.setImageDrawable(postImageView.drawable)
            imageViewPost.visibility = View.VISIBLE
        }

        buttonAddImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        val buttonSave = dialogView.findViewById<Button>(R.id.button_save)
        buttonSave.setOnClickListener {
            val newUsername = editTextUsername.text.toString()
            val newCaption = editTextCaption.text.toString()

            if (newUsername.isNotEmpty() && newCaption.isNotEmpty()) {
                usernameTextView?.text = newUsername
                captionTextView?.text = newCaption
                if (selectedImageUri != null) {
                    postImageView?.setImageURI(selectedImageUri)
                }
                Toast.makeText(this, "Post updated", Toast.LENGTH_SHORT).show()
                alertDialog.dismiss()
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        alertDialog.show()
    }

    private fun addPostToView(user: User, caption: String, imageUri: Uri) {
        val postsContainer = findViewById<LinearLayout>(R.id.posts_container)
        val postView = LayoutInflater.from(this).inflate(R.layout.new_post_item, postsContainer, false)

        postView.findViewById<TextView>(R.id.new_post_username).text = user.username
        postView.findViewById<TextView>(R.id.new_post_caption).text = caption
        postView.findViewById<ImageView>(R.id.new_post_image).setImageURI(imageUri)
        val profileImageView = postView.findViewById<ImageView>(R.id.new_post_profile_image)
        if (user.profileImageUri != null) {
            profileImageView.setImageURI(user.profileImageUri)
        } else {
            profileImageView.setImageResource(user.profileImageResId)
        }

        val optionsMenuButton = postView.findViewById<ImageButton>(R.id.post_options_menu)
        setupPopupMenu(optionsMenuButton, postView)

        postsContainer.addView(postView, 2) // Add new posts after the stories and divider
    }

    private fun addStoryItem(user: User) {
        val storiesContainer = findViewById<LinearLayout>(R.id.stories_container)
        val storyView = LayoutInflater.from(this).inflate(R.layout.new_story_item, storiesContainer, false)

        storyView.findViewById<TextView>(R.id.new_story_username).text = user.username
        val profileImageView = storyView.findViewById<ImageView>(R.id.new_story_profile_image)
        if (user.profileImageUri != null) {
            profileImageView.setImageURI(user.profileImageUri)
        } else {
            profileImageView.setImageResource(user.profileImageResId)
        }

        storiesContainer.addView(storyView)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data?.data != null) {
            selectedImageUri = data.data
            imageViewPost.setImageURI(selectedImageUri)
            imageViewPost.visibility = View.VISIBLE
        }
    }
}