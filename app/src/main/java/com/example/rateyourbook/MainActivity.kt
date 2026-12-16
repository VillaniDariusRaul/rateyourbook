package com.example.rateyourbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.rateyourbook.data.Book
import com.example.rateyourbook.data.local.RecentSearches
import com.example.rateyourbook.ui.components.AppBottomBar
import com.example.rateyourbook.ui.components.Tab
import com.example.rateyourbook.ui.details.BookDetailsScreen
import com.example.rateyourbook.ui.home.HomeScreen
import com.example.rateyourbook.ui.search.SearchScreen
import com.example.rateyourbook.ui.theme.BackgroundPink
import com.example.rateyourbook.ui.theme.RateyourbookTheme
import com.example.rateyourbook.ui.auth.AuthScreen
import com.example.rateyourbook.data.AuthContainer
import com.example.rateyourbook.ui.profile.ProfileScreen
import com.example.rateyourbook.ui.lists.ListsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val books = listOf(
            Book(
                1, "1984", "George Orwell",
                "A dystopian novel about totalitarian surveillance, propaganda and the loss of individual freedom.",
                R.drawable.book_1984
            ),
            Book(
                2, "Dune", "Frank Herbert",
                "An epic science fiction story about politics, religion and survival on the desert planet Arrakis.",
                R.drawable.book_dune
            ),
            Book(
                3, "Demons", "Fyodor Dostoevsky",
                "A novel about a group of radicals in a provincial Russian town and the destructive power of nihilistic ideas.",
                R.drawable.book_demons
            )
        )

        setContent {
            RateyourbookTheme {
                var selectedTab by rememberSaveable { mutableStateOf(Tab.Home) }
                var selectedBookId by rememberSaveable { mutableStateOf<Int?>(null) }

                val selectedBook = books.find { it.id == selectedBookId }

                val context = LocalContext.current
                val authRepository = remember {
                    AuthContainer.provideAuthRepository(context)
                }
                val store = remember { RecentSearches(context) }
                var recents by remember { mutableStateOf(store.load()) }
                var isAuthenticated by rememberSaveable { mutableStateOf(false) }

                fun updateRecents(newList: List<String>) {
                    recents = newList
                    store.save(newList)
                }

                fun addRecent(text: String) {
                    val t = text.trim()
                    if (t.isBlank()) return
                    updateRecents(
                        (listOf(t) + recents.filterNot { it.equals(t, ignoreCase = true) }).take(8)
                    )
                }

                BackHandler(enabled = selectedBook != null) {
                    selectedBookId = null
                }

                if (!isAuthenticated) {
                    AuthScreen(
                        authRepository = authRepository,
                        onAuthenticated = {
                            isAuthenticated = true
                        }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = BackgroundPink,
                        bottomBar = {
                            AppBottomBar(
                                selected = selectedTab,
                                onSelect = {
                                    selectedTab = it
                                    selectedBookId = null
                                }
                            )
                        }
                    ) { innerPadding ->

                        val contentModifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())

                        if (selectedBook != null) {
                            BookDetailsScreen(
                                book = selectedBook,
                                onBack = { selectedBookId = null },
                                onAddToList = { },
                                modifier = contentModifier
                            )
                        } else if (selectedTab == Tab.Search) {
                            SearchScreen(
                                books = books,
                                recentSearches = recents,
                                onBookClick = { selectedBookId = it },
                                onSearchSubmitted = { addRecent(it) },
                                onRemoveRecent = { item -> updateRecents(recents - item) },
                                onClearRecents = { updateRecents(emptyList()) },
                                modifier = contentModifier
                            )
                        } else if (selectedTab == Tab.Lists) {
                            ListsScreen(
                                modifier = contentModifier
                            )
                        } else if (selectedTab == Tab.Profile) {
                            ProfileScreen(
                                onLogout = {
                                    isAuthenticated = false
                                    authRepository.logout()
                                },
                                modifier = contentModifier
                            )
                        } else {
                            HomeScreen(
                                books = books,
                                onBookClick = { selectedBookId = it },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}