package com.example.rateyourbook.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rateyourbook.data.Book
import com.example.rateyourbook.data.matches
import com.example.rateyourbook.ui.components.AppTopBar
import com.example.rateyourbook.ui.home.BookItem
import com.example.rateyourbook.ui.theme.BackgroundPink
import com.example.rateyourbook.ui.theme.TextDark
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun SearchScreen(
    books: List<Book>,
    recentSearches: List<String>,
    onBookClick: (Int) -> Unit,
    onSearchSubmitted: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecents: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var submittedQuery by rememberSaveable { mutableStateOf("") }

    val results = remember(submittedQuery, books) {
        books.filter { it.matches(submittedQuery) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {
        AppTopBar(
            query = query,
            onQueryChange = {
                query = it
                if (it.isBlank()) submittedQuery = ""
            },
            showNotifications = false,
            onSearch = {
                if (query.isNotBlank()) {
                    submittedQuery = query
                    onSearchSubmitted(query)
                }
            }
        )

        if (submittedQuery.isBlank()) {
            RecentList(
                items = recentSearches,
                onItemClick = {
                    query = it
                    submittedQuery = it
                },
                onRemove = onRemoveRecent,
                onClearAll = onClearRecents
            )
        } else if (results.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No results for \"$submittedQuery\"", color = TextDark)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { it.id }) { book ->
                    BookItem(
                        book = book,
                        onClick = {
                            onSearchSubmitted(submittedQuery)
                            onBookClick(book.id)
                        },
                        onAddToList = { /* mai târziu */ }
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentList(
    items: List<String>,
    onItemClick: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClearAll: () -> Unit
) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Search for a title or an author", color = TextDark)
        }
        return
    }

    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Recent searches",
                style = MaterialTheme.typography.titleMedium,
                color = TextDark
            )
            TextButton(onClick = onClearAll) { Text("Clear all") }
        }

        LazyColumn {
            items(items, key = { it }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(item) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = TextDark)
                    Text(
                        text = item,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                        color = TextDark
                    )
                    IconButton(onClick = { onRemove(item) }) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextDark)
                    }
                }
            }
        }
    }
}