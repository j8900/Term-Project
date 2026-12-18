package com.example.termp.board

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.example.termp.R
import com.example.termp.utils.FBAuth
import com.example.termp.utils.FBRef
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import java.io.ByteArrayOutputStream

class BoardWriteActivity : AppCompatActivity() {
    private val TAG = BoardWriteActivity::class.java.simpleName
    var flag : Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_board_write)

        val writeBtn = findViewById<Button>(R.id.writeBtn)
        writeBtn.setOnClickListener {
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
                    .child(key)
                    .setValue(BoardModel(title, content, uid, time))

                Toast.makeText(this, "게시글이 등록되었습니다", Toast.LENGTH_SHORT).show()
                if(flag == 1) { // 이미지가 존재할때만 Storage에 업로드
                    imageUpload(key)
                }
                finish()
            }
        }

        val imageBtn = findViewById<ImageView>(R.id.imageBtn)
        imageBtn.setOnClickListener {
            val gallery = Intent(Intent.ACTION_GET_CONTENT, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(gallery, 100)
        }
    }

    private fun imageUpload(key: String) {
        val storage = Firebase.storage
        val storageRef = storage.reference
        val mountainsRef = storageRef.child(key+".png")
        val imageView = findViewById<ImageView>(R.id.imageBtn)
        imageView.isDrawingCacheEnabled = true
        imageView.buildDrawingCache()
        val bitmap = (imageView.drawable as BitmapDrawable).bitmap
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        var uploadTask = mountainsRef.putBytes(data)
        uploadTask.addOnFailureListener {
            // Handle unsuccessful uploads
        }.addOnSuccessListener { taskSnapshot ->
            // taskSnapshot.metadata contains file metadata such as size, content-type, etc.
            // ...
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == 100) {
            findViewById<ImageView>(R.id.imageBtn).setImageURI(data?.data)
            flag = 1
        }
    }
}