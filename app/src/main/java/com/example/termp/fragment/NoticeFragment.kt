package com.example.termp.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.core.view.isVisible
import androidx.navigation.findNavController
import androidx.databinding.DataBindingUtil
import com.example.termp.R
import com.example.termp.WebViewActivity
import com.example.termp.board.BoardModel
import com.example.termp.board.NoticeListAdapter
import com.example.termp.board.NoticeWriteActivity
import com.example.termp.databinding.FragmentNoticeBinding
import com.example.termp.utils.NoticeRef
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup

class NoticeFragment : Fragment() {
    private lateinit var auth: FirebaseAuth
    private lateinit var binding: FragmentNoticeBinding
    private lateinit var progressBar: ProgressBar
    private val TAG = NoticeFragment::class.java.simpleName
    private val boardDataList = mutableListOf<BoardModel>()
    private val boardKeyList = mutableListOf<String>()
    private val boardUrlList = mutableListOf<String>()
    private lateinit var boardAdapter: NoticeListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_notice, container, false)
        progressBar = binding.progressBar
        progressBar.isVisible = true

        boardAdapter = NoticeListAdapter(boardDataList)
        binding.boardListView.adapter = boardAdapter

        auth = Firebase.auth

        binding.boardListView.setOnItemClickListener { parent, view, position, id ->
            val intent = Intent(context, WebViewActivity::class.java)
            intent.putExtra("url", boardUrlList[position])
            startActivity(intent)
        }

        binding.writeBtn.setOnClickListener {
            val intent = Intent(context, NoticeWriteActivity::class.java)
            startActivity(intent)
        }
        binding.boardTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_noticeFragment_to_boardFragment)
        }

        binding.homeTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_noticeFragment_to_homeFragment)
        }
        binding.userTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_noticeFragment_to_mypageFragment)
        }
        if (auth.currentUser?.uid.toString() == "77ORQjUuaUgGqiSKwr1WkQzapiI3") {
            binding.writeBtn.isVisible = true
        }

        getData()
        return binding.root
    }

    private fun getData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val (titles, urls) = fetchTitlesFromWebsite()
                Log.d(TAG, "Fetched Titles: $titles")
                Log.d(TAG, "Fetched URLs: $urls")

                withContext(Dispatchers.Main) {
                    titles.forEachIndexed { index, title ->
                        val boardModel = BoardModel(title = title)
                        boardDataList.add(boardModel)
                        boardUrlList.add(urls[index])
                    }
                    boardAdapter.notifyDataSetChanged()
                    progressBar.isVisible = false
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching data: ", e)
                withContext(Dispatchers.Main) {
                    progressBar.isVisible = false
                }
            }
        }
    }

    private suspend fun fetchTitlesFromWebsite(): Pair<List<String>, List<String>> = withContext(Dispatchers.IO) {
        val url = "https://cse.pusan.ac.kr/cse/14651/subview.do"
        val document = Jsoup.connect(url)
            .timeout(10 * 1000)  // 10초 타임아웃 설정
            .get()
        val elements = document.select("a > strong").drop(11)  // 필요없는 요소 제거

        val titles = elements.map { it.text() }
        val urls = elements.map { it.parent().attr("href") }

        return@withContext Pair(titles, urls)
    }
}
