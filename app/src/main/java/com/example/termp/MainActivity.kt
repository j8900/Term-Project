package com.example.termp

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        auth = Firebase.auth

        val user = auth.currentUser
        val uid = user?.uid
        val welcome = findViewById<TextView>(R.id.welcome)

        val db = openOrCreateDatabase("user3", Context.MODE_PRIVATE, null)
        val cursor = db.rawQuery("select name from USER_INFO where uid=?", arrayOf<String>(uid.toString()))
        if(cursor.moveToFirst()) {
            val nickname = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            welcome.setText("[$nickname]님\n환영합니다.")
        }
        else {
            welcome.setText("[익명]님\n환영합니다.")
        }
    }
}