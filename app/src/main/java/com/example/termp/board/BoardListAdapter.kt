package com.example.termp.board

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.database.sqlite.SQLiteDatabase.openOrCreateDatabase
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.LinearLayout
import android.widget.TextView
import com.example.termp.R
import com.example.termp.utils.FBAuth

class BoardListAdapter(val boardList : MutableList<BoardModel>) : BaseAdapter() {
    override fun getCount(): Int {
        return boardList.size
    }

    override fun getItem(position: Int): Any {
        return boardList[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        var converView = convertView
        converView = LayoutInflater.from(parent?.context).inflate(R.layout.board_list_item, parent, false)

        val title = converView?.findViewById<TextView>(R.id.titleArea)
        title!!.text = boardList[position].title

        val content = converView?.findViewById<TextView>(R.id.contentArea)
        content!!.text = boardList[position].content

        val time = converView?.findViewById<TextView>(R.id.timeArea)
        time!!.text = boardList[position].time

        val itemView = converView?.findViewById<LinearLayout>(R.id.itemView)
        if(boardList[position].uid.equals(FBAuth.getUid())) {
            itemView?.setBackgroundColor(Color.parseColor("#87CEEB"))
        }

        return converView!!
    }
}