package com.example.termp.utils

import com.google.firebase.Firebase
import com.google.firebase.database.database

class NoticeRef {
    companion object {
        val database = Firebase.database

        val noticeRef = database.getReference("notice")
    }
}