package com.example.termp.utils

import com.google.firebase.Firebase
import com.google.firebase.database.database

class FBRef {
    companion object {
        val database = Firebase.database

        val boardRef = database.getReference("board")
        val commentRef = database.getReference("comment")
    }
}