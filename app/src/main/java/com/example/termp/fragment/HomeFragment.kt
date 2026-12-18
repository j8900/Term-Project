package com.example.termp.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.navigation.findNavController
import com.example.termp.R
import com.example.termp.auth.IntroActivity
import com.example.termp.board.BoardListAdapter
import com.example.termp.board.BoardModel
import com.example.termp.board.BoardWriteActivity
import com.example.termp.board.MainListAdapter
import com.example.termp.databinding.FragmentHomeBinding
import com.example.termp.utils.FBRef
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class HomeFragment : Fragment() {
    private lateinit var auth: FirebaseAuth
    private lateinit var binding: FragmentHomeBinding
    private val boardDataList = mutableListOf<BoardModel>()
    private val boardKeyList = mutableListOf<String>()
    private lateinit var boardAdapter : MainListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_home, container, false)
        binding.boardTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_homeFragment_to_boardFragment)
        }
        binding.userTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_homeFragment_to_mypageFragment)
        }

        binding.moreboard.setOnClickListener {
            it.findNavController().navigate(R.id.action_homeFragment_to_boardFragment)
        }
        binding.noticeTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_homeFragment_to_noticeFragment)
        }

        binding.logout.setOnClickListener {
            auth.signOut()
            Toast.makeText(context, "로그아웃 되었습니다", Toast.LENGTH_LONG).show()
            val intent= Intent(context, IntroActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        binding.boardwrite.setOnClickListener {
            val intent = Intent(context, BoardWriteActivity::class.java)
            startActivity(intent)
        }

        boardAdapter = MainListAdapter(boardDataList)
        binding.boardListView.adapter = boardAdapter

        getData()
        return binding.root
    }

    private fun getData() {
        val postListener = object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                boardDataList.clear()

                for (dataModel in dataSnapshot.children) {
                    val item = dataModel.getValue(BoardModel::class.java)
                    boardDataList.add(item!!)
                    boardKeyList.add(dataModel.key.toString())
                }

                boardKeyList.reverse()
                boardDataList.reverse()
                boardAdapter.notifyDataSetChanged()

            }

            override fun onCancelled(databaseError : DatabaseError) {
            }
        }
        FBRef.boardRef.limitToLast(3).addValueEventListener(postListener)
    }
}