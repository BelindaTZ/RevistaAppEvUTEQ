package com.example.revistaappevuteq

import android.content.Context
import android.os.Build
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView

class PubsAdapter(
    context: Context,
    private val pubs: List<Pubs>,
    private val onUrlClick: (String) -> Unit
) : ArrayAdapter<Pubs>(context, 0, pubs) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_pub, parent, false)
        val pub = getItem(position)!!

        view.findViewById<TextView>(R.id.tvSection).text = pub.section

        view.findViewById<TextView>(R.id.tvPubTitle).text = pub.title

        val tvAuthorsLabel = view.findViewById<TextView>(R.id.tvAuthorsLabel)
        val tvAuthors = view.findViewById<TextView>(R.id.tvAuthors)
        if (pub.authorsText.isNotEmpty()) {
            tvAuthors.text = pub.authorsText
            tvAuthors.visibility = View.VISIBLE
            tvAuthorsLabel.visibility = View.VISIBLE
        } else {
            tvAuthors.visibility = View.GONE
            tvAuthorsLabel.visibility = View.GONE
        }

        val tvAbstractLabel = view.findViewById<TextView>(R.id.tvAbstractLabel)
        val tvAbstract = view.findViewById<TextView>(R.id.tvAbstract)
        if (pub.abstractText.isNotEmpty()) {
            tvAbstract.text = stripHtml(pub.abstractText)
            tvAbstract.visibility = View.VISIBLE
            tvAbstractLabel.visibility = View.VISIBLE
        } else {
            tvAbstract.visibility = View.GONE
            tvAbstractLabel.visibility = View.GONE
        }

        val tvKeywords = view.findViewById<TextView>(R.id.tvKeywords)
        if (pub.keywordsText.isNotEmpty()) {
            tvKeywords.text = "Palabras clave: ${pub.keywordsText}"
            tvKeywords.visibility = View.VISIBLE
        } else {
            tvKeywords.visibility = View.GONE
        }

        view.findViewById<Button>(R.id.btnVerArticulo).setOnClickListener {
            onUrlClick(pub.galleryUrl)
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
