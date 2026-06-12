package com.example.revistaappevuteq

data class Issues(
    val issueId: String,
    val volume: String,
    val number: String,
    val year: String,
    val datePublished: String,
    val title: String,
    val doi: String,
    val cover: String
)