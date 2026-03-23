package com.faithcom.mybooks.ui.books

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.faithcom.mybooks.ui.UiEvent

@Composable
fun BooksScreen(
    viewmodel: BookViewmodel,
    onBookClick: (Int) -> Unit
) {

    val books by viewmodel.books.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }

    var showAddBottomSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewmodel.eventFlow.collect { event ->
            when(event) {
                is UiEvent.ShowMessage -> {
                    Toast.makeText(context, "Book Added", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    showAddBottomSheet = true
                },
                icon = {
                    Icon(Icons.Default.Add, contentDescription = null)
                },
                text = {
                    Text(text = "Add Book")
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    viewmodel.onSearchQueryChange(it)
                },
                label = {
                    Text(text = "Search for books")
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if(query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                query = ""
                                viewmodel.onSearchQueryChange(query)
                            }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            LazyColumn (
                modifier = Modifier.padding(16.dp)
            ) {
                items(
                    items = books,
                    key = { it.id }
                ) { book ->
                    BookItem(
                        book = book,
                        onBookClick = {
                            onBookClick(book.id)
                        }
                    )
                }
            }
        }
    }

    if(showAddBottomSheet) {
        AddBookBottomSheet(
            onDismiss = {
                showAddBottomSheet = false
            },
            onAddBook = {
                    name, author, description, imageUri, hasRead ->
                viewmodel.addBook(
                    name,
                    author,
                    description,
                    imageUri?.toString(),
                    hasRead
                )

                showAddBottomSheet = false
            }
        )
    }

//    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
//        TextField(
//            value = "",
//            onValueChange = {},
//            label = {
//                Text(text = "Search for books")
//            },
//            modifier = modifier.fillMaxWidth()
//        )
//        ExtendedFloatingActionButton(
//            onClick = {},
//            icon = {
//                Icon(Icons.Default.Add, contentDescription = null)
//            },
//            text = { Text("Add Book") },
//            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
//        )
//    }
}