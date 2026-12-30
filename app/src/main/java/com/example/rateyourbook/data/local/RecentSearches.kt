
package com.example.rateyourbook.data.local

import android.content.Context

class RecentSearches(
    context: Context,
    private val username: String
) {
    private val prefs = context.getSharedPreferences(
        "recent_searches",
        Context.MODE_PRIVATE
    )

    private val key = "items_${username.lowercase()}"

    fun load(): List<String> =
        prefs.getString(key, "")
            .orEmpty()
            .split("\n")
            .filter { it.isNotBlank() }

    fun save(items: List<String>) {
        prefs.edit()
            .putString(key, items.joinToString("\n"))
            .apply()
    }
}
