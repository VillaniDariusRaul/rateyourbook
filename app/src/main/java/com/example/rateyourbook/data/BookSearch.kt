package com.example.rateyourbook.data

fun Book.matches(query: String): Boolean {
    val words = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return true

    val text = "$title $author"
    return words.all { word -> text.contains(word, ignoreCase = true) }
}