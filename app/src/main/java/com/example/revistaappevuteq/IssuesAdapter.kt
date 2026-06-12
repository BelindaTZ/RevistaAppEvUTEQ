package com.example.revistaappevuteq

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.android.volley.toolbox.NetworkImageView

class IssuesAdapter(context: Context, private val issues: List<Issues>) :
    ArrayAdapter<Issues>(context, 0, issues) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_issue, parent, false)
        val issue = getItem(position)!!

        view.findViewById<TextView>(R.id.tvVolumeNumber).text =
            "Vol. ${issue.volume}  ·  N° ${issue.number}  ·  ${issue.year}"
        view.findViewById<TextView>(R.id.tvIssueTitle).text = issue.title

        val tvDoi = view.findViewById<TextView>(R.id.tvIssueDoi)
        if (issue.doi.isNotEmpty()) {
            tvDoi.text = issue.doi
            tvDoi.visibility = View.VISIBLE
        } else {
            tvDoi.visibility = View.GONE
        }

        val imgCover = view.findViewById<NetworkImageView>(R.id.imgCover)
        if (issue.cover.isNotEmpty()) {
            imgCover.visibility = View.VISIBLE
            imgCover.setImageUrl(
                issue.cover,
                VolleySingleton.getImageLoader(context)
            )
            imgCover.setDefaultImageResId(android.R.drawable.ic_menu_gallery)
            imgCover.setErrorImageResId(android.R.drawable.ic_dialog_alert)
        } else {
            imgCover.visibility = View.INVISIBLE
        }

        return view
    }
}
