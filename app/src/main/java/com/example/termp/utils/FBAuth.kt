package com.example.termp.utils

import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FBAuth {
    companion object {
        private lateinit var auth:FirebaseAuth

        fun getUid() : String {
            auth = FirebaseAuth.getInstance()
            return auth.currentUser?.uid.toString()
        }

        fun getTime() : String {
            val time = Calendar.getInstance().time
            val format = SimpleDateFormat("yyyy.MM.dd HH:mm:ss", Locale.KOREA).format(time)
            return format
        }
    }
}