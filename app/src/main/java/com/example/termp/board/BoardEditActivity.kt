package com.example.termp.board

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.example.termp.R
import com.example.termp.utils.FBAuth
import com.example.termp.utils.FBRef
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.Firebase
import com.google.firebase.storage.storage

class BoardEditActivity : AppCompatActivity() {
    lateinit var get_title : String
    lateinit var get_content : String
    lateinit var get_time : String
    lateinit var get_key : String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_board_edit)

        get_title = intent.getStringExtra("title").toString()
        get_content = intent.getStringExtra("content").toString()
        get_key = intent.getStringExtra("key").toString()
        get_time = intent.getStringExtra("time").toString()

        // 받아온 intent 정보로 내용 세팅
        findViewById<TextView>(R.id.title).text = get_title
        findViewById<TextView>(R.id.content).text = get_content
        getImageData(get_key)

        val editBtn = findViewById<Button>(R.id.editBtn)
        editBtn.setOnClickListener {
            val title = findViewById<EditText>(R.id.title).text.toString()
            val content = findViewById<EditText>(R.id.content).text.toString()
            val uid = FBAuth.getUid()
            val time = FBAuth.getTime()

            if(title.isEmpty()) {
                Toast.makeText(this, "제목을 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else if (content.isEmpty()) {
                Toast.makeText(this, "내용을 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else {
                val key = FBRef.boardRef.push().key.toString()

                FBRef.boardRef
                    .child(get_key)
                    .setValue(BoardModel(title, content, uid, time))

                Toast.makeText(this, "게시글이 수정되었습니다", Toast.LENGTH_SHORT).show()
                val intent = intent
                intent.putExtra("title", title)
                intent.putExtra("content", content)
                setResult(RESULT_OK, intent)
                finish()
            }
        }
    }

    private fun getImageData(key: String) {
        // Reference to an image file in Cloud Storage
        val storageReference = Firebase.storage.reference.child(key + ".png")

        val imageView = findViewById<ImageView>(R.id.imageBtn)

        storageReference.downloadUrl.addOnCompleteListener(OnCompleteListener { task ->
            if (task.isSuccessful) {
                Glide.with(this)
                    .load(task.result)
                    .into(imageView)
            } else {
                // Handle error
            }
        })
    }
}