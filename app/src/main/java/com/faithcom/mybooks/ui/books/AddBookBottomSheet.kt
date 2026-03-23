package com.faithcom.mybooks.ui.books

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.faithcom.mybooks.utils.createImageUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookBottomSheet(
    onDismiss : () -> Unit,
    onAddBook : (
        name: String,
        author: String,
        description: String,
        imageUri: Uri?,
        hasRead: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {

    val sheetState = rememberModalBottomSheetState()

    var name by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hasRead by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var nameError by remember { mutableStateOf(false) }
    var authorError by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) {
            uri ->
        imageUri = uri
    }

    val tempImageUri = remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if(success) {
            imageUri = tempImageUri.value
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if(isGranted) {
            val uri = createImageUri(context)
            tempImageUri.value = uri
            cameraLauncher.launch(uri)
        }
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Add Book",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))

            if(imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = null,
                    modifier = Modifier.size(120.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            Row {

                Button(
                    onClick = {
                        galleryLauncher.launch("image/*")
                    }
                ) {
                    Text(text = "Gallery")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (ContextCompat.checkSelfPermission(
                                context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        ) {
                            val uri = createImageUri(context)
                            tempImageUri.value = uri
                            cameraLauncher.launch(uri)
                        } else{
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                ) {
                    Text(text = "Camera")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = {
                    Text(text = "Enter book name")
                },
                modifier = Modifier.fillMaxWidth()
            )

            if(nameError) {
                Text(
                    text = "Name cannot be empty",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = author,
                onValueChange = {
                    author = it
                    authorError = false
                },
                label = {
                    Text(text = "Enter author name")
                },
                modifier = Modifier.fillMaxWidth()
            )

            if(authorError) {
                Text(
                    text = "Author cannot be empty",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = {
                    Text(text = "Enter description")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Have you read this?")

                Spacer(modifier = Modifier.weight(1f))

                Switch(
                    checked = hasRead,
                    onCheckedChange = { hasRead = it }
                )
            }

            Button(
                onClick = {
                    val isNameValid = name.isNotBlank()
                    val isAuthorValid = author.isNotBlank()

                    nameError = !isNameValid
                    authorError = !isAuthorValid

                    if(isNameValid && isAuthorValid) {
                        onAddBook(
                            name,
                            author,
                            description,
                            imageUri,
                            hasRead
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Add Book"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}