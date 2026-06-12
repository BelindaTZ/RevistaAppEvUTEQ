package com.example.revistaappevuteq

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest

class MainActivity : AppCompatActivity() {

    private val journalsList = mutableListOf<Journals>()
    private lateinit var adapter: JournalsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val listView = findViewById<ListView>(R.id.lvJournals)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        adapter = JournalsAdapter(this, journalsList)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val journal = journalsList[position]
            startActivity(
                Intent(this, IssuesActivity::class.java).apply {
                    putExtra("journal_id", journal.journalId)
                    putExtra("journal_name", journal.name)
                }
            )
        }

        cargarRevistas(progressBar)
    }

    private fun cargarRevistas(progressBar: ProgressBar) {
        progressBar.visibility = View.VISIBLE
        val url = "https://revistas.uteq.edu.ec/ws/journals.php"
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                progressBar.visibility = View.GONE
                journalsList.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    journalsList.add(
                        Journals(
                            journalId = obj.optString("journal_id", ""),
                            portada = obj.optString("portada", ""),
                            abbreviation = obj.optString("abbreviation", ""),
                            description = obj.optString("description", ""),
                            name = obj.optString("name", "")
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
}
