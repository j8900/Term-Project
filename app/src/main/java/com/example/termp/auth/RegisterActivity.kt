package com.example.termp.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.termp.R
import com.example.termp.utils.FBAuth
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore


class RegisterActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        auth = Firebase.auth

        val db = openOrCreateDatabase("user3", Context.MODE_PRIVATE, null)
        db.execSQL("create table if not exists USER_INFO ("+
                "_id integer primary key autoincrement,"+
                "uid not null, "+
                "email not null,"+
                "name not null)")

        val idcheckBtn = findViewById<Button>(R.id.idCheck)
        idcheckBtn.setOnClickListener {
            val input_email = findViewById<EditText>(R.id.id).text.toString()
            if(input_email.isEmpty()) {   // 아이디 미입력 경우
                Toast.makeText(this, "아이디(이메일)을 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else {
                val db = openOrCreateDatabase("user3", Context.MODE_PRIVATE, null)
                val cursor =
                    db.rawQuery("select * from USER_INFO where email=?", arrayOf(input_email))
                if (cursor.moveToFirst()) {
                    Toast.makeText(this, "이미 가입된 이메일입니다", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "사용 가능한 이메일입니다", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val nickcheckBtn = findViewById<Button>(R.id.nicknameCheck)
        nickcheckBtn.setOnClickListener {
            val input_nickname = findViewById<EditText>(R.id.nickname).text.toString()
            if(input_nickname.isEmpty()) {   // 아이디 미입력 경우
                Toast.makeText(this, "닉네임을 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else {
                val db = openOrCreateDatabase("user3", Context.MODE_PRIVATE, null)
                val cursor =
                    db.rawQuery("select * from USER_INFO where name=?", arrayOf(input_nickname))
                if (cursor.moveToFirst()) {
                    Toast.makeText(this, "이미 존재하는 닉네임입니다", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "사용 가능한 닉네임입니다", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val registerBtn = findViewById<Button>(R.id.registerBtn)
        registerBtn.setOnClickListener {
            val email = findViewById<EditText>(R.id.id).text.toString()
            val password = findViewById<EditText>(R.id.password).text.toString()
            val re_password = findViewById<EditText>(R.id.re_password).text.toString()
            val nickname = findViewById<EditText>(R.id.nickname).text.toString()

            if(email.isEmpty()) {   // 아이디 미입력 경우
                Toast.makeText(this, "아이디(이메일)을 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else if(password.isEmpty()) {   // 비밀번호 미입력 경우
                Toast.makeText(this, "비밀번호를 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else  if(password.length < 6) { // 비밀번호 길이가 6자리 미만인 경우(firebase 상에서 회원가입 불가능)
                Toast.makeText(this, "비밀번호는 6자리 이상이어야 합니다", Toast.LENGTH_SHORT).show()
            }
            else if(re_password.isEmpty()) {    // 확인 비밀번호 미입력 경우
                Toast.makeText(this, "확인 비밀번호를 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else if(nickname.isEmpty()) {
                Toast.makeText(this, "닉네임을 입력해주세요", Toast.LENGTH_SHORT).show()
            }
            else if (!password.equals(re_password)) {   // 비밀번호 일치하지 않는 경우
                Toast.makeText(this, "비밀번호를 확인해주세요", Toast.LENGTH_SHORT).show()
            }
            else {  // 입력 조건 모두 만족하는 경우 → 데이터베이스에 저장
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {       // 회원가입 성공
                            Toast.makeText(this, "회원가입에 성공하였습니다.", Toast.LENGTH_SHORT).show()

                            val statement = db.compileStatement("INSERT INTO USER_INFO (uid, email, name) VALUES (?, ?, ?)")
                            statement.bindString(1, auth.currentUser?.uid.toString())
                            statement.bindString(2, email)
                            statement.bindString(3, nickname)
                            statement.executeInsert()

                            val intent = Intent(this, LoginActivity::class.java)
                            startActivity(intent)
                        } else {    // 회원가입 실패
                            Toast.makeText(this, "회원가입에 실패하였습니다.", Toast.LENGTH_SHORT).show()
                        }
                    }
            }
        }
    }
}