package com.faithcom.mybooks.ui.books

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.faithcom.mybooks.R
import com.faithcom.mybooks.ui.UiEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: Int,
    viewmodel: BookViewmodel,
    onBackClick: () -> Unit,
    onNavigateBack: () -> Unit
) {

    val book by viewmodel
        .getBookById(bookId)
        .collectAsStateWithLifecycle(initialValue = null)

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewmodel.eventFlow.collect { event ->
            when(event) {
                is UiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    onNavigateBack()
                }
            }
        }
    }

    var pendingCheckedState by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = book?.name?: "Book Details")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Row {
                AsyncImage(
                    model = book?.imagePath,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    error = painterResource(R.drawable.outline_book_6_24)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = book?.name ?: "Loading...",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = book?.author?.let { "by $it" } ?: "",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Reading Status: ")

                Text(text = if (book?.hasRead == true) "Read" else "Not read")

                Spacer(modifier = Modifier.width(16.dp))

                Switch(
                    checked = book?.hasRead == true,
                    onCheckedChange = { isChecked ->
                        pendingCheckedState = isChecked
                        showDialog = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Description: ")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = book?.description ?: "",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    showDeleteDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Delete Book"
                )
            }
        }

        if(showDialog && book != null) {

            AlertDialog(
                onDismissRequest = {
                    showDialog = false
                },
                title = {
                    Text(
                        text = if (pendingCheckedState)
                            "Mark as Read?"
                        else
                            "Mark as Unread?"
                    )
                },
                text = {
                    Text(
                        text = if (pendingCheckedState)
                            "Looks like you finished this book. Mark it as read?"
                        else
                            "Do you want to mark this book as unread?"
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewmodel.updateReadStatus(bookId, pendingCheckedState)
                            showDialog = false
                        }
                    ) {
                        Text("Yes")
                    }
                },

                dismissButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        if(showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                },
                text = {
                    Text(
                        "Are you sure you want to delete this book?"
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewmodel.deleteBook(bookId)
                            showDeleteDialog = false
                        }
                    ) {
                        Text("Yes")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}