package com.example.termp.board

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.drawerlayout.widget.DrawerLayout
import com.bumptech.glide.Glide
import com.example.termp.R
import com.example.termp.comment.CommentListAdapter
import com.example.termp.comment.CommentModel
import com.example.termp.utils.FBAuth
import com.example.termp.utils.FBRef
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class BoardInsideActivity : AppCompatActivity() {
    private val TAG = BoardInsideActivity::class.java.simpleName
    private lateinit var key : String
    private lateinit var drawerLayout: DrawerLayout
    lateinit var title : String
    lateinit var content : String
    lateinit var time : String
    lateinit var commentArea : EditText
    lateinit var navigationView : NavigationView
    private val commentDataList = mutableListOf<CommentModel>()
    private lateinit var commentAdapter : CommentListAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_board_inside)

        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById<NavigationView>(R.id.navigation_view)
        val boardset = findViewById<ImageView>(R.id.boardset)
        boardset.setOnClickListener {
            drawerLayout.openDrawer(navigationView)
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_edit -> {  // 게시글 수정
                    val intent = Intent(this, BoardEditActivity::class.java)
                    intent.putExtra("title", findViewById<TextView>(R.id.titleArea).text)
                    intent.putExtra("content", findViewById<TextView>(R.id.contentArea).text)
                    intent.putExtra("time", time)
                    intent.putExtra("key", key)
                    startActivityForResult(intent, 100)
                    true
                }
                R.id.nav_delete -> {    // 게시글 삭제
                    FBRef.boardRef.child(key).removeValue()
                    Toast.makeText(this, "게시글이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                    finish()
                    true
                }
                else -> false
            }
        }

        title = intent.getStringExtra("title").toString()
        content = intent.getStringExtra("content").toString()
        time = intent.getStringExtra("time").toString()

        findViewById<TextView>(R.id.titleArea).text = title
        findViewById<TextView>(R.id.contentArea).text = content
        findViewById<TextView>(R.id.timeArea).text = time

        key = intent.getStringExtra("key").toString()
        getImageData(key)

        val commentBtn = findViewById<ImageView>(R.id.commentBtn)
        commentBtn.setOnClickListener {
            insertComment(key)
        }

        commentAdapter = CommentListAdapter(commentDataList)
        findViewById<ListView>(R.id.commentListView).adapter = commentAdapter

        getCommentData(key)

        var database = FirebaseDatabase.getInstance().reference.child("board").child(key).child("uid")

        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                val uid = dataSnapshot.getValue(String::class.java)
                Log.d(TAG, "UID: $uid")
                if(FBAuth.getUid().equals(uid) || FBAuth.getUid().equals("77ORQjUuaUgGqiSKwr1WkQzapiI3")) {
                    boardset.isVisible = true
                }
            }
            override fun onCancelled(databaseError: DatabaseError) {
                Log.w(TAG, "loadUid:onCancelled", databaseError.toException())
            }
        })
    }

    fun getCommentData(key:String) {
        val postListener = object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                commentDataList.clear()

                for (dataModel in dataSnapshot.children) {
                    val item = dataModel.getValue(CommentModel::class.java)
                    commentDataList.add(item!!)
                }
                commentAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(databaseError : DatabaseError) {
                Log.w(TAG, "loadPost:onCancelled", databaseError.toException())
            }
        }
        FBRef.commentRef.child(key).addValueEventListener(postListener)
    }

    fun insertComment(key: String) {
        commentArea = findViewById(R.id.commentArea)

        // 댓글을 Firebase에 저장
        FBRef.commentRef
            .child(key)
            .push()
            .setValue(CommentModel(commentArea.text.toString(), FBAuth.getTime()))

        Toast.makeText(this, "댓글이 작성되었습니다", Toast.LENGTH_SHORT).show()
        commentArea.setText("")

        // 키보드 숨기기
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(commentArea.windowToken, 0)

        // EditText 포커스 해제
        commentArea.clearFocus()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(resultCode == Activity.RESULT_OK && requestCode == 100) {
            findViewById<TextView>(R.id.titleArea).text = data!!.getStringExtra("title").toString()
            findViewById<TextView>(R.id.contentArea).text = data!!.getStringExtra("content").toString()
            getImageData(key)
            drawerLayout.closeDrawer(navigationView)
        }
    }

    private fun getImageData(key: String) {
        // Reference to an image file in Cloud Storage
        val storageReference = Firebase.storage.reference.child(key + ".png")

        val imageView = findViewById<ImageView>(R.id.getImageArea)

        storageReference.downloadUrl.addOnCompleteListener(OnCompleteListener { task ->
            if (task.isSuccessful) {
                Glide.with(this)
                    .load(task.result)
                    .into(imageView)
            } else {
                findViewById<ImageView>(R.id.getImageArea).isVisible = false
            }
        })
    }


}
