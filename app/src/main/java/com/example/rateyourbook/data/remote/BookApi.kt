package com.example.rateyourbook.data.remote

import com.example.rateyourbook.data.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object BookApi {

    // 10.0.2.2 is the PC's localhost as seen from the Android emulator.
    // On a real phone, use your PC's LAN IP instead (e.g. http://192.168.1.10:8080)
    // and add that IP to res/xml/network_security_config.xml.
    const val BASE_URL = "http://10.0.2.2:8080"

    /** Fetches every book from the backend (GET /api/v1/books/all). */
    suspend fun getAllBooks(): List<Book> = withContext(Dispatchers.IO) {
        val connection = URL("$BASE_URL/api/v1/books/all").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/json")

            val code = connection.responseCode
            if (code !in 200..299) throw IOException("Server returned HTTP $code")

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val array = JSONArray(body)
            List(array.length()) { i -> array.getJSONObject(i).toBook() }
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONObject.toBook() = Book(
        id = getInt("id"),
        title = optStringOrNull("title") ?: "",
        author = optStringOrNull("author") ?: "",
        description = optStringOrNull("description") ?: "",
        imageUrl = optStringOrNull("imgLink"),
        avgRating = if (isNull("avgRating")) null else optDouble("avgRating")
    )

    private fun JSONObject.optStringOrNull(name: String): String? =
        if (isNull(name)) null else optString(name)
}
