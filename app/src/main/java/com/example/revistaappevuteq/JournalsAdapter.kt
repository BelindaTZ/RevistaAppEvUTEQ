package com.example.revistaappevuteq

import android.content.Context
import android.os.Build
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.android.volley.toolbox.NetworkImageView

class JournalsAdapter(context: Context, private val journals: List<Journals>) :
    ArrayAdapter<Journals>(context, 0, journals) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_journal, parent, false)
        val journal = getItem(position)!!

        view.findViewById<TextView>(R.id.tvJournalName).text = journal.name
        view.findViewById<TextView>(R.id.tvAbbreviation).text =
            journal.abbreviation.uppercase()

        val tvDescriptionLabel = view.findViewById<TextView>(R.id.tvDescriptionLabel)
        val tvDescription = view.findViewById<TextView>(R.id.tvDescription)
        if (journal.description.isNotEmpty()) {
            tvDescription.text = stripHtml(journal.description)
            tvDescription.visibility = View.VISIBLE
            tvDescriptionLabel.visibility = View.VISIBLE
        } else {
            tvDescription.visibility = View.GONE
            tvDescriptionLabel.visibility = View.GONE
        }

        val imgJournal = view.findViewById<NetworkImageView>(R.id.imgJournal)
        if (journal.portada.isNotEmpty()) {
            imgJournal.visibility = View.VISIBLE
            imgJournal.setImageUrl(
                journal.portada,
                VolleySingleton.getImageLoader(context)
            )
            imgJournal.setDefaultImageResId(android.R.drawable.ic_menu_gallery)
            imgJournal.setErrorImageResId(android.R.drawable.ic_dialog_alert)
        } else {
            imgJournal.visibility = View.GONE
        }

        return view
    }

    private fun stripHtml(html: String): CharSequence =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
            Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT)
        else
            @Suppress("DEPRECATION")
            Html.fromHtml(html)
}
