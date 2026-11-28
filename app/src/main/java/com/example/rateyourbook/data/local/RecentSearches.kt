package com.example.rateyourbook.data.local

import android.content.Context

class RecentSearches(context: Context) {
    private val prefs = context.getSharedPreferences("recent_searches", Context.MODE_PRIVATE)

    fun load(): List<String> =
        prefs.getString("items", "").orEmpty()
            .split("\n")
            .filter { it.isNotBlank() }

    fun save(items: List<String>) {
        prefs.edit().putString("items", items.joinToString("\n")).apply()
    }
}