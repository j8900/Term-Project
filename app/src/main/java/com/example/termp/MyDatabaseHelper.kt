package com.example.termp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MyDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    private lateinit var auth: FirebaseAuth

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "user3"
        private const val TABLE_NAME = "USER_INFO"
        private const val COLUMN_NICKNAME = "name"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = "CREATE TABLE IF NOT EXISTS $TABLE_NAME (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "uid TEXT NOT NULL," +
                "email TEXT NOT NULL," +
                "$COLUMN_NICKNAME TEXT NOT NULL)"
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun checkNicknameExists(nickname: String): Boolean {
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_NAME WHERE $COLUMN_NICKNAME=?", arrayOf(nickname))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun currentNickname() : Boolean {
        val db = readableDatabase
        auth = Firebase.auth
        val user = auth.currentUser
        val uid = user?.uid
        val cursor = db.rawQuery("select name from USER_INFO where uid=?", arrayOf<String>(uid.toString()))
        if (cursor.moveToFirst())
            return true
        else
            return false
    }


    fun updateNickname(input_nick: String) {
        val db = writableDatabase
        auth = Firebase.auth
        val user = auth.currentUser
        val uid = user?.uid

        val values = ContentValues().apply {
            put(COLUMN_NICKNAME, input_nick)
        }

        val selection = "uid = ?"
        val selectionArgs = arrayOf(uid.toString())

        db.update(TABLE_NAME, values, selection, selectionArgs)
    }
}
