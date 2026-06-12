package com.example.revistaappevuteq

data class Pubs(
    val publicationId: String,
    val title: String,
    val doi: String,
    val galleryUrl: String,
    val abstractText: String,
    val datePublished: String,
    val section: String,
    val authorsText: String,
    val keywordsText: String
)
