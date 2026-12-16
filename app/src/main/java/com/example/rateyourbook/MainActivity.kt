package com.example.rateyourbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.rateyourbook.data.Book
import com.example.rateyourbook.data.local.RecentSearches
import com.example.rateyourbook.data.remote.BookApi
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
import com.example.rateyourbook.data.local.TokenManager
import com.example.rateyourbook.ui.profile.EditProfileScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RateyourbookTheme {
                var selectedTab by rememberSaveable { mutableStateOf(Tab.Home) }
                var selectedBookId by rememberSaveable { mutableStateOf<Int?>(null) }

                // books loaded from the backend database
                var books by remember { mutableStateOf<List<Book>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }
                var loadError by remember { mutableStateOf<String?>(null) }
                var reloadKey by remember { mutableIntStateOf(0) }

                LaunchedEffect(reloadKey) {
                    isLoading = true
                    loadError = null
                    try {
                        books = BookApi.getAllBooks()
                    } catch (e: Exception) {
                        loadError = e.message ?: "Could not load books"
                    } finally {
                        isLoading = false
                    }
                }

                val selectedBook = books.find { it.id == selectedBookId }

                val context = LocalContext.current

                val authRepository = remember {
                    AuthContainer.provideAuthRepository(context)
                }

                val tokenManager = remember {
                    TokenManager(context)
                }

                var currentUsername by remember {
                    mutableStateOf(tokenManager.getUsername().orEmpty())
                }
                var currentDescription by rememberSaveable {
                    mutableStateOf("I love books and discovering new stories. Here to keep track of my reading journey!")
                }

                var isEditingProfile by rememberSaveable {
                    mutableStateOf(false)
                }
                val store = remember(currentUsername) {
                    RecentSearches(context, currentUsername)
                }
                var recents by remember(currentUsername) {
                    mutableStateOf(store.load())
                }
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
                            currentUsername = tokenManager.getUsername().orEmpty()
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
                        } else if (selectedTab == Tab.Profile && isEditingProfile) {
                            EditProfileScreen(
                                username = currentUsername,
                                description = currentDescription,
                                onBack = {
                                    isEditingProfile = false
                                },
                                onSave = { newUsername, newDescription ->
                                    currentUsername = newUsername
                                    currentDescription = newDescription
                                    tokenManager.saveUsername(newUsername)
                                    isEditingProfile = false
                                },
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
                                username = currentUsername,
                                description = currentDescription,
                                onEdit = {
                                    isEditingProfile = true
                                },
                                onLogout = {
                                    isAuthenticated = false
                                    currentUsername = ""
                                    currentDescription = "I love books and discovering new stories. Here to keep track of my reading journey!"
                                    isEditingProfile = false
                                    authRepository.logout()
                                },
                                modifier = contentModifier
                            )
                        } else {
                            HomeScreen(
                                books = books,
                                isLoading = isLoading,
                                error = loadError,
                                onRetry = { reloadKey++ },
                                onBookClick = { selectedBookId = it },
                                onSearchSubmitted = { addRecent(it) },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}