package com.example.termp.board

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.LinearLayout
import android.widget.TextView
import com.example.termp.R
import com.example.termp.utils.FBAuth

class MainListAdapter(val boardList : MutableList<BoardModel>) : BaseAdapter() {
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
        converView = LayoutInflater.from(parent?.context).inflate(R.layout.main_list_item, parent, false)

        val title = converView?.findViewById<TextView>(R.id.titleArea)
        title!!.text = boardList[position].title



        return converView!!
    }
}