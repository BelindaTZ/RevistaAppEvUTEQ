package com.example.revistaappevuteq

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest

class PubsActivity : AppCompatActivity() {

    private val pubsList = mutableListOf<Pubs>()
    private lateinit var adapter: PubsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pubs)

        val issueId = intent.getStringExtra("issue_id") ?: "78"
        val issueTitle = intent.getStringExtra("issue_title") ?: ""
        val volumeInfo = intent.getStringExtra("volume_info") ?: ""

        findViewById<TextView>(R.id.tvIssueTitle).text =
            if (volumeInfo.isNotEmpty()) volumeInfo else issueTitle
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val listView = findViewById<ListView>(R.id.lvPubs)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarPubs)

        adapter = PubsAdapter(this, pubsList) { url -> abrirArticulo(url) }
        listView.adapter = adapter

        cargarArticulos(progressBar, issueId)
    }

    private fun cargarArticulos(progressBar: ProgressBar, issueId: String) {
        progressBar.visibility = View.VISIBLE
        val url = "https://revistas.uteq.edu.ec/ws/pubs.php?i_id=$issueId"
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                progressBar.visibility = View.GONE
                pubsList.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)

                    // El campo real es "nombres", no "name"
                    val authorsArray = obj.optJSONArray("authors")
                    val authorNames = mutableListOf<String>()
                    if (authorsArray != null) {
                        for (j in 0 until authorsArray.length()) {
                            val author = authorsArray.getJSONObject(j)
                            val nombre = author.optString("nombres", "").trim()
                            if (nombre.isNotEmpty()) authorNames.add(nombre)
                        }
                    }

                    // Keywords
                    val kwArray = obj.optJSONArray("keywords")
                    val keywords = mutableListOf<String>()
                    if (kwArray != null) {
                        for (k in 0 until kwArray.length()) {
                            val kw = kwArray.getJSONObject(k).optString("keyword", "").trim()
                            if (kw.isNotEmpty()) keywords.add(kw)
                        }
                    }

                    // Prefer first galley viewer URL, fall back to doi
                    val galeysArray = obj.optJSONArray("galeys")
                    val galleryUrl = if (galeysArray != null && galeysArray.length() > 0) {
                        galeysArray.getJSONObject(0).optString("UrlViewGalley", "")
                    } else ""

                    pubsList.add(
                        Pubs(
                            publicationId = obj.optString("publication_id", ""),
                            title = obj.optString("title", ""),
                            doi = obj.optString("doi", ""),
                            galleryUrl = galleryUrl.ifEmpty { obj.optString("doi", "") },
                            abstractText = obj.optString("abstract", ""),
                            datePublished = obj.optString("date_published", ""),
                            section = obj.optString("section", ""),
                            authorsText = authorNames.joinToString(" · "),
                            keywordsText = keywords.joinToString(", ")
                        )
                    )
                }
                adapter.notifyDataSetChanged()
            },
            { error ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
        VolleySingleton.getRequestQueue(this).add(request)
    }

    private fun abrirArticulo(doi: String) {
        if (doi.isNotEmpty()) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(doi)))
            } catch (e: Exception) {
                Toast.makeText(this, "No se pudo abrir el artículo", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "URL no disponible", Toast.LENGTH_SHORT).show()
        }
    }
}
