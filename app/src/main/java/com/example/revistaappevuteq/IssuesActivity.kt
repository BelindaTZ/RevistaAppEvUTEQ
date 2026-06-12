package com.example.revistaappevuteq

import android.content.Intent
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

class IssuesActivity : AppCompatActivity() {

    private val issuesList = mutableListOf<Issues>()
    private lateinit var adapter: IssuesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_issues)

        val journalId = intent.getStringExtra("journal_id") ?: "1"
        val journalName = intent.getStringExtra("journal_name") ?: ""

        findViewById<TextView>(R.id.tvJournalTitle).text = journalName
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val listView = findViewById<ListView>(R.id.lvIssues)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarIssues)

        adapter = IssuesAdapter(this, issuesList)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val issue = issuesList[position]
            startActivity(
                Intent(this, PubsActivity::class.java).apply {
                    putExtra("issue_id", issue.issueId)
                    putExtra("issue_title", issue.title)
                    putExtra("volume_info", "Vol. ${issue.volume} N° ${issue.number} · ${issue.year}")
                }
            )
        }

        cargarVolumenes(progressBar, journalId)
    }

    private fun cargarVolumenes(progressBar: ProgressBar, journalId: String) {
        progressBar.visibility = View.VISIBLE
        val url = "https://revistas.uteq.edu.ec/ws/issues.php?j_id=$journalId"
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                progressBar.visibility = View.GONE
                issuesList.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    issuesList.add(
                        Issues(
                            issueId = obj.optString("issue_id", ""),
                            volume = obj.optString("volume", ""),
                            number = obj.optString("number", ""),
                            year = obj.optString("year", ""),
                            datePublished = obj.optString("date_published", ""),
                            title = obj.optString("title", "").trim(),
                            doi = obj.optString("doi", ""),
                            cover = obj.optString("cover", "")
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
